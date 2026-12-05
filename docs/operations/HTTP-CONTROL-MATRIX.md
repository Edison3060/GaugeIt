# Synthetic HTTP control matrix

## Inventory, 2026-11-29

Baseline: `ab06599ca4ecd05889218acdc7bbb116bcff5a05`, Phase 10 draft PR #9. GaugeIt owns API authorization, error redaction, analytics limits, and derived metrics. PatchIt owns the signed export and source population semantics. The owner and independent security reviewer own production roles, gateway and data-disclosure approval.

| Surface | Implementation | Existing evidence |
|---|---|---|
| JSON import | `SnapshotImportController`, `PatchItMetricsParser`, `SnapshotImportService` | Import positive/rejection and journal integration tests. Distinct controller byte limit, strict duplicate/field validation, and library nesting default. |
| Session and tenant | `SecurityConfig`, `RequestSizeFilter`, `TenantGuard` | HTTP safety, session authentication, tenant preview, and snapshot import integration tests. |
| Mapping | `MappingService`, V8, and `TenantPreviewController` | Independent review state and tenant-scoped reads. Mapping writes are service operations. |
| Report | `ReportArchiveController`, `ReportArchiveService`, and V9 | Default-off, independent reviewer, approved-only board downloads, recorded digest. |
| Request budget | `AnalyticsBudgetFilter` | One-JVM principal window and GET response limit. Distributed quota and gateway limits are production decisions. |

Inspect the actual transport and persistent records in addition to the existing MockMvc and parser tests. Phase 10 ran 146 Java/PostgreSQL tests and an isolated Compose verification. Its signed producer, production access/retention, reporting and independent security gates remain open.

## Contract

| Check | Expected response and persistence |
|---|---|
| Valid CISO import with session and CSRF header | HTTP 200 with `outcome=IMPORTED`, integer counts `accepted=1, skipped=0, invalid=0`, and a non-null snapshot. The Q1 v2 fixture has 3 of 10 eligible assets affected (30%), 2 excluded assets, 2 of 8 evaluated tickets breached, UTC period [2026-01-01, 2026-04-01), source cutoff 2026-04-02T00:00:00Z and SHA-256 of the received bytes. |
| Upload limits | Declared API body over 1,048,576 bytes returns 413 `REQUEST_TOO_LARGE`. The import route separately limits JSON to 8,192 bytes, including an unknown-length stream, and returns 413 with `INVALID_SIZE` and null snapshot. |
| JSON shape | Supported schema versions nest at most three containers. The synthetic reader sets a depth ceiling of four containers including the root. Deeper JSON, malformed JSON and trailing content return 400 `INVALID_JSON`. Unknown fields and unsupported source formats are rejected. |
| Session and tenant | Missing or invalid CSRF on mutations returns 403. An anonymous protected GET returns 401. A foreign tenant or insufficient role returns 403. A foreign object queried under an authorized tenant returns 404. Authorization happens on the server and refused requests do not add snapshot or journal rows. |
| Mapping and report | Mapping reads require CISO or REVIEWER and remain tenant scoped. Archive staging requires CISO and review requires an independent REVIEWER. Board downloads require an existing reviewed revision and return the stored bytes with digest, attachment disposition and no-store. |
| Request budget | The 61st request in one principal's 60-second window returns 429 with `RATE_LIMITED`, `Retry-After: 60` and a bounded body. This is the existing per-JVM synthetic budget. |

Snapshot counts are nonnegative integers in assets or tickets. Duration amounts use seconds. Source and ingest times are separate UTC instants. Producer report time can be null. The display percentage can be null for a zero eligible denominator. Rejected imports have a null snapshot and redacted codes. Tenant identity comes from live membership plus the configured fixture tenant/source alias. GaugeIt owns the stored result and derived percentages.

The contract is provisional. A genuine signed PatchIt sample and owner-approved production roles, gateway budgets and disclosure remain pending. The copied unsigned PatchIt preview remains a rejection fixture.

## Reproduce

Package the backend and use the disposable PostgreSQL launcher described in [the recovery runbook](POSTGRES-RECOVERY.md). From the repository root run both scenarios on fresh clusters.

```bash
bash backend/scripts/with-synthetic-postgres.sh python3 backend/scripts/verify-synthetic-http.py positive
bash backend/scripts/with-synthetic-postgres.sh python3 backend/scripts/verify-synthetic-http.py refusals
```

Both scenarios passed on 2026-11-29 with packaged Spring Boot 4.1.2 and PostgreSQL 16.16. The refusal scenario exercised a declared and chunked over-limit import and checked the unchanged snapshot and journal directly in PostgreSQL. The unsigned PatchIt sample was rejected.
