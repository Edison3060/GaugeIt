#!/usr/bin/env bash
# Run ONLY in isolated GitHub Actions against synthetic ephemeral containers.
set -euo pipefail
: "${CI:?CI-only synthetic Compose check; never run against real data}"
: "${POSTGRES_PASSWORD:?CI ephemeral password required}"
: "${POSTGRES_DB:?CI database name required}"
: "${POSTGRES_USER:?CI database user required}"

cleanup() {
  if [ -n "${blocker:-}" ]; then kill "$blocker" >/dev/null 2>&1 || true; fi
  docker compose --profile app down -v --remove-orphans >/dev/null 2>&1 || true
}
trap cleanup EXIT

# Missing credentials must refuse even to render the Compose plan.
for required in POSTGRES_DB POSTGRES_USER POSTGRES_PASSWORD; do
  if env -u "$required" docker compose --profile app config --quiet >/dev/null 2>&1; then
    echo "FAIL: missing $required unexpectedly accepted" >&2
    exit 1
  fi
done
echo 'PASS three missing Compose variables fail closed'

docker compose --profile app config --quiet
# Inspect only local host_ip metadata: never print full rendered secrets.
docker compose --profile app config --format json | jq -e '
  ([.services.db.ports[].host_ip, .services.backend.ports[].host_ip] | length == 2) and
  ([.services.db.ports[].host_ip, .services.backend.ports[].host_ip] | all(. == "127.0.0.1"))
' >/dev/null
echo 'PASS Compose validates and both host ports bind loopback only'

# A loopback host port conflict must fail rather than moving the database onto
# another/public interface. This runs only on throwaway CI containers and volume.
python3 - <<'PY' &
import socket
import time
with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as sock:
    sock.bind(("127.0.0.1", 15432))
    sock.listen(1)
    time.sleep(90)
PY
blocker=$!
sleep 1
kill -0 "$blocker"
if docker compose --profile app up -d db >/tmp/gaugeit-port-conflict.log 2>&1; then
  echo 'FAIL: database started despite occupied loopback host port' >&2
  exit 1
fi
kill "$blocker" >/dev/null 2>&1 || true
wait "$blocker" >/dev/null 2>&1 || true
blocker=''
docker compose --profile app down -v --remove-orphans >/dev/null 2>&1
echo 'PASS occupied database host port fails rather than exposing/falling back'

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

for value in 'limit=0' 'limit=101' 'limit=abc' 'limit=2147483647' 'limit=999999999999999999999' 'offset=-1' 'offset=10001'; do
  status=$(curl -sS -o /tmp/gaugeit-invalid.json -w '%{http_code}' "$url/api/v1/contract?$value")
  test "$status" = 400
  jq -e '.error.code == "INVALID_PAGE" and .error.message == "Invalid pagination parameters"' /tmp/gaugeit-invalid.json >/dev/null
  test "$(wc -c </tmp/gaugeit-invalid.json)" -le 256
done
echo 'PASS seven 400 invalid/oversized pagination cases; response <=256 bytes, no internals echoed'

status=$(curl -sS -o /dev/null -w '%{http_code}' "$url/actuator/env")
test "$status" != 200
status=$(curl -sS -o /dev/null -w '%{http_code}' -X POST "$url/api/v1/snapshots")
test "$status" != 200 && test "$status" != 201
echo 'PASS no actuator env or unauthenticated import mutation route'

# Invalid queries and forbidden paths must not create any source snapshots.
snapshot_count=$(docker compose exec -T db sh -c \
  'PGPASSWORD="$POSTGRES_PASSWORD" psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -tA -c "SELECT count(*) FROM imported_snapshots"' | tr -d '[:space:]')
test "$snapshot_count" = 0
echo 'PASS no persisted snapshot mutation after abuse tests'
