# Phase 06 — Time-series posture and trends

**Prerequisites:** Phase 05 accepted. **Exit gate:** Build period-correct comparable trends with no invented interpolation.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-101 — Survey Chronology and window ordering

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendService.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendService.java and repository`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-102 — Specify Chronology and window ordering behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendService.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Order windows by UTC start/end and source cutoff, not upload order; define monthly/quarterly rollup. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-103 — Build Chronology and window ordering component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendService.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendService.java and repository` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-104 — Demonstrate Chronology and window ordering expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendService.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Import out of order, then produce correctly ordered period series. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-105 — Exercise Chronology and window ordering failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendService.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Duplicate and overlapping windows cannot silently add twice. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-106 — Survey Counts and rate time series

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/TrendController.java and frontend/src/components/TrendChart.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/TrendController.java and frontend/src/components/TrendChart.tsx`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-107 — Specify Counts and rate time series behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/TrendController.java and frontend/src/components/TrendChart.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Show open/resolved/breach counts with labeled units, population and period boundaries. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-108 — Build Counts and rate time series component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/TrendController.java and frontend/src/components/TrendChart.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/TrendController.java and frontend/src/components/TrendChart.tsx` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-109 — Demonstrate Counts and rate time series expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/TrendController.java and frontend/src/components/TrendChart.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Three known snapshots render exact axes and accessible data table. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-110 — Exercise Counts and rate time series failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/TrendController.java and frontend/src/components/TrendChart.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Sparse/missing period is gap or unavailable, not fabricated zero. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-111 — Survey MTTR and comparison windows

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendComparisonService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendComparisonService.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-112 — Specify MTTR and comparison windows behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendComparisonService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Compare MTTR only for compatible methods and include reporting caveats when cohort differs. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-113 — Build MTTR and comparison windows component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendComparisonService.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendComparisonService.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-114 — Demonstrate MTTR and comparison windows expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendComparisonService.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Two compatible time windows give hand-checked absolute and percent changes. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-115 — Exercise MTTR and comparison windows failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TrendComparisonService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Zero baseline or different policy versions yield N/A/caveat. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-116 — Survey Freshness and trend warnings

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/FreshnessService.java and frontend/src/components/FreshnessBanner.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/FreshnessService.java and frontend/src/components/FreshnessBanner.tsx`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-117 — Specify Freshness and trend warnings behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/FreshnessService.java and frontend/src/components/FreshnessBanner.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Compute age from source data cutoff and importAt using server UTC; show explicit last source date. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-118 — Build Freshness and trend warnings component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/FreshnessService.java and frontend/src/components/FreshnessBanner.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/FreshnessService.java and frontend/src/components/FreshnessBanner.tsx` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-119 — Demonstrate Freshness and trend warnings expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/FreshnessService.java and frontend/src/components/FreshnessBanner.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Fake clock advances and UI visibly marks stale even if upload was recent. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

### JR-120 — Exercise Freshness and trend warnings failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/FreshnessService.java and frontend/src/components/FreshnessBanner.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Fresh import of very old source period cannot reset data age. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A trend is not improvement unless populations and methodology are comparable.

## Phase exit gate

Build period-correct comparable trends with no invented interpolation. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
