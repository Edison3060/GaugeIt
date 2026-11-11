# JR-052 | Provisional HTTP security and SPA contract

Status: **UNSIGNED / IN REVIEW**, 2026-11-11T12:41:53.160Z. Owner/security reviewer signature NONE. Implementation target Java21/Spring Boot4.1.2/PostgreSQL16, one-way synthetic PatchIt v0. This is a reversible internal specification, not production policy.

## Endpoints, types, response examples, semantics
- `GET /api/v1/auth/csrf` is same-origin, public, `Cache-Control: no-store` JSON: `{ "headerName": "X-CSRF-TOKEN", "token": "<opaque server session-bound value>" }`. It sets/uses a server session, not a URL/query token. Token is distinct from HttpOnly Secure SameSite Strict `JSESSIONID`. Re-fetch after login/logout. No wildcard CORS. No credentials/source files returned. Actual headerName supplied by Spring Security.
- `POST /login` form `username,password`, and `POST /logout` require CSRF header from current session; 302 on valid form, 403 on absent/invalid token. Browser `fetch` uses `credentials:same-origin`; GET `/api/v1/auth/session` (200 `username,tenantId(UUID),role,source`, 401 unauth, 403 revoked) verifies role from server state, not client header.
- `GET /api/v1/tenants/{tenantId}/snapshots` and `/mappings` require tenant's server-derived current role + enabled DB membership; response synthetic-only if explicit opt-in. Read rate `60 requests / rolling 60s / authenticated username+tenant`, bounded in-memory LRU 2048 keys, HTTP 429 `Retry-After:60`. One JVM only: future proxy/distributed budget required before production.
- `POST /api/v1/tenants/{tenantId}/imports`, mapping review mutations and report/download/export are NOT approved, must remain disabled (403/404, no persistence). CSRF remains active even when route absent. Legacy `/api/v1/snapshots` fixed 403. No real customer upload, raw source or export path.
- Request declared `Content-Length > 1,048,576` bytes rejected HTTP 413 with static JSON error `REQUEST_TOO_LARGE`, servlet multipart file+request each max 1MiB; chunked proxy-level cap needs independent verification. Preview output body >65,536 bytes blocked before being sent (503 `RESULT_TOO_LARGE`); page `limit=1..100,offset=0..10000` remains server bound. 429/413/503 error envelope fixed ≤256 bytes, `no-store`, no source bytes echoed.
- Valid bounded browser flow: fetch CSRF, POST form login, read session, authorized synthetic GET optional; no approved import/mapping mutation to demonstrate. 0 eligible means null rate, UTC reporting and cutoff, synthetic 3/10 =30%, excluded=2 outside population. Reviewed control remains NOT_CERTIFIED. Genuine PatchIt producer fixture absent.

## Abuse matrix and acceptance gaps
| Input | Expected |
|---|---|
| Missing/forged CSRF on login/logout or future unsafe route | 403; session unchanged |
| Valid CSRF + synthetic preview under rate and size caps | 200; 3/10 with correct period and N/A for zero denominator |
| 61st per-minute tenant preview, same principal | 429 no export/data mutation; 60s Retry-After |
| >1MiB declared body | 413, static small JSON; multipart size config still requires real container test |
| Oversize serialized tenant preview output | 503, no partial sensitive body |
| Anonymous/expired/revoked member or foreign tenant | 401/403; no data |
| Real import, mapping edit or report download, even valid browser | 403/404; no data mutation until approvals |

Owner decision PENDING: role/tenant provision, CSRF and HTTPS policy, production per-user/global rates, file/response byte caps, import/export authorization, retention, approved minimum cohort, genuine PatchIt source version/hash/denominator and control reviewer. No user-approved mutation or certification claims. Rollback: disable synthetic preview, revert dev-only filter/SPA before acceptance; no live data or migration affected.
