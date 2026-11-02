# Phase 03 — Authentication, frontend shell and tenant data

**Prerequisites:** Phase 02 accepted. **Exit gate:** Only permitted leadership users may see tenant-scoped metrics and reports.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-041 — Survey User/role and session identity

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and web/AuthController.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and web/AuthController.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-042 — Specify User/role and session identity behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and web/AuthController.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Approve tenant membership and CISO, reviewer, board viewer roles; server cookie/session and password protection. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-043 — Build User/role and session identity component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and web/AuthController.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and web/AuthController.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-044 — Demonstrate User/role and session identity expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and web/AuthController.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Member signs in, reaches authorized organization dashboard, logs out and session revokes. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-045 — Exercise User/role and session identity failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and web/AuthController.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Anonymous request and expired session cannot read snapshot or download report. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-046 — Survey Tenant scoping and object authorization

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security/TenantGuard.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security/TenantGuard.java and repository`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-047 — Specify Tenant scoping and object authorization behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security/TenantGuard.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: All snapshot/mapping/report access includes server-derived tenant context; source import namespace is explicit. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-048 — Build Tenant scoping and object authorization component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security/TenantGuard.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security/TenantGuard.java and repository` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-049 — Demonstrate Tenant scoping and object authorization expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security/TenantGuard.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Tenant A sees only own snapshots and mapping reviews with correct role. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-050 — Exercise Tenant scoping and object authorization failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security/TenantGuard.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Tampered tenantId, snapshot UUID or report UUID cannot expose tenant B. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-051 — Survey CSRF, rate and export constraints

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and HTTP integration fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and HTTP integration fixtures`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-052 — Specify CSRF, rate and export constraints behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and HTTP integration fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: CSRF protects import/mapping/report mutations; rate and response size limits protect heavy analytics. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-053 — Build CSRF, rate and export constraints component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and HTTP integration fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and HTTP integration fixtures` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-054 — Demonstrate CSRF, rate and export constraints expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and HTTP integration fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Valid authorized browser upload and mapping review work under bounds. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-055 — Exercise CSRF, rate and export constraints failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/security and HTTP integration fixtures` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Missing CSRF, huge file or export flood rejected with no state changes. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-056 — Survey React routing and auth UX

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-057 — Specify React routing and auth UX behavior

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Protected dashboard/report routes, accessible navigation, responsive shell and real API error handling. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-058 — Build React routing and auth UX component

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-059 — Demonstrate React routing and auth UX expected output

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Keyboard and mobile user logs in and views legitimate empty state. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

### JR-060 — Exercise React routing and auth UX failure/abuse

- **Where:** `proposed frontend/src/App.tsx, pages/Login.tsx and components/AppShell.tsx` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Expired session, network outage and forbidden deep link show safe fallback. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Hiding a chart on screen is not backend access control.

## Phase exit gate

Only permitted leadership users may see tenant-scoped metrics and reports. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
