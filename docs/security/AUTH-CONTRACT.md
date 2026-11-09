# GaugeIt provisional v0 session and role contract (JR-042)

**Status: UNSIGNED / IN REVIEW.** This is an internal synthetic-only development contract, not accepted tenant policy, certified assurance or release authorization. Owner review of roles, membership provisioning and retention remains PENDING (DEC-2026-04/05/10). No authentic PatchIt export or real customer account is available. Source baseline Java21/Spring Boot4.1.2, PostgreSQL16; additive future Flyway V3; scope only the GaugeIt-owned backend.

## Storage, authorities and semantics

- `app_users(username VARCHAR(100) PK, password_hash VARCHAR(100), enabled BOOLEAN)` uses a *pre-provisioned* BCrypt hash (cost >= 12). No login/registration default or HTTP provisioning. Only enabled members with exactly one `tenant_memberships(username FK, tenant_id UUID FK, role VARCHAR(24))` may authenticate. One tenant per username **provisional**; tenant assignment is server-only. Tenant UUID is GaugeIt-local, no PatchIt tenant claim trusted.
- Roles `CISO`, `REVIEWER`, `BOARD_VIEWER` are proposed to map to `ROLE_CISO`, `ROLE_REVIEWER`, `ROLE_BOARD_VIEWER`; not accepted privileges. During this slice they grant **zero production metrics/export**. A future signed role matrix and audited membership lifecycle are mandatory.
- Spring Security form login `POST /login` uses `username`, `password` form fields, session cookie `JSESSIONID` HttpOnly/Secure/SameSite=Strict, session fixation change on login, 15-minute idle expiry. CSRF synchronizer token (server-side session) protects login/logout and any future mutations. `POST /logout` revokes session; GET logout is not a state change. No public auth-secret API, password echo or CORS wildcards.
- Authenticated `GET /api/v1/auth/session` returns e.g. `{ "username": "synthetic-reviewer", "tenantId": "11111111-1111-1111-1111-111111111111", "role": "REVIEWER", "source": "SERVER_SESSION" }`; never returns hash, cookie, secret, auth token or arbitrary tenant input. Missing/expired authentication on API -> 401; wrong authenticated tenant -> 403; errors static and bounded. `/api/v1/contract` remains public metadata only; legacy `/api/v1/snapshots` remains 403.
- Future `/api/v1/tenants/{tenantId}/snapshots` synthetic preview must require matching principal tenant and allowed role, plus explicit `gaugeit.synthetic.preview.enabled=true` in test-only environment. Disabled by default regardless of role; non-synthetic rows never returned. Reporting start inclusive/end exclusive and cutoff UTC, eligible assets denominator and affected numerator integer; eligible=0 => rate N/A; no controls deemed certified. Limit 1..100, offset 0..10000.

## Test matrix / acceptance limits

| Case | Input | Expected |
| --- | --- | --- |
| Login | test-provisioned enabled user, correct BCrypt password, valid CSRF | 302 redirect and server session; `/api/v1/auth/session` returns exact tenant/role |
| Logout | POST with same session and valid CSRF | session invalidated; subsequent authenticated API 401 |
| Unauthorized | no/expired session, bad password or disabled/unmapped user | no data; 401 API, invalid login, no account existence disclosure |
| Mutating CSRF | POST /login or /logout without token | 403 and no granted session/state mutation |
| Tenant tampering | A session requests B path/header/UUID | 403 or 404; never returns B assets/mapping IDs |
| Legacy endpoint | GET /api/v1/snapshots | 403 and no data, independent of login |
| Privacy/real reports | preview off or no approved PatchIt/retention | fail-closed, no real import/export/compliance claims |

**Fixture:** synthetic and SQL-seeded test UUIDs only; no genuine producer sample exists, so original JR-042 signed producer/customer evidence criterion remains IN REVIEW. Tests planned JR-044/045/049/050 via Maven Java21/PostgreSQL16 CI with positive, negative, CSRF and exact 3/10=30% synthetic count assertions. Rollback: remove V3 and code only before migration acceptance; after deployment use forward-only migration, never drop live users.
