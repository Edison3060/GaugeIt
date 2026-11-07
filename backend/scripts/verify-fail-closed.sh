#!/usr/bin/env bash
set -euo pipefail
jar="${1:-backend/target/gaugeit-0.1.0-SNAPSHOT.jar}"

# This runs only in CI against an ephemeral test environment; never against a real database.
set +e
env -u SPRING_DATASOURCE_URL -u SPRING_DATASOURCE_USERNAME -u SPRING_DATASOURCE_PASSWORD \
  timeout 30s java -jar "$jar" --server.port=0 >/tmp/gaugeit-missing-db.log 2>&1
missing_code=$?
set -e
if [ "$missing_code" -eq 0 ] || [ "$missing_code" -eq 124 ] || grep -q 'Started GaugeItApplication' /tmp/gaugeit-missing-db.log; then
  echo "FAIL: missing datasource must fail startup promptly" >&2
  exit 1
fi
echo "PASS missing required datasource (exit $missing_code, no readiness)"

set +e
SPRING_DATASOURCE_URL='jdbc:postgresql://127.0.0.1:65432/not_running' \
SPRING_DATASOURCE_USERNAME='ci_only' SPRING_DATASOURCE_PASSWORD='ci_only' \
  timeout 40s java -jar "$jar" --server.port=0 --spring.datasource.hikari.connection-timeout=2000 \
  >/tmp/gaugeit-unreachable-db.log 2>&1
unreachable_code=$?
set -e
if [ "$unreachable_code" -eq 0 ] || [ "$unreachable_code" -eq 124 ] || grep -q 'Started GaugeItApplication' /tmp/gaugeit-unreachable-db.log; then
  echo "FAIL: unreachable datasource must fail startup promptly" >&2
  exit 1
fi
echo "PASS unreachable datasource (exit $unreachable_code, no readiness)"
