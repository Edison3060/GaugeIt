# GaugeIt Session 21 handoff

Session 21 covers JR-201–JR-210 on `work/gaugeit-phase-11`, stacked on Phase 10 at `ab06599ca4ecd05889218acdc7bbb116bcff5a05` in [draft PR #9](https://github.com/Edison3060/GaugeIt/pull/9).

| Step | Status | Evidence |
|---|---|---|
| JR-201 | DONE | Surveyed the real parser, request filters, tenant guard, mapping service and V8, report archive and V9, plus integration fixtures on ab06599c. Phase 10 Java/PostgreSQL and Compose, frontend and reference runs finished successfully at 799fd6fc (46154069778, 46154069770, 46154069792). Found the parser relies on the library nesting default. Assigned runtime evidence to GaugeIt and signed export semantics to PatchIt. These are source inventory findings and carry forward independent reviewer and production gateway gates. |
| JR-202 | IN REVIEW | Documented allowed roles, request and response fields, 8192-byte import and four-container parser limits, UTC period and cutoff, explicit denominators, redacted 4xx responses and rate budget. Compared the Q1 v2 fixture and actual controller contracts. FasterXML Jackson 3 StreamReadConstraints documentation checked 2026-11-29 (https://github.com/FasterXML/jackson-core/blob/3.x/src/main/java/tools/jackson/core/StreamReadConstraints.java). Genuine signed input and production approval remain pending. |
| JR-203 | IN REVIEW | Set Jackson streamReadConstraints on only the synthetic adapter with four containers. Containers at four reached the existing field validation and five returned INVALID_JSON. Java 21.0.13.1, Maven 3.9.11, Jackson 3.1.7, focused PatchItMetricsParserAbuseTest and PatchItMetricsParserPositiveTest passed 12/12 and packaged the application. Initial local proxy and JRE-only failures were resolved by using the complete JDK and the per-command dependency proxy. No migration or other mapper changed. Independent review pending. |
| JR-204 | IN REVIEW | Packaged Spring Boot 4.1.2 and PostgreSQL 16.16 loopback drill exited 0 with bash backend/scripts/with-synthetic-postgres.sh python3 backend/scripts/verify-synthetic-http.py positive from the checkout. CISO imported Q1 and staged the report, reviewer read mappings and approved exact bytes, board got 404 before approval then the unchanged attachment, and mapping read/attempted self-review returned 403 for disallowed roles. Observed 3/10 assets, 2/8 evaluated tickets and cutoff 2026-04-02T00:00:00Z. Raw and stored source SHA-256 9a3b245fa65f6ee92e022b2b93b3fce7d20722dc8c74680970c6214e29700f78 matched. Verified report SHA-256 9931de9e867bc5468fed7de5334dafe8ca80e4802bfc8bf25c26b72f9ba452d5. Human and production gates pending. |
| JR-205 | IN REVIEW | The packaged loopback refusals scenario exited 0 on Java 21/PostgreSQL 16.16. Missing CSRF and wrong-tenant requests returned 403, anonymous read 401, foreign object 404, nesting and unsigned producer input 400, declared 8193-byte and chunked cap 413, over-1-MiB request 413 and the 61st counted request 429 with Retry-After 60. SQL verified exactly one snapshot and journal row with unchanged source digest. Checked PatchIt Phase 11 at 0544daf1 and verified copied unsigned blob d2fbebbe53b3060412bff93cdd3722249042e930 byte-for-byte. Full Maven verify passed 147/147 on a fresh database after correcting an initial sandbox-local DB lifetime failure. Frontend 58/58 plus typecheck/build and reference 42/42 passed. Rollback is disabling the opt-in synthetic import profile and flags. Independent reviewer acknowledgment pending. |
| JR-206 | NOT STARTED | — |
| JR-207 | NOT STARTED | — |
| JR-208 | NOT STARTED | — |
| JR-209 | NOT STARTED | — |
| JR-210 | NOT STARTED | — |

Latest checkpoint is the commit containing this file, `JR-205 Verify HTTP refusals and unchanged storage`. Its parent is `c4518954a241eec6906b322013780183e4fb8604`.

JR-206 inventories durable evidence and the actual recovery gaps.

Signed PatchIt evidence, approved production policy and independent acceptance remain open.
