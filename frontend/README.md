# GaugeIt test-only React shell (Session06 JR-058)
No live PatchIt data, report downloads, compliance certification, or production deployment. Routes: /sign-in, /dashboard, /reports. React navigation does not authorize API; server session/CSRF/tenant membership are authoritative. The dashboard displays a truthful empty state even after sign-in.

For isolated local development start the Java/PostgreSQL16 backend with configured test-only users and HTTPS cookie constraints, then run `npm install`, `npm run dev` in frontend/. Vite serves on localhost and proxies same-origin /api and POST /login, /logout to localhost backend. Browser login cookies marked Secure require an appropriate local HTTPS test configuration and cannot be treated as production verification.

Node24 GitHub CI executes npm install/typecheck/test/build. Direct dependencies are pinned; npm lockfile and supply-chain reproducibility still need validation before release. Owner role, privacy, retention, producer version/schema and authenticated browser acceptance pending. No default users are provisioned. Do not deploy.
