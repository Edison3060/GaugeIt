# JR-041 authentication/session/role survey (2026-11-09 UTC)

**Verified owner:** GaugeIt backend in `backend/src/main/java/io/muzoo/ssc/gaugeit/` and PostgreSQL16 via Flyway; not PatchIt. **Source revision:** Phase02 `416c357eaccc8673f705d20afde99a6e6263edb1`. Reviewed original Phase03 JR-041–045, suite spec, GaugeIt Product Spec, DEC-2026-04/05 and Phase02 handoff.

| Actual component | Observation | Gap |
| --- | --- | --- |
| `backend/pom.xml` | Spring Boot 4.1.2, Java21, webmvc/JDBC, no Spring Security | Session, password hash, CSRF and role controls absent |
| `web/LocalContractController.java` | static metadata; `/api/v1/snapshots` 403 | no authenticated dashboard/data access |
| `repository/SnapshotRepository.java` | internal tenant UUID-scoped queries | caller identity and role authorization absent |
| Flyway V1/V2 | tenant UUID, immutable synthetic snapshots, candidate/reviewed mappings | no users, memberships, sessions, assignment or approval |
| tree and CI | no frontend/auth code; ephemeral Postgres workflow | no auth tests, TLS/real provisioning or authenticated browser |

**Threats and required dependencies:** anonymous/expired-cookie reads, fixation, CSRF login/logout, broken object-level authorization, arbitrary tenant headers/path, cross-tenant mapping joins, misconfigured cookies/HTTP proxies, weak credentials. Production tenant membership, CISO/reviewer/board viewer authorization matrix, account lifecycle, authentication provider, HTTPS and session retention, privacy cohort thresholds, reporting permissions and audit owner **require human sign-off**. These are not approved by this survey. Authentic PatchIt export absent; test-only synthetic fixture Q1 3/10=30% excluded2 must not be presented as a business metric or compliance claim.

**Recommended reversible slice for JR-042–050:** database-owned accounts and server session using framework security, BCrypt and CSRF; no seeded production user; roles constrained to a single tenant membership for prototype; metadata-only authenticated identity; tenant data preview disabled by default and confined to synthetic-only fixtures. Any preview must be enabled explicitly in isolated tests, with bounded pagination and role/membership checks; no live import/report mutation or certification. Later approval must reconcile SSO/identity lifecycle, multi-tenant memberships, privacy/access and release.

**Source checks performed:** GitHub branch and tree/contents GET succeeded (138 tree entries, checked named files). There is no auth runtime feature to execute; positive/negative tests are future JR-043–050 obligations. Reviewer: Builder Lead. Rollback: revert future auth/preview changes independently; immutable V1/V2 untouched.
