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

## Rehearsal contract

The drill owns a disposable GaugeIt PostgreSQL cluster on 127.0.0.1. The packaged backend initializes the source with its real Flyway migrations. The source contains a known synthetic quarter, a reviewed mapping fixture and a report staged and independently reviewed through HTTP. The archive uses PostgreSQL custom format. Restore targets are freshly created from `template0` and restored in one transaction with error-stop enabled. Ownership and grants use the disposable cluster's local role. Only archives created by this rehearsal from its own trusted database are used.

| Required evidence | Type and acceptance |
|---|---|
| Flyway history | Exactly successful V1–V9 in installation order with non-null migration checksums. The SHA-256 of the ordered version/checksum text matches the source. |
| Source snapshot and journal | Exact non-null tenant UUID, snapshot ID, source schema, producer revision, lowercase source SHA-256 and UTC start/end/cutoff. Q1 requires 3/10 affected/eligible assets plus 2 excluded, 2/8 breached/evaluated tickets and 5,400 total seconds over 3 resolved tickets. |
| Mapping review | Exact tenant/snapshot and framework edition, role-attributed independent reviewer, UTC instant and bounded review reason. The mapping retains its advisory semantics. |
| Approved report | UUID and tenant/snapshot references, exact year/quarter/template, null baseline for first quarter, exact HTML SHA-256 independently calculated from the HTTP download, staging actor, distinct reviewer and original reviewed-at instant. |
| Immutable records | The four original snapshot, journal, report-revision and report-review mutation triggers are enabled. |

A read-only verifier returns a success status only if all evidence matches. A wrong Flyway revision, missing reviewed artifact, corrupt evidence or unsuccessful restore denies the candidate. The script keeps the source and all restore targets isolated and disposes of their files at exit. There is no traffic switch in the drill. Keep the source service selected if a future production candidate fails and apply the approved incident and retention policy.

Database roles and cluster configuration, continuous archiving, key management, retention, timed RPO/RTO targets and production promotion require separate approval. The local drill uses synthetic v2 data. Signed PatchIt source evidence and its durable storage remain open.

PostgreSQL 16 references, accessed 2026-11-29.

- [Consistent database archive and scope](https://www.postgresql.org/docs/16/app-pgdump.html)
- [Transactional restore and trusted source guidance](https://www.postgresql.org/docs/16/app-pgrestore.html)

## Reproduce and compare the restored evidence

Use a non-root shell with Java 21, Maven, Python 3, curl and PostgreSQL 16 tools. Set `PG_BINDIR` if the PostgreSQL tools are outside `PATH`. Set `TMPDIR` to a writable private workspace when the default temporary directory is unavailable. From the repository root run:

```bash
mvn -B -f backend/pom.xml -DskipTests package
bash backend/scripts/with-synthetic-postgres.sh bash backend/scripts/verify-synthetic-recovery.sh positive
```

Expected positive result is exit 0 with `gaugeit_restored SYNTHETIC_RECOVERY_VERIFIED`. The 2026-11-29 Java 21.0.13.1/PostgreSQL 16.16 run verified the following against the real restore.

| Evidence | Expected and observed |
|---|---|
| Source | SHA-256 `9a3b245fa65f6ee92e022b2b93b3fce7d20722dc8c74680970c6214e29700f78`, Q1 UTC cutoff 2026-04-02T00:00:00Z. |
| Counts | 3 affected / 10 eligible assets, 2 excluded assets, and 2 breaches / 8 evaluated tickets. Duration was 5,400 total seconds over 3 resolved tickets. |
| Mapping | Reviewed ISO-27001 2022 A.8.8 mapping retained its distinct proposer and reviewer, reason and UTC review time. |
| Report | Restored HTML matched SHA-256 `cb9ff73d5b490c95a4e7ee4cdfcdc30433099522db336b727c55709ac9187c47` from that run's downloaded artifact. The independent reviewer and original review instant matched the source audit record. |
| Schema | V1–V9 checksums and snapshot, journal and archive trigger state matched the gate. |

Report digests are per-run evidence because the report includes the ingestion time. Every run computes a new expected artifact digest from the downloaded bytes before restoring.

## Refused recovery candidates

```bash
bash backend/scripts/with-synthetic-postgres.sh bash backend/scripts/verify-synthetic-recovery.sh refusals
```

On 2026-11-29 the drill restored two disposable archive variants. The archive missing reviewed report rows returned `REVIEWED_REPORT_MISMATCH`. The archive containing Flyway V99 in place of V9 returned `SCHEMA_MISMATCH`. Each individual gate exited with failure. The overall rehearsal exited 0 after it observed both refusals and rechecked the source and known-good restore. Both good copies preserved the exact recorded evidence. The rehearsal has no traffic or database promotion command.
