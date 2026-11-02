# Phase 11 — Security, CI, recovery and performance

**Prerequisites:** Phase 10 accepted. **Exit gate:** Exercise runtime failures, authorization and restore before promoting dashboards.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-201 — Survey Input and HTTP security matrix

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web, security and backend/src/test integration` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web, security and backend/src/test integration`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-202 — Specify Input and HTTP security matrix behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web, security and backend/src/test integration` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Cover JSON upload depth, payload size, CSRF, tenant BOLA, mapping roles, report export and rate limits. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-203 — Build Input and HTTP security matrix component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web, security and backend/src/test integration` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web, security and backend/src/test integration` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-204 — Demonstrate Input and HTTP security matrix expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web, security and backend/src/test integration` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Real HTTP tests show authorized allowed paths and stable 4xx rejections. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-205 — Exercise Input and HTTP security matrix failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/web, security and backend/src/test integration` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Cross-tenant import or dangerous input causes no mutation/disclosure. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-206 — Survey Persistence and disaster recovery

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docs/operations and database backup/restore tests` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed GaugeIt Workspace/GaugeIt/docs/operations and database backup/restore tests`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-207 — Specify Persistence and disaster recovery behavior

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docs/operations and database backup/restore tests` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Backup/restore includes snapshots, mapping reviews, approved reports and immutable source hashes. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-208 — Build Persistence and disaster recovery component

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docs/operations and database backup/restore tests` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed GaugeIt Workspace/GaugeIt/docs/operations and database backup/restore tests` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-209 — Demonstrate Persistence and disaster recovery expected output

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docs/operations and database backup/restore tests` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Restore synthetic tenant history and verify exact values and approval audit. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-210 — Exercise Persistence and disaster recovery failure/abuse

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docs/operations and database backup/restore tests` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Missing report or wrong schema revision blocks recovery promotion. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-211 — Survey CI supply chain and migration

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml, Dockerfiles, pom.xml and frontend lockfile` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml, Dockerfiles, pom.xml and frontend lockfile`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-212 — Specify CI supply chain and migration behavior

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml, Dockerfiles, pom.xml and frontend lockfile` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Supported pinned base images, immutable Actions SHAs, Semgrep/Trivy CLI, Maven and npm tests are mandatory. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-213 — Build CI supply chain and migration component

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml, Dockerfiles, pom.xml and frontend lockfile` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml, Dockerfiles, pom.xml and frontend lockfile` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-214 — Demonstrate CI supply chain and migration expected output

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml, Dockerfiles, pom.xml and frontend lockfile` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Run same-source CI with lockfile, scans, tests and Docker config check. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-215 — Exercise CI supply chain and migration failure/abuse

- **Where:** `proposed GaugeIt Workspace/GaugeIt/.github/workflows/ci.yml, Dockerfiles, pom.xml and frontend lockfile` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Intentionally failed scanner or missing secret cannot be bypassed. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-216 — Survey Performance, telemetry and UI quality

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TelemetryService.java and frontend/src/e2e tests` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TelemetryService.java and frontend/src/e2e tests`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-217 — Specify Performance, telemetry and UI quality behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TelemetryService.java and frontend/src/e2e tests` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Bound query latency/memory on historic snapshots; record redacted errors and accessible browser states. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-218 — Build Performance, telemetry and UI quality component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TelemetryService.java and frontend/src/e2e tests` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TelemetryService.java and frontend/src/e2e tests` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-219 — Demonstrate Performance, telemetry and UI quality expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TelemetryService.java and frontend/src/e2e tests` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Load large synthetic period series and inspect timing, responsive charts and trace. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

### JR-220 — Exercise Performance, telemetry and UI quality failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/service/TelemetryService.java and frontend/src/e2e tests` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: OOM, unbounded read, secret log or keyboard trap blocks release. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** Successful static scans do not prove tenant isolation or usable backup recovery.

## Phase exit gate

Exercise runtime failures, authorization and restore before promoting dashboards. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
