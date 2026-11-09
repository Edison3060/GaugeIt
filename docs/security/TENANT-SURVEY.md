# JR-046 tenant/object authorization source survey

**Date:** 2026-11-09 UTC. **Repository:** Edison3060/GaugeIt, Phase03 stacked on Phase02 at 416c357e. Reviewer: Builder Lead. Read original Phase03 JR-046–050, GaugeIt Product Spec and DEC-2026-04/05/10.

| Actual file | Verified behavior | Missing control |
| --- | --- | --- |
| `backend/src/main/resources/db/migration/V1__gaugeit_aggregate_baseline.sql` | tenant UUID, immutable composite `(tenant_id,snapshot_id)` snapshots, control_mappings composite FK | approved mapping/report HTTP permissions and review authority |
| `backend/src/main/java/io/muzoo/ssc/gaugeit/repository/SnapshotRepository.java` | bound `findById(UUID,snapshotId)` and `findPage(UUID,limit,offset)` tenant SQL predicate and page bounds | any internal caller can pass arbitrary UUID if no guard |
| V3 and `security/TenantPrincipal.java` | server-loaded one tenant UUID and role per account | tenant/role authority and revocation policy unsigned |
| `web/LocalContractController.java` | legacy `/api/v1/snapshots` 403; static public contract | authenticated read route absent |
| Source tree | report persistence and mapping HTTP repository absent, REVIEWED != VALIDATED | review/claim/report authorization absent |

**Dependency/approval list:** tenant membership authority; CISO/reviewer/board viewer matrix including reviewer independence; privacy suppression and retention/export; PatchIt producer namespace/source tenant/version; real control mapping evidence and reviewer role; audit and object denial policy. No owner approval, live tenant or authentic producer export exists. Synthetic reference Q1 3/10=30%, cutoff UTC; not business evidence.

**Threats:** X-Tenant-ID/query/path injection, same snapshot ID across tenant namespaces, guessed report UUID, mapping review BOLA, stale membership after revocation, sparse population privacy leak, oversized page/offset. Existing composite FK prevents cross-tenant mapping insertion but not HTTP read authorization. Require server principal check before each database query, tenant predicate in every SQL read; no object ID-only queries.

**Recommended reversible slice:** `TenantGuard` accepts only `TenantPrincipal` (server session), matches requested tenant UUID to principal, allows proposed roles in synthetic-only test preview, otherwise denies. Explicit preview disabled by default; do not expose real imports or a report endpoint. Display reviewed mapping as non-certifying state. No V1/V2 edits. Test test-only A/B tenants and object collisions in JR-049/050. Source inventory tested through GitHub contents and tree GET, no HTTP tenant runtime route existed at JR-046. Reviewer Builder Lead; rollback no source modifications at survey.
