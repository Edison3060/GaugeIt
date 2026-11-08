#!/usr/bin/env bash
# Run ONLY in isolated GitHub Actions against synthetic ephemeral containers.
set -euo pipefail
: "${CI:?CI-only synthetic Compose check; never run against real data}"
: "${POSTGRES_PASSWORD:?CI ephemeral password required}"
: "${POSTGRES_DB:?CI database name required}"
: "${POSTGRES_USER:?CI database user required}"

cleanup() {
  docker compose --profile app down -v --remove-orphans >/dev/null 2>&1 || true
}
trap cleanup EXIT

# Missing credentials must refuse even to render the Compose plan.
if env -u POSTGRES_PASSWORD docker compose --profile app config --quiet >/dev/null 2>&1; then
  echo 'FAIL: missing secret unexpectedly accepted' >&2
  exit 1
fi
echo 'PASS missing Compose secret fails closed'

docker compose --profile app config --quiet
# Inspect only local host_ip metadata: never print full rendered secrets.
docker compose --profile app config --format json | jq -e '
  ([.services.db.ports[].host_ip, .services.backend.ports[].host_ip] | length == 2) and
  ([.services.db.ports[].host_ip, .services.backend.ports[].host_ip] | all(. == "127.0.0.1"))
' >/dev/null
echo 'PASS Compose validates and both host ports bind loopback only'

docker compose --profile app up --build -d db backend
ready=0
for try in $(seq 1 75); do
  if curl -fsS "http://127.0.0.1:${GAUGEIT_HOST_PORT:-18080}/actuator/health/readiness" \
      | jq -e '.status == "UP"' >/dev/null 2>&1; then
    ready=1
    break
  fi
  sleep 2
done
if [ "$ready" -ne 1 ]; then
  echo 'FAIL: local backend never became DB-ready' >&2
  exit 1
fi
echo 'PASS real local backend + PostgreSQL16 readiness UP'

url="http://127.0.0.1:${GAUGEIT_HOST_PORT:-18080}"
curl -fsS "$url/api/v1/contract?limit=10&offset=3" | jq -e '
  .schemaVersion == "gaugeit.local.contract.v0" and
  .snapshotAccess == "AUTH_REQUIRED" and
  .sourceIntegration == "PROVISIONAL_SYNTHETIC_ONLY" and
  .pagination.limit == 10 and .pagination.offset == 3 and
  (has("eligibleAssets") | not) and (has("tenantId") | not)
' >/dev/null
echo 'PASS 200 metadata contract, bounded pagination, no snapshot metrics'

status=$(curl -sS -o /tmp/gaugeit-denied.json -w '%{http_code}' "$url/api/v1/snapshots")
test "$status" = 403
jq -e '.error.code == "AUTH_REQUIRED" and .error.message == "Snapshot access is not enabled"' /tmp/gaugeit-denied.json >/dev/null
echo 'PASS 403 no data access before authentication'

for value in 'limit=0' 'limit=101' 'limit=abc' 'offset=-1' 'offset=10001'; do
  status=$(curl -sS -o /tmp/gaugeit-invalid.json -w '%{http_code}' "$url/api/v1/contract?$value")
  test "$status" = 400
  jq -e '.error.code == "INVALID_PAGE" and .error.message == "Invalid pagination parameters"' /tmp/gaugeit-invalid.json >/dev/null
done
echo 'PASS five 400 invalid pagination cases (no internals echoed)'

status=$(curl -sS -o /dev/null -w '%{http_code}' "$url/actuator/env")
test "$status" != 200
status=$(curl -sS -o /dev/null -w '%{http_code}' -X POST "$url/api/v1/snapshots")
test "$status" != 200 && test "$status" != 201
echo 'PASS no actuator env or unauthenticated import mutation route'
