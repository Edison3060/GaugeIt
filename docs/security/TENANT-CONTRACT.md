# Tenant-scoped preview authorization contract: JR-047

**Status:** UNSIGNED / IN REVIEW, 2026-11-09 UTC. Owner membership, authorization, review and privacy policy not approved. Scope is isolated synthetic-only development on GaugeIt phase03; no PatchIt producer-owned tenant assertion, live data, export or certification.

## Inputs, identity and control flow

- `TenantGuard.requireTenant(Authentication, UUID)` takes **server-created** `TenantPrincipal` populated from database username, UUID tenant ID and one of CISO/REVIEWER/BOARD_VIEWER; every call additionally checks current `app_users.enabled` and matching `tenant_memberships` in PostgreSQL. Revocation/role change denies subsequent reads even with an old session.
- Headers `X-Tenant-ID`, request JSON, URL tenant UUID and any JWT-like string are NEVER authoritative. The `{tenantId}` path is used only as an object selector, equality-checked with the session's server principal before any SQL access. An unauthenticated API request -> 401, wrong tenant/disabled/revoked/unauthorized role -> 403. Guessing a foreign snapshotId or mappingId -> no foreign record, with no mutation.
- Synthetic preview must be a read-only optional path `GET /api/v1/tenants/{tenantId}/snapshots?limit=20&offset=0`; default `gaugeit.synthetic.preview.enabled=false` results in 403 regardless of role. Prototype CISO/REVIEWER/BOARD_VIEWER role allowed to read synthetic snapshots only when opt-in true in isolated tests; zero real producer fields or customer data accepted.
- Response (only with opted-in test fixture): `[ {"snapshotId":"synthetic-q1","sourceNamespace":"PatchIt-mock","sourceSchemaVersion":"gaugeit.patchit.provisional.0","reportingStartUtc":"2026-01-01T00:00:00Z","reportingEndUtc":"2026-04-01T00:00:00Z","sourceCutoffUtc":"2026-04-02T00:00:00Z","reportingTimezone":"UTC","populationMethodId":"distinct-eligible-assets-v0","eligibleAssets":10,"affectedAssets":3,"excludedAssets":2,"affectedPercent":30,"dataStatus":"SYNTHETIC_NOT_APPROVED"} ]`. Count units distinct eligible assets; affected numerator; excluded OUTSIDE denominator; zero eligible -> `affectedPercent:null` (N/A), not false zero. Source version and method are provisional, source cutoffs are UTC instants.
- Optional `GET /api/v1/tenants/{tenantId}/mappings` list is available only to CISO or REVIEWER in test preview, with `mappingId`, `snapshotId`, `reviewState=CANDIDATE|REVIEWED` and `assurance=NOT_CERTIFIED`, **never** evidence text or compliance assertions. SQL must include tenant predicate and synthetic snapshot join; bounded pagination. BOARD_VIEWER may view aggregate snapshot preview but not mapping reviews. Real mapping reviewer independence unapproved.
- `GET /api/v1/tenants/{tenantId}/reports/{reportId}` remains 403 regardless of role, tenant or report UUID, with tenant check first; no approved report generation/exposure. Legacy `/api/v1/snapshots` fixed 403; producer import and report mutations absent.

## Abuse, boundary and test evidence obligations

| Test-only input | Expected safe outcome |
| --- | --- |
| A enabled and CISO, A synthetic 3/10 Q1, B synthetic 6/12 same snapshotId | A list shows ONLY own 3/10, B excluded; cutoff/method preserved |
| A REVIEWER, A REVIEWED mapping and B mapping | A mapping listed `NOT_CERTIFIED`; B mapping not listed |
| A BOARD_VIEWER maps route | 403; snapshots demo allowed in opted-in test only |
| A requesting `/tenants/B/...`, B report UUID or tampered `X-Tenant-ID` | 403; no cross-tenant rows |
| A guesses B snapshot UUID/opaque ID | No record from B; 404 or empty scoped result |
| Anon, invalid/expired cookie, revoked membership, disabled preview | 401/403 and no mutation |
| limit=0/101 or offset<0/>10000; SQL injection strings | fixed 400 for page, no unbounded data, bound SQL params |

**Real producer example:** NONE; synthetic Q1 only. **Owner signatures:** NONE. Human acceptance, actual role matrix, tenant lifecycle/revocation latency, mapping review governance, source ID namespace and customer privacy threshold still pending. This contract cannot be labeled DONE. Keep SQL immutable and use additive changes only; test using real GitHub Actions Java21 + PostgreSQL16, not a mock producer. Rollback preview off; existing V1/V2/V3 migrations retained.
