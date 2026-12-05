# JR-057 | Provisional React auth and routing UX contract

**Status:** UNSIGNED / IN REVIEW, 2026-11-11T12:52:57.573Z. Baseline 30b5077124b232e2cbf38467cbf99454fd100767. Reviewer Builder Lead only. Authentic PatchIt export and production privacy/auth policy absent.

## Browser routes and authorization
- /sign-in: Public, labelled username and password form. GET /api/v1/auth/csrf to acquire session-bound X-CSRF-TOKEN, POST /login application/x-www-form-urlencoded, credentials same-origin. POST redirects are NOT proof of authentication: always GET /api/v1/auth/session. On 200 navigate to /dashboard. Invalid login exposes generic error, no username existence disclosure. No default accounts.
- /dashboard: protected server session GET /api/v1/auth/session. Valid JSON has username, tenantId (UUID string), role CISO/REVIEWER/BOARD_VIEWER, source SERVER_SESSION. Tenant/role must come from server, not client header or URL. 401 triggers sign-in, 403 forbidden, network failure retry; no state leaks. Display truthful "No approved posture data available" until authentic vetted metrics and privacy rules exist. Opt-in local synthetic preview must never be marketed as current/customer data.
- /reports: same verified auth gate, displays "Reports unavailable pending review"; no button to download and no certification claim. Real backend reports always forbidden.
- Unknown browser path: accessible not-found with navigation, no data access. Public sign-in path purposely differs from Spring backend POST /login.
- Authenticated logout: GET new CSRF after login, POST /logout with header and same-origin cookie, then clear UI identity and redirect to /sign-in. No tokens or identity in localStorage, URL/query or third-party calls. No wildcard CORS.
- State model: checking, authenticated, anonymous, forbidden, offline. Protected direct deep links perform server GET before rendering content. Visible error status role=alert and retry; loading status role=status.

## Accessibility/responsive acceptance matrix
- Keyboard Tab to skip-navigation, labelled username, password and submit; semantic main/heading/navigation landmarks and visible focus. Responsive mobile width at least 320px with wrapping nav and no horizontal overflow under tested DOM/CSS.
- Valid test account session and empty preview -> dashboard empty state, no invented rate/period/freshness. Reports -> pending message with no certification. Missing/expired session -> sign-in no residual username. Wrong role/403 -> forbidden; server outage or missing API -> retry; unknown deep link -> 404.
- Server owns CSRF, memberships, query/size/rate, snapshots. Client route is only UX. No real import/review/report action, PatchIt producer JSON, control acceptance, genuine browser/mobile or independent accessibility evidence yet.

## Verification limits and decision
Use pinned React19 stable, React Router7, Vite8, Node24 CI and TypeScript. Run typecheck, build and DOM tests with synthetic account stub but also real Java/PostgreSQL security checks. Proxy /api and backend POST /login and /logout only in local Vite dev. No deployment. Owner/security must ratify identity, HTTPS session/proxy/CSP, roles, privacy/retention, import/export and genuine source provenance/denominator before phase acceptance. Signed owner approval NONE; remain IN REVIEW.
