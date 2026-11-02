# Phase 05 — Metric semantics, denominators and quality

**Prerequisites:** Phase 04 accepted. **Exit gate:** Build explainable deterministic aggregates from imported measures without division or selection bias.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-081 — Survey Population and denominator metadata

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/MetricDefinition.java and service/DenominatorService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/MetricDefinition.java and service/DenominatorService.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-082 — Specify Population and denominator metadata behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/MetricDefinition.java and service/DenominatorService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Define eligible assets, covered scan/report scope, exclusions, counted ticket populations and denominator revision. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-083 — Build Population and denominator metadata component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/MetricDefinition.java and service/DenominatorService.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/MetricDefinition.java and service/DenominatorService.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-084 — Demonstrate Population and denominator metadata expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/MetricDefinition.java and service/DenominatorService.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Fixture with 10 eligible assets and 2 excluded shows labeled denominator 8. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-085 — Exercise Population and denominator metadata failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/MetricDefinition.java and service/DenominatorService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Zero/missing denominator shows N/A rather than 0% or NaN. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-086 — Survey MTTR and SLA methodology

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/MetricCalculationService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/MetricCalculationService.java and method registry`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-087 — Specify MTTR and SLA methodology behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/MetricCalculationService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Use upstream approved clock start/stop, reopened treatment, calendar and MTTR units; never substitute unapproved formula. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-088 — Build MTTR and SLA methodology component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/MetricCalculationService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/MetricCalculationService.java and method registry` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-089 — Demonstrate MTTR and SLA methodology expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/MetricCalculationService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Small known sequence produces checked mean and shows chosen method version. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-090 — Exercise MTTR and SLA methodology failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/MetricCalculationService.java and method registry` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: No resolved tickets or mixed methodology cannot silently create misleading average. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-091 — Survey Risk counts and severity distribution

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PostureMetricsService.java and domain/SeveritySummary.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PostureMetricsService.java and domain/SeveritySummary.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-092 — Specify Risk counts and severity distribution behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PostureMetricsService.java and domain/SeveritySummary.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Keep open, resolved, reopened, breached and accepted counts distinct; distinguish CVSS severity from business exposure. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-093 — Build Risk counts and severity distribution component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PostureMetricsService.java and domain/SeveritySummary.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PostureMetricsService.java and domain/SeveritySummary.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-094 — Demonstrate Risk counts and severity distribution expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PostureMetricsService.java and domain/SeveritySummary.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Counts reconcile to source fixture and excluded categories explicitly displayed. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-095 — Exercise Risk counts and severity distribution failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/PostureMetricsService.java and domain/SeveritySummary.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Double counting ticket with multiple findings or severity label drift flagged. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-096 — Survey Quality and comparability scoring

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/DataQualityService.java and web DTOs` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/DataQualityService.java and web DTOs`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-097 — Specify Quality and comparability scoring behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/DataQualityService.java and web DTOs` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Annotate missing windows, insufficient denominator, partial coverage and incompatible methodology on each series. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-098 — Build Quality and comparability scoring component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/DataQualityService.java and web DTOs` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/DataQualityService.java and web DTOs` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-099 — Demonstrate Quality and comparability scoring expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/DataQualityService.java and web DTOs` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: UI/API mark synthetic stale/partial snapshot with reason code and visible caveat. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

### JR-100 — Exercise Quality and comparability scoring failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/DataQualityService.java and web DTOs` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Missing source coverage never presented as healthy zero vulnerabilities. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Percentage denominators and MTTR population may not be guessed from chart appearance.

## Phase exit gate

Build explainable deterministic aggregates from imported measures without division or selection bias. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
