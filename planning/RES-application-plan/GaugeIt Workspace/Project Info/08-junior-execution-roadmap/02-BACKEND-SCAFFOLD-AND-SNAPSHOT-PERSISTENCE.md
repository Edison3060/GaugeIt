# Phase 02 — Backend scaffold and snapshot persistence

**Prerequisites:** Phase 01 accepted. **Exit gate:** Create an isolated supported backend/database with repeatable migrations and health.

**Status:** GaugeIt is planning/scaffolding only; backend/frontend app code is not built. Proposed paths are future ownership targets, not confirmed files. Each task begins NOT STARTED. Resolve open data and privacy design questions with owner before coding.

### JR-021 — Survey Java backend and health

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/pom.xml and backend/src/main/java/io/muzoo/ssc/gaugeit/GaugeItApplication.java` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed GaugeIt Workspace/GaugeIt/backend/pom.xml and backend/src/main/java/io/muzoo/ssc/gaugeit/GaugeItApplication.java`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-022 — Specify Java backend and health behavior

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/pom.xml and backend/src/main/java/io/muzoo/ssc/gaugeit/GaugeItApplication.java` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Choose supported Java/Spring Boot versions, package io.muzoo.ssc.gaugeit, deterministic startup and readiness. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-023 — Build Java backend and health component

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/pom.xml and backend/src/main/java/io/muzoo/ssc/gaugeit/GaugeItApplication.java` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed GaugeIt Workspace/GaugeIt/backend/pom.xml and backend/src/main/java/io/muzoo/ssc/gaugeit/GaugeItApplication.java` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-024 — Demonstrate Java backend and health expected output

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/pom.xml and backend/src/main/java/io/muzoo/ssc/gaugeit/GaugeItApplication.java` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Maven tests start server and health returns bounded correct readiness state. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-025 — Exercise Java backend and health failure/abuse

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/pom.xml and backend/src/main/java/io/muzoo/ssc/gaugeit/GaugeItApplication.java` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Missing DB or configuration fails clearly without healthy false-positive. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-026 — Survey PostgreSQL Flyway schema

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/src/main/resources/db/migration` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed GaugeIt Workspace/GaugeIt/backend/src/main/resources/db/migration`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-027 — Specify PostgreSQL Flyway schema behavior

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/src/main/resources/db/migration` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: GaugeIt DB stores tenant-scoped imported snapshots, provenance, reporting windows and reviewed mapping records. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-028 — Build PostgreSQL Flyway schema component

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/src/main/resources/db/migration` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed GaugeIt Workspace/GaugeIt/backend/src/main/resources/db/migration` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-029 — Demonstrate PostgreSQL Flyway schema expected output

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/src/main/resources/db/migration` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Fresh and incremental migration retain imported snapshots and unique IDs. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-030 — Exercise PostgreSQL Flyway schema failure/abuse

- **Where:** `proposed GaugeIt Workspace/GaugeIt/backend/src/main/resources/db/migration` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unknown migration version or duplicate tenant+snapshotId rejected. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-031 — Survey Snapshot and metrics domain model

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/PostureSnapshot.java, MetricValue.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/PostureSnapshot.java, MetricValue.java and repository`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-032 — Specify Snapshot and metrics domain model behavior

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/PostureSnapshot.java, MetricValue.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Persist immutable source snapshot with timezone, cutoff, denominator, raw aggregate fields, exclusions and version. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-033 — Build Snapshot and metrics domain model component

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/PostureSnapshot.java, MetricValue.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/PostureSnapshot.java, MetricValue.java and repository` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-034 — Demonstrate Snapshot and metrics domain model expected output

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/PostureSnapshot.java, MetricValue.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Save valid synthetic snapshot and read back exact integers/decimal units. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-035 — Exercise Snapshot and metrics domain model failure/abuse

- **Where:** `proposed backend/src/main/java/io/muzoo/ssc/gaugeit/domain/PostureSnapshot.java, MetricValue.java and repository` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Negative counts, nonfinite percentages or invalid date intervals denied. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-036 — Survey Local stack and backend contracts

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docker-compose.yml, backend/web and docs/api` (planned paths require creation, not assumed present).
- **Do exactly:** Read the product spec and relevant owning path `proposed GaugeIt Workspace/GaugeIt/docker-compose.yml, backend/web and docs/api`; identify real files, upstream evidence, unresolved decisions and already-existing scaffolding. Do not assume an old handoff describes current code.
- **Pass / evidence:** Provide dated inventory, owner and exact dependency/approval list. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-037 — Specify Local stack and backend contracts behavior

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docker-compose.yml, backend/web and docs/api` (planned paths require creation, not assumed present).
- **Do exactly:** Write typed fields, expected API/JSON response or UI model for this requirement: Use independent DB credentials, healthchecks, API pagination and bounded error envelopes. Include genuine producer sample, explicit units and invalid cases. Obtain decision approval.
- **Pass / evidence:** Signed contract/fixture lists nullability, timezone, tenant, denominator and ownership where applicable. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-038 — Build Local stack and backend contracts component

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docker-compose.yml, backend/web and docs/api` (planned paths require creation, not assumed present).
- **Do exactly:** At `proposed GaugeIt Workspace/GaugeIt/docker-compose.yml, backend/web and docs/api` implement only the approved owning service, migration, validation, API endpoint or React presentation. Keep imported snapshots immutable and calculations server-owned.
- **Pass / evidence:** Source builds, narrow tests compile and reviewer verifies path ownership and migration version. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-039 — Demonstrate Local stack and backend contracts expected output

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docker-compose.yml, backend/web and docs/api` (planned paths require creation, not assumed present).
- **Do exactly:** With synthetic known-denominator input, execute the full normal case: Compose config renders, local API responds and no public DB binding is introduced. Compare actual persisted/API/browser/chart output against hand-calculated expected results.
- **Pass / evidence:** Test logs and visual/data-table evidence show exact values, time units, source cutoff and Git SHA. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

### JR-040 — Exercise Local stack and backend contracts failure/abuse

- **Where:** `proposed GaugeIt Workspace/GaugeIt/docker-compose.yml, backend/web and docs/api` (planned paths require creation, not assumed present).
- **Do exactly:** Run this negative or stale-data case: Unconfigured secrets, port conflicts and excessive query result sizes fail safely. Ensure explicit safe error or warning, no unintended mutation, and no unsupported positive risk/compliance claim.
- **Pass / evidence:** Reproducible negative test passes with reviewer acknowledgment and rollback described. Capture input fixture, expected vs actual, code revision, test and reviewer in tracker.
- **Mistake to avoid:** A Caddy/Compose template alone is not a running application or tested service.

## Phase exit gate

Create an isolated supported backend/database with repeatable migrations and health. Re-run previous regression/quality tests; record unresolved approval and production limits as BLOCKED, not DONE.
