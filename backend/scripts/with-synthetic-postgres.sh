#!/usr/bin/env bash
set -euo pipefail
umask 077

(( $# > 0 )) || { echo 'Specify a synthetic verification command.' >&2; exit 2; }
backend=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
jar="$backend/target/gaugeit-0.1.0-SNAPSHOT.jar"
test -f "$jar" || { echo 'Package the GaugeIt backend before running this drill.' >&2; exit 1; }
if [[ -n ${PG_BINDIR:-} ]]; then
    PATH="$PG_BINDIR:$PATH"
fi
sandbox=$(mktemp -d)
app_pid=
postgres_started=false
cleanup() {
    if [[ -n "$app_pid" ]]; then
        kill "$app_pid" 2>/dev/null || true
        wait "$app_pid" 2>/dev/null || true
    fi
    if [[ "$postgres_started" == true ]]; then
        pg_ctl -D "$sandbox/db" -m immediate -w stop >/dev/null
    fi
    rm -rf -- "$sandbox"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

unset PGSERVICE PGSERVICEFILE PGHOSTADDR PGOPTIONS PGSSLMODE
export PGSSLMODE=disable PGCONNECT_TIMEOUT=3
export PGHOST=127.0.0.1 PGUSER=gaugeit_fixture PGDATABASE=gaugeit_source
export PGPORT=$(python3 - <<'PY'
import socket
with socket.socket() as server:
    server.bind(("127.0.0.1", 0))
    print(server.getsockname()[1])
PY
)
export PGPASSWORD=$(python3 -c 'import secrets; print(secrets.token_hex(24))')
printf '%s\n' "$PGPASSWORD" > "$sandbox/password"
initdb -D "$sandbox/db" -U "$PGUSER" --auth=scram-sha-256 --pwfile="$sandbox/password" \
    --no-locale -E UTF8 >/dev/null
rm -- "$sandbox/password"
pg_ctl -D "$sandbox/db" -l "$sandbox/postgres.log" -w \
    -o "-h $PGHOST -p $PGPORT -c unix_socket_directories=" start >/dev/null
postgres_started=true
createdb --maintenance-db=postgres "$PGDATABASE"

export GAUGEIT_FIXTURE_WORK="$sandbox"
export GAUGEIT_FIXTURE_BACKEND="$backend"
export GAUGEIT_FIXTURE_TENANT=2136d631-c40b-4a81-8c58-21c23c617f03
export GAUGEIT_FIXTURE_OTHER=46ea7026-0531-4d3e-858a-780cc448d5ae
env -i PATH="$PATH" TZ=UTC \
    SPRING_DATASOURCE_URL="jdbc:postgresql://$PGHOST:$PGPORT/$PGDATABASE" \
    SPRING_DATASOURCE_USERNAME="$PGUSER" SPRING_DATASOURCE_PASSWORD="$PGPASSWORD" \
    java -Djava.io.tmpdir="$sandbox" -jar "$jar" --server.address=127.0.0.1 --server.port=0 \
    --spring.profiles.active=synthetic-import \
    --server.servlet.session.cookie.secure=false \
    --gaugeit.synthetic.preview.enabled=true \
    --gaugeit.synthetic.import.enabled=true \
    --gaugeit.synthetic.import.tenant-id="$GAUGEIT_FIXTURE_TENANT" \
    --gaugeit.synthetic.import.source-alias=tenant-a \
    --gaugeit.synthetic.report-archive.enabled=true > "$sandbox/app.log" 2>&1 &
app_pid=$!

ready=false
for (( attempt=0; attempt<45; attempt++ )); do
    if ! kill -0 "$app_pid" 2>/dev/null; then break; fi
    if [[ ! -r "$sandbox/app.log" ]]; then
        sleep 1
        continue
    fi
    app_port=$(sed -n 's/.*Tomcat started on port \([0-9]*\).*/\1/p' "$sandbox/app.log" | tail -1)
    if [[ "$app_port" =~ ^[0-9]+$ ]] && curl -fsS --noproxy '*' --max-time 2 \
        "http://127.0.0.1:$app_port/actuator/health/readiness" | grep -q '"status":"UP"'; then
        ready=true
        break
    fi
    sleep 1
done
[[ "$ready" == true ]] || { echo 'Synthetic app did not reach database-backed readiness.' >&2; exit 1; }
export GAUGEIT_FIXTURE_HTTP_PORT="$app_port"
psql -X -q -v ON_ERROR_STOP=1 -v tenant="$GAUGEIT_FIXTURE_TENANT" \
    -v other="$GAUGEIT_FIXTURE_OTHER" -f "$backend/scripts/fixtures/synthetic-http-actors.sql"
"$@"
