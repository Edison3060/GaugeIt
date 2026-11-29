# PostgreSQL recovery rehearsal

## Inventory, 2026-11-29

| Evidence | Owner and storage |
|---|---|
| Tenant identities and app membership | GaugeIt owns `tenant_scopes`, `app_users` and `tenant_memberships` (V1 and V3). |
| Aggregate snapshot and original source digest | GaugeIt owns immutable `imported_snapshots` (V1, V2, V5 and V6) and append-only `snapshot_import_attempts` (V4). PatchIt owns the original signed export. GaugeIt stores its observed digest and aggregate evidence. |
| Control mapping review | GaugeIt owns the current `synthetic_control_mappings` (V8), the earlier `control_mappings` table (V1) and the versioned catalog (V7). |
| Approved artifact and review attribution | GaugeIt owns `synthetic_report_revisions` and `synthetic_report_reviews` (V9), including exact HTML bytes, digest, source references and independent reviewer attribution. |
| Schema | GaugeIt owns Flyway V1–V9 and uses validation on startup. The runtime rejects unexpected applied versions. |

Phase 10 uses a per-app PostgreSQL volume and loopback Compose. Its production Compose is intentionally disabled. The branch has tests for database constraints, startup and report immutability. It has no isolated archive restore and evidence comparison in the test path. The recovery owner must approve credentials, encrypted storage, retention, recovery point and recovery time objectives, target permissions and promotion. Independent security review and signed PatchIt input remain pending.
