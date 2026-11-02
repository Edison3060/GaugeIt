# Phase 12 — Producer/consumer validation and private launch

**Prerequisites:** Phase 11 accepted. **Exit gate:** Prove PatchIt producer bytes and truthful report behavior, not a static mockup.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-221 — Survey PatchIt → GaugeIt authentic contract

- **Where:** `PatchIt posture-metrics producer fixture and backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `PatchIt posture-metrics producer fixture and backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-222 — Specify PatchIt → GaugeIt authentic contract behavior

- **Where:** `PatchIt posture-metrics producer fixture and backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Import real producer JSON, preserving snapshotId, tenant, methodology, period and source cutoff. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-223 — Build PatchIt → GaugeIt authentic contract component

- **Where:** `PatchIt posture-metrics producer fixture and backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `PatchIt posture-metrics producer fixture and backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-224 — Demonstrate PatchIt → GaugeIt authentic contract expected output

- **Where:** `PatchIt posture-metrics producer fixture and backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: One valid producer file produces exact GaugeIt snapshot and intended dashboards. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-225 — Exercise PatchIt → GaugeIt authentic contract failure/abuse

- **Where:** `PatchIt posture-metrics producer fixture and backend/src/main/java/io/muzoo/ssc/gaugeit/ingest/PatchItMetricsParser.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Duplicate/overlap, incompatible schema and foreign tenant file rejected or explicitly quarantined. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-226 — Survey Reporting truth and regression suite

- **Where:** `proposed backend metric tests, frontend charts and board report fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend metric tests, frontend charts and board report fixtures`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-227 — Specify Reporting truth and regression suite behavior

- **Where:** `proposed backend metric tests, frontend charts and board report fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Reconcile counts, MTTR, denominators, freshness, mapping caveats and PDF claims end-to-end. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-228 — Build Reporting truth and regression suite component

- **Where:** `proposed backend metric tests, frontend charts and board report fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend metric tests, frontend charts and board report fixtures` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-229 — Demonstrate Reporting truth and regression suite expected output

- **Where:** `proposed backend metric tests, frontend charts and board report fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Synthetic known fixture matches charts, data table and executive report on same version. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-230 — Exercise Reporting truth and regression suite failure/abuse

- **Where:** `proposed backend metric tests, frontend charts and board report fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Zero denominator, outdated source and unreviewed control never appear compliant. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-231 — Survey Private release and operations evidence

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml and private deployment runbook` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml and private deployment runbook`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-232 — Specify Private release and operations evidence behavior

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml and private deployment runbook` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Run Maven, frontend lint/build/tests, HTTP/CSRF, scanners, backup restore, TLS and health on exact release SHA. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-233 — Build Private release and operations evidence component

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml and private deployment runbook` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml and private deployment runbook` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-234 — Demonstrate Private release and operations evidence expected output

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml and private deployment runbook` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Candidate deploy is live-verified with logs, revision, secure proxy and rollback record. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-235 — Exercise Private release and operations evidence failure/abuse

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml and private deployment runbook` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Missing upstream actual fixture, failed security gate or stale production build remains BLOCKED. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-236 — Survey Continuity and sign-off

- **Where:** `GaugeIt Workspace/Project Info/HANDOFF.md and PROGRESS-TRACKER.md` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `GaugeIt Workspace/Project Info/HANDOFF.md and PROGRESS-TRACKER.md`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-237 — Specify Continuity and sign-off behavior

- **Where:** `GaugeIt Workspace/Project Info/HANDOFF.md and PROGRESS-TRACKER.md` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Report accepted task IDs, upstream version, open policy questions, source SHA, tested rollback, access and next work. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-238 — Build Continuity and sign-off component

- **Where:** `GaugeIt Workspace/Project Info/HANDOFF.md and PROGRESS-TRACKER.md` (planned paths require creation, not assumed present).
- **Do exactly:** At `GaugeIt Workspace/Project Info/HANDOFF.md and PROGRESS-TRACKER.md` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-239 — Demonstrate Continuity and sign-off expected output

- **Where:** `GaugeIt Workspace/Project Info/HANDOFF.md and PROGRESS-TRACKER.md` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: New developer resumes next JR with no hidden conversation context and no overclaim. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

### JR-240 — Exercise Continuity and sign-off failure/abuse

- **Where:** `GaugeIt Workspace/Project Info/HANDOFF.md and PROGRESS-TRACKER.md` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unreviewed framework mapping, incomplete privacy check or unverifiable deployment not marked DONE. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** No build or documentation commit is equivalent to a deployed, verified analytics app.

## Phase exit gate

Prove PatchIt producer bytes and truthful report behavior, not a static mockup. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
