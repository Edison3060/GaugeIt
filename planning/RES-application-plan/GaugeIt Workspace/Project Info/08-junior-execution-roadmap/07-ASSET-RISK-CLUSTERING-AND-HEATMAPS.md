# Phase 07 — Asset risk clustering and heatmaps

**Prerequisites:** Phase 06 accepted. **Exit gate:** Show exposure concentration without reidentifying restricted assets or inventing risk scores.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-121 — Survey Stable aggregate asset identity

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/AssetRiskAggregate.java and import DTO` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/AssetRiskAggregate.java and import DTO`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-122 — Specify Stable aggregate asset identity behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/AssetRiskAggregate.java and import DTO` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Use PatchIt-supplied authorized stable asset key, tenant namespace, grouping and population count. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-123 — Build Stable aggregate asset identity component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/AssetRiskAggregate.java and import DTO` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/AssetRiskAggregate.java and import DTO` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-124 — Demonstrate Stable aggregate asset identity expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/AssetRiskAggregate.java and import DTO` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Two periods reconcile same asset under stable key and selected aliases. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-125 — Exercise Stable aggregate asset identity failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/AssetRiskAggregate.java and import DTO` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unknown alias or reused IP cannot merge unrelated asset groups. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-126 — Survey Risk grouping methodology

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/AssetRiskService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/AssetRiskService.java and method registry`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-127 — Specify Risk grouping methodology behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/AssetRiskService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Separate open/severity counts, business exposure, EPSS if provided and asset criticality; no hidden weighting. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-128 — Build Risk grouping methodology component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/AssetRiskService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/AssetRiskService.java and method registry` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-129 — Demonstrate Risk grouping methodology expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/AssetRiskService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Fixture assets with known open criticals produce expected group ranks and labeled method. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-130 — Exercise Risk grouping methodology failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/AssetRiskService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Absent criticality and EPSS do not become invented default risk score. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-131 — Survey Heatmap rendering and legend

- **Where:** `proposed frontend/src/pages/AssetRisk.tsx and components/RiskHeatmap.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed frontend/src/pages/AssetRisk.tsx and components/RiskHeatmap.tsx`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-132 — Specify Heatmap rendering and legend behavior

- **Where:** `proposed frontend/src/pages/AssetRisk.tsx and components/RiskHeatmap.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Accessible cells show value, time window, unit, legend, noncolor labels and privacy-safe aliases. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-133 — Build Heatmap rendering and legend component

- **Where:** `proposed frontend/src/pages/AssetRisk.tsx and components/RiskHeatmap.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed frontend/src/pages/AssetRisk.tsx and components/RiskHeatmap.tsx` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-134 — Demonstrate Heatmap rendering and legend expected output

- **Where:** `proposed frontend/src/pages/AssetRisk.tsx and components/RiskHeatmap.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Keyboard and screenreader users can inspect each cell and summary table. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-135 — Exercise Heatmap rendering and legend failure/abuse

- **Where:** `proposed frontend/src/pages/AssetRisk.tsx and components/RiskHeatmap.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Color-only status, missing denominator or tiny cohort leakage blocks sign-off. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-136 — Survey Asset privacy and drilldowns

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/AssetRiskController.java and frontend/src/pages/AssetRisk.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/AssetRiskController.java and frontend/src/pages/AssetRisk.tsx`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-137 — Specify Asset privacy and drilldowns behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/AssetRiskController.java and frontend/src/pages/AssetRisk.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Only permitted aggregated group data exposed; optional drilldown still tenant scoped and intentionally limited. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-138 — Build Asset privacy and drilldowns component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/AssetRiskController.java and frontend/src/pages/AssetRisk.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/AssetRiskController.java and frontend/src/pages/AssetRisk.tsx` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-139 — Demonstrate Asset privacy and drilldowns expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/AssetRiskController.java and frontend/src/pages/AssetRisk.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Authorized viewer sees approved aggregate detail and method caveat. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

### JR-140 — Exercise Asset privacy and drilldowns failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/AssetRiskController.java and frontend/src/pages/AssetRisk.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unauthorized asset name or ticket-level evidence never returned by aggregate endpoint. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** High CVSS count does not automatically equal actual asset exposure or business impact.

## Phase exit gate

Show exposure concentration without reidentifying restricted assets or inventing risk scores. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
