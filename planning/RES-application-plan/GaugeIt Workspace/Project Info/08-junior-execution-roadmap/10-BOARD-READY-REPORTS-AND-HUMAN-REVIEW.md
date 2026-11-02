# Phase 10 — Board-ready reports and human review

**Prerequisites:** Phase 09 accepted. **Exit gate:** Generate traceable executive narrative from period metrics without unsupported claims.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-181 — Survey Report sections and provenance

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/report/ExecutiveReportTemplate.java and spec` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/report/ExecutiveReportTemplate.java and spec`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-182 — Specify Report sections and provenance behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/report/ExecutiveReportTemplate.java and spec` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Approve reporting interval, coverage, executive summary, risk changes, methodology, exceptions, limitations and recommendations. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-183 — Build Report sections and provenance component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/report/ExecutiveReportTemplate.java and spec` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/report/ExecutiveReportTemplate.java and spec` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-184 — Demonstrate Report sections and provenance expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/report/ExecutiveReportTemplate.java and spec` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Sample includes source cutoff, metrics versions, tenant, reviewer and report revision. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-185 — Exercise Report sections and provenance failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/report/ExecutiveReportTemplate.java and spec` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Report without denominator, source identity or limitation remains draft. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-186 — Survey Narrative and risk interpretation

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportNarrativeService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportNarrativeService.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-187 — Specify Narrative and risk interpretation behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportNarrativeService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Generate conservative language reflecting counts and verified trends; ROI claim requires supplied cost/benefit methodology. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-188 — Build Narrative and risk interpretation component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportNarrativeService.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportNarrativeService.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-189 — Demonstrate Narrative and risk interpretation expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportNarrativeService.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Reviewer checks each claim against source series and identifies precise data scope. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-190 — Exercise Narrative and risk interpretation failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportNarrativeService.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Improvement, compliance or business ROI asserted without evidence fails validation. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-191 — Survey Report generation and download

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/ReportController.java and frontend/src/pages/Reports.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/ReportController.java and frontend/src/pages/Reports.tsx`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-192 — Specify Report generation and download behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/ReportController.java and frontend/src/pages/Reports.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Render bounded PDF/print-safe report with accessible headings, safe filename, tenant auth and audit. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-193 — Build Report generation and download component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/ReportController.java and frontend/src/pages/Reports.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/ReportController.java and frontend/src/pages/Reports.tsx` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-194 — Demonstrate Report generation and download expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/ReportController.java and frontend/src/pages/Reports.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Authorized board viewer downloads reviewed report matching preview SHA. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-195 — Exercise Report generation and download failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web/ReportController.java and frontend/src/pages/Reports.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Foreign tenant download, malformed custom title and huge report rejected. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-196 — Survey Approval, revision and retention

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportApprovalService.java and report records` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportApprovalService.java and report records`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-197 — Specify Approval, revision and retention behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportApprovalService.java and report records` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Immutable approved report snapshot, reviewer identity, version, saved source references and retention decision. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-198 — Build Approval, revision and retention component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportApprovalService.java and report records` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportApprovalService.java and report records` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-199 — Demonstrate Approval, revision and retention expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportApprovalService.java and report records` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Approve one revision, re-run source import, then retrieve archived version unchanged. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

### JR-200 — Exercise Approval, revision and retention failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/ReportApprovalService.java and report records` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unreviewed revision cannot replace signed report or rewrite original metrics. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A machine-generated conclusion is not a substitute for reviewed business context.

## Phase exit gate

Generate traceable executive narrative from period metrics without unsupported claims. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
