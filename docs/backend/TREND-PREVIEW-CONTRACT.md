# Provisional UTC trend chronology

GaugeIt owns a read-only projection of immutable synthetic snapshots for a single authorized tenant and the fixed `PatchIt-mock` source. The read request identifies one UTC year (0001–9998) and either MONTHLY or QUARTERLY. The response provides 12 or 4 buckets respectively. Each bucket includes an inclusive UTC start and exclusive UTC end. Chronology uses start, end and source cutoff with snapshot ID as a deterministic tiebreaker. Upload time has no role in ordering.

A calendar bucket receives counts only from one complete, exactly aligned source window. Monthly and quarterly views select observations at the requested cadence. They cannot combine shorter snapshots or assign one longer snapshot across shorter buckets. The import contract gives no way to establish distinct populations across component periods. Missing, unaligned, overlapping or incomplete coverage supplies an explicit reason and null observation. A supplied cutoff earlier than a previous complete disjoint observation marks the affected evidence unavailable. If the bounded candidate read is exhausted, the API reports the series as unavailable instead of silently truncating it.

An observed bucket retains the snapshot ID, original SHA-256, producer revision, schema version, UTC cutoff, distinct eligible/affected/excluded asset counts and population method. Counts are integer assets. Affected percent is server-calculated from affected divided by eligible assets, with null when eligible is zero. These values describe observations and their denominators. The freshness assessment below uses the source cutoff.

The observed Phase 05 fixtures produce Q1 (3 affected / 10 eligible at 2026-04-02T00:00:00Z) and Q2 (6 / 20 at 2026-07-02T00:00:00Z). Both are 30%. The suite contract and producer draft require further sign-off, including in-period cutoff, stable denominator and comparison methods. Phase 05 remains draft. GaugeIt uses these rules only for a reversible synthetic read path.

## Ticket counts and rates

The authenticated GET endpoint `/api/v1/tenants/{tenantId}/trends?year=2026&cadence=QUARTERLY` uses the existing synthetic preview flag, disabled by default. CISO, REVIEWER and BOARD_VIEWER must have an active membership for the tenant in the route. The endpoint applies the existing tenant request budget and no-store policy. It returns `year`, `cadence`, `dataStatus=SYNTHETIC_NOT_APPROVED`, and the bounded list of `buckets`. A bucket's `observation` is nullable and present only for OBSERVED. Source cutoff and both boundaries are UTC timestamps. The trend response also includes the source freshness assessment described below.

The offline JSON source `gaugeit.patchit.provisional.0` stays valid and produces `tickets: null`. The separate version `gaugeit.patchit.provisional.1` requires a `tickets` object and the existing asset facts and provenance. V1 is synthetic and uses the existing controlled fixture importer. Its source namespace, tenant mapping, size limits and immutable original-byte digest carry over from V0. Mixed or unknown versions and extra fields are rejected. The ticket object contains the following required fields.

| Field | Meaning |
|---|---|
| `methodId` | `synthetic-distinct-ticket-window-v1` |
| `populationAtCutoff` | Distinct tickets known by the source cutoff |
| `openAtCutoff` | Distinct open tickets from that population at cutoff |
| `verifiedResolvedInWindow` | Distinct cohort tickets independently verified resolved in [start, end) by cutoff |
| `slaEvaluatedAtCutoff` | Distinct tickets from the cutoff population with an evaluated SLA outcome |
| `slaBreachedAtCutoff` | Distinct breached tickets among the evaluated cohort |

Counts are nonnegative safe integers. Open, verified resolutions and SLA-evaluated counts each fit within the cutoff population. Verified resolution and open can coexist for a reopened ticket. Breaches fit within the SLA-evaluated population. The server returns `slaBreachPercent` as a decimal percentage computed from breached divided by evaluated, or null when the denominator is zero. A measured zero with a positive denominator stays zero. Asset percentages continue to use the original asset denominator. The browser displays exact counts, cutoff, denominator and boundaries. Its chart uses a ticket-count scale. It does not connect or interpolate across a missing period or use the table to claim improvement or certification.

