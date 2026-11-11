# JR-051 | HTTP CSRF, request budget and export safety survey

Date: 2026-11-11T12:38:54.298Z. Source: 2b9a2ef119fc53ac6f72781f19ca41ee70dae75d on `work/gaugeit-phase-03`. Reviewer: Builder Lead; no owner/security acceptance.

## Actual existing implementation
- Spring Security `SecurityConfig.java` enables CSRF globally, default form-login and logout, server session; default `/api/v1/auth/session` requires auth. Session cookies are Secure/HttpOnly/SameSite Strict, 15-minute inactivity configured in `application.properties`.
- `TenantGuard` rechecks live DB membership before synthetic preview reads, and `TenantPreviewController` enforces page 1..100, offset 0..10000; previews are OFF by default; reports route always 403, no live import/review/export mutations exist.
- `LocalContractController` exposes metadata and denies legacy snapshot 403. Existing Java/PG16 CI 42675906597: 36/36 JUnit; isolated Compose/abuse success. Source baseline not proof of explicit analytics rate limiting, multipart bound, 429, 413, explicit browser CSRF bootstrap, browser/mobile UX or live privacy policy.
- `frontend/` is absent, and no React/browser test exists. No signed PatchIt producer JSON, importer, controlled upload workflow, report export or approved mapping mutation. Therefore original JR-054 positive upload/review requirement cannot be accepted as a production flow.

## Threats and ownership
- Login/logout/import/review/report unsafe methods must require same-origin session CSRF. Expose a no-store token bootstrap for the SPA, never place token in URL or logs. Same-origin proxy only, no wildcard CORS.
- Bound requests (multipart 1 MiB provisional), tenant preview/report request budgets (per server principal with bounded in-memory map), list page count, no-store responses, and always-disabled export until privacy/release approval. Limiters in one JVM do not constitute distributed load control; proxy/CDN and owner thresholds pending.
- Server security ownership: `backend/src/main/java/io/muzoo/ssc/gaugeit/security/`, `web/`, application config, Java/PG16 MockMvc tests. Client owns only UX, not authorization.

## Open dependencies / approvals
Owner/security: authorized tenant roles, real import/mapping mutations, HTTPS session policy, CSRF/token/transport, rate thresholds and distributed protection, response/download size, privacy minimum cohort and retention, real PatchIt schema/digest and producer samples, report sign-off. Recommend fail closed for real exports/import/review and keep synthetic preview opt-in only. No genuine human approval recorded.
