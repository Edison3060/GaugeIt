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
