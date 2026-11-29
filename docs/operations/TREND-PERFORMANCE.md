# Synthetic trend performance and telemetry

The trend and dashboard reads share one tenant-authorized snapshot query.
The selected UTC year is an integer from 1 through 9998, with 4 quarterly
or 12 monthly buckets. The statement materializes at most 100 candidates.
A 100th candidate causes all requested buckets to carry
`CANDIDATE_LIMIT` and null observations. There is no partial count or
percentage in that result. Existing null, denominator, cutoff and
snapshot provenance semantics apply to each period.

The synthetic JDBC statement limit is 2 seconds. A database read failure
returns HTTP 503 with a fixed `TREND_UNAVAILABLE` error, without a
partial series. The limit applies to statement execution. Connection pool
wait, database network timeout, concurrent requests and production SLOs
require separate measurement and approval.

The private meter `gaugeit.trend.read` records elapsed server time from
candidate retrieval through bucket computation. It has one outcome tag,
with `ok`, `candidate_limit`, `timeout` and `failed` as its only values.
Timer measurements use elapsed time and include a count. The meter is
registered locally. HTTP management exposure stays health-only.
Warning messages for a failed read contain only the fixed outcome.
Request parameters, source or tenant IDs, SQL, exception messages,
credentials and snapshots are excluded from this telemetry.

Positive verification uses a tenant with substantial historical rows and a
single selected year with exact synthetic observations. The trend screen
must preserve the source cutoff, units and table values while the chart
and table reflow at 320 pixels. The controls and provenance disclosure must
permit keyboard traversal. Refusal checks cover candidate overflow,
database timeout, fixed redaction and recovery after the lock releases.

The signed PatchIt export, production load profile, SLO, metrics collection,
privacy and independent accessibility and security acceptance remain open.
References checked 2026-11-29 include
[PostgreSQL JDBC statement timeout](https://jdbc.postgresql.org/documentation/publicapi/org/postgresql/jdbc/PgStatement.html)
and [Micrometer tag cardinality guidance](https://docs.micrometer.io/micrometer/reference/concepts/high-cardinality-tags-detector.html).
