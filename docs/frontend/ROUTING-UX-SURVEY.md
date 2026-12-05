# JR-056 | React routing and authentication UX source survey

**Date:** 2026-11-11T12:50:50.687Z UTC. **Reviewed phase source:** `02887c1d1273f00657d38cea080e39d278c705a2`; **Owner:** GaugeIt frontend, backend auth API owner and security reviewers. Survey DONE, product acceptance not asserted.

## Verified paths and constraints
- Git tree at `02887c1d1273f00657d38cea080e39d278c705a2`: **no `frontend/` root**, no Vite, React or browser test files; root `.gitignore` already ignores node_modules/dist/coverage. Historical `Caddyfile` is an unapproved production template, not a deployment route. Current `docker-compose.yml` launches loopback-only PostgreSQL16 and Java backend, not a SPA.
- Backend provides Spring Security session form login `POST /login`, CSRF bootstrap `GET /api/v1/auth/csrf`, logout `POST /logout`, `GET /api/v1/auth/session`, per-read DB tenant authorization and a default-disabled synthetic-only preview. Secure/HttpOnly/SameSite Strict session cookie and 15-minute idle timeout are configured. No real import, report export or approved tenant dashboard exists.
- Synthetic preview `GET /api/v1/tenants/{tenantId}/snapshots` returns UTC period, cutoff, eligible denominator, numerator and `SYNTHETIC_NOT_APPROVED` when explicitly enabled in isolated testing; do not show a chart or claim current production data. Reports endpoint always 403.
- No actual PatchIt JSON/version/digest, owner-authorized user provisioning/SSO, role matrix, privacy thresholds, accessibility/browser/mobile evidence or finished frontend security review. All remain IN REVIEW.

## Proposed testable UX path
Build a same-origin Vite/React shell under repository root `frontend/` with public `/sign-in` (distinct from Spring backend POST `/login`), guarded `/dashboard` and `/reports`, unknown path not-found, accessible semantic navigation and keyboard focus, viewport-responsive shell. Client only checks session for presentation and does not grant access: backend role/membership/CSRF remain authoritative. On 401 go to sign-in, 403 show forbidden without data, offline/5xx show retry; 200 session but preview disabled or zero rows gives a clearly labelled empty state. Reports unavailable until approved. Keep credentials same-origin and tokens only in memory, not URL/localStorage, with no wildcard CORS or fake accounts.

## Dependencies and owners
Decide supported React/Vite/Node versions and lock/install reproducibly. Security owner must approve HTTPS cookie behavior, session login/logout CSRF, CORS/security headers and CSP before deployment. Product/security owner must approve role/tenant, minimum cohorts, report/retention and producer contract before real data. Test via Node24 CI typecheck/build/unit/DOM and Java21/Postgres16 CI; real browser/mobile keyboard acceptance and independent review still pending. Rollback by removing dev-only frontend, no database migration or service exposure.
