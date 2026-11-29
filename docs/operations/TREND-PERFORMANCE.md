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

## Reproduce the historical read

With a packaged backend, PostgreSQL 16 client/server commands on PATH
and the synthetic fixture runner available, execute from the repository root.

```bash
bash backend/scripts/with-synthetic-postgres.sh python3 backend/scripts/verify-synthetic-http.py trends
```

The drill creates 2,400 monthly rows before 2026 in a disposable database,
then imports one Q1 v2 fixture over the CISO HTTP session. Ten sequential
reviewer requests must return four quarterly buckets with the original
Q1 and three missing periods. The 2026-11-29 run against Java 21.0.13.1
compiled classes and PostgreSQL 16.16 returned 1,704 bytes, with median
4.8 ms and maximum 24.8 ms on the local loopback. The one import-journal
row and 2,401 snapshots remained unchanged across reads.

| Q1 evidence | Expected and observed |
|---|---|
| Reporting window | 2026-01-01T00:00:00Z through 2026-04-01T00:00:00Z, end exclusive |
| Source cutoff | 2026-04-02T00:00:00Z |
| Affected assets | 3 / 10, 2 excluded, 30% |
| SLA breaches | 2 / 8, 25% |
| Mean time to remediation | 5,400 seconds / 3 resolutions = 1,800 seconds |
| Input SHA-256 | `9a3b245fa65f6ee92e022b2b93b3fce7d20722dc8c74680970c6214e29700f78` |

A local Chromium run used the built frontend proxied to that same running
Spring application. At a 320 px viewport, the document width stayed
at 320 px. The table matched the Q1 counts and cutoff and showed three
missing periods. The chart displayed counts 5, 3 and 2. Using Tab from the
period control reached the table and provenance summary. Enter opened
provenance and Shift+Tab returned to the table region. The elapsed time
observed on this machine provides synthetic evidence for this dataset.

## Reproduce the timeout and overflow refusals

```bash
bash backend/scripts/with-synthetic-postgres.sh python3 backend/scripts/verify-synthetic-http.py trend-refusals
```

On 2026-11-29, a PostgreSQL table lock held in a separate test connection
made the runtime return fixed HTTP 503 in 2.09 seconds. The only trend
warning text was `Trend read unavailable (TIMEOUT)`, with no tenant,
digest, SQL or cause. A subsequent read after release returned the original
source digest. Seeding 99 extra overlapping rows reached the 100-candidate
guard and returned four `CANDIDATE_LIMIT` buckets with null observations.
The read preserved the snapshot and import-journal counts. The frontend
regression confirms that this state supplies no chart values or provenance.

The runner destroys the test cluster after each scenario. The held lock
releases with its test transaction. There is no production load or memory
qualification from these tests. Production concurrency, pool sizing,
network deadlines and independent accessibility review remain open.
