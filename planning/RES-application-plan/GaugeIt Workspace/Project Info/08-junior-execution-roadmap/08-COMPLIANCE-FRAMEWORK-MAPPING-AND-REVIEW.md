# Phase 08 — Compliance framework mapping and review

**Prerequisites:** Phase 07 accepted. **Exit gate:** Use evidence-backed mapping as advisory context, never automatic compliance attestation.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-141 — Survey Framework/version registry

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/FrameworkVersion.java and mapping reference data` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/FrameworkVersion.java and mapping reference data`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-142 — Specify Framework/version registry behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/FrameworkVersion.java and mapping reference data` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Record chosen ISO 27001/SOC 2/PCI DSS framework editions, control IDs, sources and licensing/usage constraints. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-143 — Build Framework/version registry component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/FrameworkVersion.java and mapping reference data` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/FrameworkVersion.java and mapping reference data` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-144 — Demonstrate Framework/version registry expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/FrameworkVersion.java and mapping reference data` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Reviewer locates each displayed control in approved framework edition. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-145 — Exercise Framework/version registry failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/FrameworkVersion.java and mapping reference data` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unknown edition/control label cannot silently map to current standards. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-146 — Survey Candidate mapping lifecycle

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/ControlMapping.java and service/MappingService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/ControlMapping.java and service/MappingService.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-147 — Specify Candidate mapping lifecycle behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/ControlMapping.java and service/MappingService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Mapping moves candidate→reviewed→validated only by authorized reviewer with rationale and evidence category. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-148 — Build Candidate mapping lifecycle component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/ControlMapping.java and service/MappingService.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/ControlMapping.java and service/MappingService.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-149 — Demonstrate Candidate mapping lifecycle expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/ControlMapping.java and service/MappingService.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Security reviewer approves candidate mapping and records version, actor and date. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-150 — Exercise Candidate mapping lifecycle failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/ControlMapping.java and service/MappingService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unreviewed suggestion cannot appear validated or certified. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-151 — Survey Evidence sufficiency and exceptions

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ControlEvidenceService.java and review UI` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ControlEvidenceService.java and review UI`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-152 — Specify Evidence sufficiency and exceptions behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ControlEvidenceService.java and review UI` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Vulnerability signals are hints; full control compliance requires separate direct control-testing evidence and qualifications. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-153 — Build Evidence sufficiency and exceptions component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ControlEvidenceService.java and review UI` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ControlEvidenceService.java and review UI` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-154 — Demonstrate Evidence sufficiency and exceptions expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ControlEvidenceService.java and review UI` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Display matching vulnerability with explicit gap/evidence unavailable and caveat. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-155 — Exercise Evidence sufficiency and exceptions failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ControlEvidenceService.java and review UI` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Control lacks direct evidence yet UI claims pass or audit-ready: fail gate. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-156 — Survey Framework reporting widgets

- **Where:** `proposed frontend/src/pages/Controls.tsx and components/FrameworkPanel.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed frontend/src/pages/Controls.tsx and components/FrameworkPanel.tsx`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-157 — Specify Framework reporting widgets behavior

- **Where:** `proposed frontend/src/pages/Controls.tsx and components/FrameworkPanel.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Show mapped gaps by framework/version, status of review, missing controls and timestamped sources. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-158 — Build Framework reporting widgets component

- **Where:** `proposed frontend/src/pages/Controls.tsx and components/FrameworkPanel.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed frontend/src/pages/Controls.tsx and components/FrameworkPanel.tsx` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-159 — Demonstrate Framework reporting widgets expected output

- **Where:** `proposed frontend/src/pages/Controls.tsx and components/FrameworkPanel.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Authorized viewer sees candidate/reviewed badges with accessible narrative. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

### JR-160 — Exercise Framework reporting widgets failure/abuse

- **Where:** `proposed frontend/src/pages/Controls.tsx and components/FrameworkPanel.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Cross-framework unsupported equivalence or filtered-away gap cannot show 100% certified. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Framework control identifiers and revisions must be recorded; inferred linkage is not an audit result.

## Phase exit gate

Use evidence-backed mapping as advisory context, never automatic compliance attestation. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
