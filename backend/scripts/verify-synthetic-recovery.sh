#!/usr/bin/env bash
set -euo pipefail

case "${1:-}" in
    positive|refusals) scenario=$1 ;;
    *) echo 'Specify positive or refusals.' >&2; exit 2 ;;
esac
if [[ ${PGHOST:-} != 127.0.0.1 || ${PGDATABASE:-} != gaugeit_source || ${PGUSER:-} != gaugeit_fixture ||
      ! -f ${GAUGEIT_FIXTURE_WORK:-}/db/PG_VERSION || ! ${PGPORT:-} =~ ^[0-9]+$ ]]; then
    echo 'Run this rehearsal inside with-synthetic-postgres.sh.' >&2
    exit 2
fi

backend=$GAUGEIT_FIXTURE_BACKEND
fixtures="$backend/scripts/fixtures"
work=$GAUGEIT_FIXTURE_WORK
export PGTZ=UTC
cluster=$(psql -XAt -v ON_ERROR_STOP=1 -c "
    SELECT current_setting('data_directory') WHERE current_setting('server_version_num')::integer / 10000 = 16")
[[ "$cluster" == "$work/db" ]] || { echo 'Wrong disposable PostgreSQL cluster.' >&2; exit 2; }
python3 "$backend/scripts/verify-synthetic-http.py" positive
psql -Xq -v ON_ERROR_STOP=1 -v tenant="$GAUGEIT_FIXTURE_TENANT" -f "$fixtures/synthetic-reviewed-mapping.sql"
read -r revision source_sha report_sha < "$work/report-evidence"
reviewed_at=$(psql -XAt -v ON_ERROR_STOP=1 -c "SELECT reviewed_at FROM synthetic_report_reviews")
schema_sha=$(psql -XAt -v ON_ERROR_STOP=1 -c "
    SELECT encode(sha256(convert_to(string_agg(version || ':' || checksum, ',' ORDER BY installed_rank), 'UTF8')), 'hex')
    FROM flyway_schema_history")
[[ "$revision" =~ ^[a-f0-9-]{36}$ && "$report_sha" =~ ^[a-f0-9]{64}$ &&
   "$source_sha" =~ ^[a-f0-9]{64}$ && "$schema_sha" =~ ^[a-f0-9]{64}$ && -n "$reviewed_at" ]]

backup="$work/gaugeit.dump"
pg_dump --format=custom --file="$backup"

restore() {
    local target=$1 archive=$2
    createdb --maintenance-db=postgres --template=template0 "$target"
    pg_restore --dbname="$target" --exit-on-error --single-transaction --no-owner --no-acl "$archive"
}

verify() {
    local target=$1 status
    status=$(psql -XqAt --dbname="$target" -v ON_ERROR_STOP=1 \
        -v tenant="$GAUGEIT_FIXTURE_TENANT" -v revision="$revision" -v source_sha="$source_sha" \
        -v report_sha="$report_sha" -v reviewed_at="$reviewed_at" -v schema_sha="$schema_sha" \
        -f "$fixtures/verify-restored-evidence.sql")
    printf '%s %s\n' "$target" "$status"
    [[ "$status" == SYNTHETIC_RECOVERY_VERIFIED ]]
}

restore gaugeit_restored "$backup"
verify gaugeit_restored
printf 'Restored V1–V9, Q1 UTC cutoff 2026-04-02T00:00:00Z, 3/10 assets, 2/8 evaluated tickets, 5400 total seconds over 3 resolved tickets, and both review attributions.\n'

if [[ "$scenario" == refusals ]]; then
    expect_refusal() {
        local target=$1 expected=$2 observed
        if observed=$(verify "$target"); then
            echo 'Recovery gate unexpectedly accepted an invalid candidate.' >&2
            return 1
        fi
        [[ "$observed" == "$target $expected" ]] || {
            printf 'Recovery gate expected %s and returned %s.\n' "$expected" "$observed" >&2
            return 1
        }
        printf '%s\n' "$observed"
    }

    incomplete="$work/incomplete.dump"
    pg_dump --format=custom --file="$incomplete" \
        --exclude-table-data=public.synthetic_report_reviews \
        --exclude-table-data=public.synthetic_report_revisions
    restore gaugeit_missing_report "$incomplete"
    expect_refusal gaugeit_missing_report REVIEWED_REPORT_MISMATCH

    restore gaugeit_schema_fixture "$backup"
    psql -Xq --dbname=gaugeit_schema_fixture -v ON_ERROR_STOP=1 \
        -c "UPDATE flyway_schema_history SET version = '99' WHERE version = '9'"
    wrong_schema="$work/wrong-schema.dump"
    pg_dump --format=custom --dbname=gaugeit_schema_fixture --file="$wrong_schema"
    restore gaugeit_wrong_schema "$wrong_schema"
    expect_refusal gaugeit_wrong_schema SCHEMA_MISMATCH

    verify gaugeit_source
    verify gaugeit_restored
fi