The [actual PatchIt draft sample](https://github.com/Edison3060/PatchIt/blob/0863e2805814a98b8fb1da407c12639d1b0b0ad0/contracts/fixtures/session-02/valid-posture.json) has cutoff November 4 within a November 1–11 window, 2 tickets, 1 open, 1 verified resolution and 1 breach, with 1 unknown due time and unverified completeness. It supplies no approved SLA-evaluated population. Its aggregate counts are semantically distinct from the synthetic V1 contract. The importer must reject those draft bytes, pending signed approval and cutoff/population reconciliation.

## Known-value reproduction

The three `trend-provisional-q*.json` files in the backend test resources are independent synthetic inputs. Import them in Q3, Q1, Q2 order and request 2026 quarterly. The repository and authenticated API return the following chronology. The chart shows the three count series on a ticket scale of 0, 3 and 6, with Q1 through Q4 on the UTC time axis. The table exposes the same values with column and row headers.

| UTC period [start, end) | UTC source cutoff | Affected / eligible assets | Open tickets | Verified resolved | SLA breached / evaluated | SLA breach |
|---|---|---:|---:|---:|---:|---:|
| 2026-01-01 to 2026-04-01 | 2026-04-02T00:00:00Z | 3 / 10 | 5 | 3 | 2 / 8 | 25% |
| 2026-04-01 to 2026-07-01 | 2026-07-02T00:00:00Z | 0 / 12 | 4 | 6 | 0 / 5 | 0% |
| 2026-07-01 to 2026-10-01 | 2026-10-02T00:00:00Z | 0 / 0 | 2 | 1 | 0 / 0 | Unavailable |
| 2026-10-01 to 2027-01-01 | Unavailable | Unavailable | Unavailable | Unavailable | Unavailable | Unavailable |

Run `mvn -B -f backend/pom.xml -Dtest=TrendApiIntegrationTest,SnapshotPersistenceTest verify` with Java 21 and an isolated PostgreSQL 16 datasource. Run `npm test -- src/Trends.test.tsx` from `frontend` with Node 24. The JUnit test asserts the actual persistence and API values. The DOM test checks the React route against the expected response.

## MTTR comparisons

Synthetic source `gaugeit.patchit.provisional.2` extends the V1 ticket object with mandatory `mttr`. The rest of the offline file, tenant binding and original-byte provenance stay the same. The authenticated trend GET extends an observed bucket with `observation.mttr` and with a sibling `mttrComparison` on the bucket. V0/V1 data remain readable with null MTTR. All windows and cutoffs remain exact UTC. Phase 06 tests use synthetic revisions only.

| MTTR field | Type and meaning |
|---|---|
| `methodId` | `synthetic-import-to-verified-v1` or `synthetic-triage-to-verified-v1`. Whole elapsed seconds on one declared clock, ending at independent verification. |
| `cohortId` | `synthetic-all-verified-v1` or `synthetic-standard-verified-v1`. The latter is the synthetic standard-workflow subset of independently verified tickets. |
| `policyRevision` | `synthetic-policy-v1` or `synthetic-policy-v2`. A change requires a new baseline. |
| `totalResolutionSeconds` | Nonnegative safe integer duration sum for the declared cohort. Must be zero when its denominator is zero. |
| `resolvedTickets` | Nonnegative safe integer number of distinct verified resolutions in [start, end) by cutoff. Bounded by the enclosing verified count and equal to it for the all-verified cohort. |
| `meanSeconds` | Response-only decimal, total seconds divided by resolved tickets, or null when the denominator is zero. |

Compare only with the immediately preceding observed bucket in the requested UTC calendar. Missing windows and missing MTTR evidence are never bridged. Compare only when the tenant, source, method, cohort, and policy revision agree. Different resolved counts may occur with the same cohort definition and remain visible beside the calculation. The response gives `status` and nullable `absoluteChangeSeconds` and `percentChange`. Available comparisons use current mean minus baseline mean, and 100 times that difference divided by the baseline mean. The server computes from exact aggregate ratios and rounds nonterminating decimal results to DECIMAL128. A measured zero baseline preserves absolute change and carries `ZERO_BASELINE` with null percent. Missing predecessor, missing denominator, and changed method/cohort/policy get explicit status and both changes null. These figures describe duration changes in synthetic samples, with no improvement or causal claim.

Current PatchIt Phase 06 draft [sample](https://github.com/Edison3060/PatchIt/blob/c7360138942936269ef04447c4467e65c4bbaf73/contracts/fixtures/session-02/valid-posture.json) reports a 172804-second mean and one resolution with a November 4 cutoff for a November 1–11 window. Its exporter integer-divides seconds by verified resolutions. It does not carry a method/cohort/policy identifier or original duration sum, and completeness is unverified. Owners must agree on clocks, reopen rules, cohort and duration denominator, policy, cutoff and signed producer bytes before real use. Keep the draft outside the synthetic fixture path.

Import `mttr-provisional-q2.json` before `mttr-provisional-q1.json` and read 2026 Quarterly. The April 2 UTC cutoff has 5400 / 3 = 1800 seconds. The July 2 UTC cutoff has 8100 / 6 = 1350 seconds, a change of −450 seconds and −25%. June and March month buckets cannot be synthesized. The MTTR table uses the same UTC periods and shows each cohort, policy, denominator and source cutoff.

## Source freshness

`freshness` describes the most recent observed period in the requested UTC year and cadence for the authorized tenant. Later gaps stay visible in the series. The assessment accompanies historical charts and recalculates on a new request. It does not replace coverage validation or the import receipt's unassessed freshness field.

| Field | Type and meaning |
|---|---|
| `status` | `WITHIN_THRESHOLD`, `STALE`, `NO_OBSERVATION`, `MISSING_IMPORT_TIME` or `INVALID_TIME_ORDER` |
| `asOfUtc` | A single instant from the server clock when the trend series is read |
| `sourceCutoffUtc` | Original UTC source cutoff for the newest observed calendar bucket, or null without an observation |
| `importedAtUtc` | GaugeIt database-owned import timestamp for that same snapshot, nullable when unavailable |
| `sourceAgeSeconds` | Whole elapsed seconds from source cutoff to evaluation, or null with unavailable or invalid evidence |
| `importAgeSeconds` | Whole elapsed seconds from the database import timestamp to evaluation, or null with unavailable or invalid evidence |
| `staleAfterSeconds` | Fixed provisional preview threshold of 7,776,000 seconds (90 elapsed days). At the threshold and later, the source is stale. |

The cutoff must be at or before import and import at or before evaluation. Unavailable or inconsistent timestamps receive a caveat and no age values. Age has no cohort or asset denominator. Imports, including a recent import of old evidence, cannot reset source age. The view shows the last source cutoff and separately labels import time. The threshold applies to this synthetic preview only and has no effect on storage, historical MTTR, acceptance, retention or compliance.

The reviewed PatchIt draft has `sourceDataCutoff=2026-11-04T00:00:00Z` and no GaugeIt import timestamp or approved freshness policy. GaugeIt does not derive fresh status for draft exports. GaugeIt and PatchIt owners must agree on real cadence, cutoff semantics and staleness policy, and verify signed producer bytes.
