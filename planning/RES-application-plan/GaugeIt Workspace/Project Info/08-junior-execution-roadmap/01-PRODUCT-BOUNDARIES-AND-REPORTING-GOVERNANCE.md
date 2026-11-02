# Phase 01 — Product boundaries and reporting governance

**Prerequisites:** Read signed suite spec, current research and scaffolding. **Exit gate:** Approve meaningful metrics, tenant model, snapshot provenance and compliance language before any chart design.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-001 — Survey Leadership-only product boundary

- **Where:** `Suite - Master Spec.md and GaugeIt - Product Spec.md` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `Suite - Master Spec.md and GaugeIt - Product Spec.md`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-002 — Specify Leadership-only product boundary behavior

- **Where:** `Suite - Master Spec.md and GaugeIt - Product Spec.md` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: GaugeIt explains periodic posture from PatchIt snapshots; does not capture evidence, score findings, or fix tickets. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-003 — Build Leadership-only product boundary component

- **Where:** `Suite - Master Spec.md and GaugeIt - Product Spec.md` (planned paths require creation, not assumed present).
- **Do exactly:** At `Suite - Master Spec.md and GaugeIt - Product Spec.md` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-004 — Demonstrate Leadership-only product boundary expected output

- **Where:** `Suite - Master Spec.md and GaugeIt - Product Spec.md` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Owner signs chart/report features without real-time ticket queries or backward workflow. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-005 — Exercise Leadership-only product boundary failure/abuse

- **Where:** `Suite - Master Spec.md and GaugeIt - Product Spec.md` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Proposed direct PatchIt DB access or live rescore is rejected. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-006 — Survey Consumer snapshot agreement

- **Where:** `Suite - Handoff Contracts and Evidence.md and Suite - To Be Scoped.md` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `Suite - Handoff Contracts and Evidence.md and Suite - To Be Scoped.md`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-007 — Specify Consumer snapshot agreement behavior

- **Where:** `Suite - Handoff Contracts and Evidence.md and Suite - To Be Scoped.md` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: PatchIt owns posture-metrics.json; agreement covers schemaVersion, snapshotId, tenant, window, cutoff, denominators and methods. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-008 — Build Consumer snapshot agreement component

- **Where:** `Suite - Handoff Contracts and Evidence.md and Suite - To Be Scoped.md` (planned paths require creation, not assumed present).
- **Do exactly:** At `Suite - Handoff Contracts and Evidence.md and Suite - To Be Scoped.md` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-009 — Demonstrate Consumer snapshot agreement expected output

- **Where:** `Suite - Handoff Contracts and Evidence.md and Suite - To Be Scoped.md` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Signed sample with known counts and stale/sparse cases is approved by producer and consumer. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-010 — Exercise Consumer snapshot agreement failure/abuse

- **Where:** `Suite - Handoff Contracts and Evidence.md and Suite - To Be Scoped.md` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unknown metric semantics, omitted cutoff and incompatible versions remain blocked. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-011 — Survey Trust, completeness and privacy

- **Where:** `GaugeIt - Planning Questions.md and suite data governance register` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `GaugeIt - Planning Questions.md and suite data governance register`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-012 — Specify Trust, completeness and privacy behavior

- **Where:** `GaugeIt - Planning Questions.md and suite data governance register` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Approve who views aggregates, sensitive asset identifiers, retention and minimum group sizes. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-013 — Build Trust, completeness and privacy component

- **Where:** `GaugeIt - Planning Questions.md and suite data governance register` (planned paths require creation, not assumed present).
- **Do exactly:** At `GaugeIt - Planning Questions.md and suite data governance register` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-014 — Demonstrate Trust, completeness and privacy expected output

- **Where:** `GaugeIt - Planning Questions.md and suite data governance register` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Decision register names accountable owner, source and supported report caveats. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-015 — Exercise Trust, completeness and privacy failure/abuse

- **Where:** `GaugeIt - Planning Questions.md and suite data governance register` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Tiny cohort, sensitive asset name or unauthenticated export cannot leak client data. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-016 — Survey Compliance and interpretive guardrails

- **Where:** `GaugeIt - Product Spec.md and compliance review register` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `GaugeIt - Product Spec.md and compliance review register`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-017 — Specify Compliance and interpretive guardrails behavior

- **Where:** `GaugeIt - Product Spec.md and compliance review register` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Control mappings have candidate/reviewed/validated states and evidence references; no certification claims. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-018 — Build Compliance and interpretive guardrails component

- **Where:** `GaugeIt - Product Spec.md and compliance review register` (planned paths require creation, not assumed present).
- **Do exactly:** At `GaugeIt - Product Spec.md and compliance review register` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-019 — Demonstrate Compliance and interpretive guardrails expected output

- **Where:** `GaugeIt - Product Spec.md and compliance review register` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Compliance reviewer signs framework/version, mapping limitations and report wording. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

### JR-020 — Exercise Compliance and interpretive guardrails failure/abuse

- **Where:** `GaugeIt - Product Spec.md and compliance review register` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Missing actual control test cannot be displayed as certified/compliant. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A vulnerability is not a proven control failure, and a dashboard is not certification.

## Phase exit gate

Approve meaningful metrics, tenant model, snapshot provenance and compliance language before any chart design. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
