# Phase 04 — PatchIt snapshot import and versioning

**Prerequisites:** Phase 03 accepted. **Exit gate:** Consume real PatchIt-owned aggregates, detect duplicates/overlaps and never fabricate freshness.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-061 — Survey Producer schema parsing

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java and contracts/fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java and contracts/fixtures`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-062 — Specify Producer schema parsing behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java and contracts/fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Validate signed JSON Schema 2020-12 fields: schemaVersion, snapshotId, tenant, UTC window, cutoff, counts and methods. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-063 — Build Producer schema parsing component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java and contracts/fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java and contracts/fixtures` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-064 — Demonstrate Producer schema parsing expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java and contracts/fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Parse actual PatchIt fixture and reproduce field values, timestamps and units. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-065 — Exercise Producer schema parsing failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java and contracts/fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unknown version, malformed UTC and missing denominator rejected with clear error. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-066 — Survey Import journal and deduplication

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/SnapshotImportService.java and repository/ImportJournalRepository.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/SnapshotImportService.java and repository/ImportJournalRepository.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-067 — Specify Import journal and deduplication behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/SnapshotImportService.java and repository/ImportJournalRepository.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Unique tenant+source+snapshotId and content digest preserve immutable import attempts. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-068 — Build Import journal and deduplication component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/SnapshotImportService.java and repository/ImportJournalRepository.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/SnapshotImportService.java and repository/ImportJournalRepository.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-069 — Demonstrate Import journal and deduplication expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/SnapshotImportService.java and repository/ImportJournalRepository.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Import same real file twice; one stored snapshot, audited repeated attempt. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-070 — Exercise Import journal and deduplication failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/SnapshotImportService.java and repository/ImportJournalRepository.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Same ID with changed content triggers conflict instead of overriding history. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-071 — Survey Period overlap and source cutoff

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PeriodValidator.java and snapshot repository` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PeriodValidator.java and snapshot repository`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-072 — Specify Period overlap and source cutoff behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PeriodValidator.java and snapshot repository` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Explicit nonoverlap/overlap-policy and source cutoff distinguish period, reportAt and ingestAt. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-073 — Build Period overlap and source cutoff component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PeriodValidator.java and snapshot repository` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PeriodValidator.java and snapshot repository` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-074 — Demonstrate Period overlap and source cutoff expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PeriodValidator.java and snapshot repository` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Import two disjoint periods and show correct ordered chronology. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-075 — Exercise Period overlap and source cutoff failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PeriodValidator.java and snapshot repository` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Overlapping interval or older source cutoff cannot silently inflate trend. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-076 — Survey Import review and quality flags

- **Where:** `proposed frontend/src/pages/Imports.tsx and web/SnapshotImportController.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed frontend/src/pages/Imports.tsx and web/SnapshotImportController.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-077 — Specify Import review and quality flags behavior

- **Where:** `proposed frontend/src/pages/Imports.tsx and web/SnapshotImportController.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Show accepted/skipped/invalid count, missing values, exclusions, source freshness and parser warnings. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-078 — Build Import review and quality flags component

- **Where:** `proposed frontend/src/pages/Imports.tsx and web/SnapshotImportController.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed frontend/src/pages/Imports.tsx and web/SnapshotImportController.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-079 — Demonstrate Import review and quality flags expected output

- **Where:** `proposed frontend/src/pages/Imports.tsx and web/SnapshotImportController.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Authorized leader uploads sample and sees immutable quality report. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

### JR-080 — Exercise Import review and quality flags failure/abuse

- **Where:** `proposed frontend/src/pages/Imports.tsx and web/SnapshotImportController.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Bad file, duplicate or partial snapshot cannot show green successful metrics. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Imported numbers cannot be overwritten silently or double-counted.

## Phase exit gate

Consume real PatchIt-owned aggregates, detect duplicates/overlaps and never fabricate freshness. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
