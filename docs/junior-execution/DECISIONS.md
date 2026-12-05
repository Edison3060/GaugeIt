# GaugeIt: owner-reserved decisions and routine design choices

Existing suite scoping questions are **not approvals**. Log decisions with explicit status and cite the affected original JRs.

### DEC-YYYY-NN | PENDING | JR-XXX | Title
- **Exact question requiring owner approval:**
- **RECOMMENDED ANSWER:** Best-supported option FIRST.
- **Why:** Grounded evidence, numerical consequences and risks.
- **Alternatives / trade-offs:**
- **Blocked JR IDs:** Exact dependent steps; continue unrelated safe work.
- **Owner approval and timestamp:** Pending until answered.
- **GitHub issue, commit or PR:**

### YYYY-MM-DD | Routine engineering decision | JR-XXX
- **Selected implementation and rationale:**
- **Alternatives and why rejected:**
- **Test/rollback evidence and Git SHA:**

_No JR execution-session decisions have yet been recorded._

### DEC-2026-01 | APPROVED APPROACH; DETAILS PENDING | JR-002–JR-005 | Leadership periodic report/view boundary
- **Exact question requiring owner approval:** May GaugeIt proceed with an initially **read-only periodic aggregate report shell**, sourced exclusively from manual offline PatchIt JSON, with ALL ratio/chart views unavailable until signed populations, metric methods, user roles/tenant policy and source freshness thresholds exist? Which leadership roles and permitted aggregate categories are approved for the first shell?
- **RECOMMENDED ANSWER:** Approve the **offline, tenant-authorized read-only summary boundary** now and keep numerical/report claims and sensitive asset identifiers disabled until separately approved schema, denominators, freshness and access policy. Preserve explicit source cutoff and methodology in any eventual display.
- **Why:** Locked suite architecture already prohibits live ticket access; the first-pass GaugeIt Product Spec is unsigned, no actual PatchIt producer payload exists, and missing denominators could produce misleading charts. This option avoids false status or privacy exposure while enabling later implementation.
- **Alternatives / trade-offs:** (a) Develop provisional chart and fake payload now: faster demo but hardcodes owner-reserved schema/denominators and risks rework; **reject**. (b) Live PatchIt DB/API queries: violates suite boundary; **not an option**. (c) Wait for every policy before even designing UI: safest but delays independent boundary documentation.
- **Blocked JR IDs:** JR-002 contract acceptance; JR-003 implementation; JR-004 output verification; JR-005 runtime negative tests. JR-006 survey remains independently eligible.
- **Owner approval and timestamp:** 2026-11-06 owner approved the recommended offline reporting *approach only* in the current chat; role/population/freshness definitions and detailed contract acceptance remain pending. See owner follow-up below.
- **GitHub issue, commit or PR:** `work/gaugeit-phase-01`; see JR-002 checkpoint and STEP-LOG.

### DEC-2026-02 | APPROVED APPROACH; PRODUCER CONTRACT PENDING | JR-007–JR-010 | PatchIt producer-owned versioned posture metrics handoff
- **Exact question requiring owner approval:** Require a field-by-field producer+consumer signature and an actual PatchIt-generated JSON fixture before implementing or accepting GaugeIt's importer? Confirm source/tenant namespace, time-window boundaries, freshness rule, eligible populations/denominator/exclusions, metric methods/units and unknown-version/conflict/overlap handling when the producer is ready.
- **RECOMMENDED ANSWER:** **Yes: keep JR-007–JR-010 blocked** pending a real PatchIt export, producer-owned versioned JSON Schema (Draft 2020-12 suggested, subject to producer compatibility), signed metadata/units, tenant/freshness/denominator rules, and positive, stale, sparse and invalid fixtures. Default to fail-closed for unknown versions, undefined semantics or absent cutoff; show N/A for zero denominator. No backward workflow or direct DB/API access.
- **Why:** Current PatchIt repo main `7720806e3384574f07ae3713f75220aa4183b90e` has 48 tracked planning/config files but no producer source, exported payload or tests (checked 2026-11-06). Suite handoff research is explicitly a 2026-11-02 **draft for approval**, not signed. A consumer-chosen schema would claim unsupported compatibility and could hide cohort or age errors.
- **Alternatives / trade-offs:** (a) Fake producer payload + provisional consumer parser gives a fast demo but high risk of schema drift and false coverage; **reject**. (b) Build consumer-owned schema and ask PatchIt to conform later shifts producer ownership and can break releases; **reject**. (c) Direct PatchIt database/API queries bypass a signed JSON handoff; **prohibited**. (d) Wait for real producer but prepare an unsigned field and test checklist now; **recommended**.
- **Blocked JR IDs:** JR-007 signing; JR-008 build; JR-009 authentic normal-path producer/consumer test; JR-010 real negative/fail-closed test. Later importer and metrics phases also depend on this but are OUTSIDE Session 01.
- **Owner approval and timestamp:** 2026-11-06 owner approved the producer-first *process only* in the current chat; producer/consumer version, denominator, methodology and real sample remain pending. See owner follow-up below.
- **GitHub issue, commit or PR:** `work/gaugeit-phase-01`, JR-007 checkpoint, SESSION-01-READINESS.md.

### 2026-11-06 | DEC-2026-02 research addendum (not owner approval)
- Official JSON Schema https://json-schema.org/specification confirms Draft 2020-12 as current published dialect when checked 2026-11-06; format annotations alone are not an exhaustive UTC validation control: https://json-schema.org/draft/2020-12/json-schema-validation . OWASP API1 broken object-level authorization and API4 resource-consumption risks motivate future tenant/size checks: https://api-security.owasp.org/editions/2023/en/0x11-t10/ .
- Contract and field acceptance remains **PENDING** despite subsequent owner approval of the producer-first process: neither standards publication nor an illustrative field table constitutes a PatchIt producer contract, signed method, privacy/tenant policy, authentic fixture or working validation tests.

### 2026-11-06 | Owner follow-up to DEC-2026-01 | RECOMMENDED APPROACH APPROVED, IMPLEMENTATION GATES OPEN
- **Owner instruction:** "Do what you recommend, then proceed until the step you are supposed to." This approves the previously recommended *operating approach* and is NOT evidence that missing product details have been decided.
- **Approved:** An offline, tenant-authorized, read-only periodic leadership reporting shell may be designed. No numerical charts, risk/compliance claims, sensitive asset identifiers or tenant reports may be exposed until approved population, denominator, method, source cutoff, permitted role/tenant model and privacy controls exist and are enforced by a tested server.
- **Still pending approval:** Exact authorized roles, tenant/organization mapping, aggregate/report types, privacy/minimum cohort/retention policy, denominators and counting populations, freshness threshold and semantics, plus genuine PatchIt bytes. JR-002 specification cannot yet meet full acceptance, and JR-003–JR-005 remain blocked on that contract and absent application runtime.
- **Alternatives rejected:** Build fake/population-dependent charts now or connect live to PatchIt; these are incompatible with the approved constraints.
- **GitHub:** Session 01 owner-decision follow-up on `work/gaugeit-phase-01`; no production deployment, source-code modification or next session authorization.

### 2026-11-06 | Owner follow-up to DEC-2026-02 | PRODUCER-FIRST PROCESS APPROVED, SCHEMA NOT APPROVED
- **Owner instruction:** The same explicit approval of the recommendation, not of unspecified JSON fields or downstream producer authority.
- **Approved:** Require a real PatchIt-generated `posture-metrics.json` payload and producer-owned versioned contract with producer/consumer sign-off before any GaugeIt importer can be accepted. Draft 2020-12 is a candidate subject to compatibility review. Require supported versions, tenant/source namespace, UTC windows and cutoff, named populations and units, methods, duplicate/overlap rules and tested invalid/stale/sparse cases. Fail closed on unsupported schema/method or absent cutoff; zero denominator is N/A, never zero risk.
- **Still missing:** Real producer source and export, authenticated consumer, signed versioned field/nullability/method definitions, roles/privacy, source freshness, numeric population and window policies, positive/negative fixtures and executed tests. PatchIt main `7720806e3384574f07ae3713f75220aa4183b90e` was rechecked on 2026-11-06: 48 planning/config files, no application source or posture schema. JR-007–JR-010 still BLOCKED.
- **Alternatives rejected:** Consumer-invented schema/mock claimed as producer output; direct PatchIt database/API access.
- **GitHub:** `work/gaugeit-phase-01`, docs-only decision follow-up. Owner approved the *process*, NOT unknown fields, producer acceptance or Session 02.

### DEC-2026-03 | OWNER-DELEGATED PROVISIONAL ASSUMPTIONS | JR-002–JR-010 | Synthetic PatchIt adapter
- **Owner authorization:** On 2026-11-06, owner directed the Builder Lead to assume other applications' behavior and connect to GaugeIt without holding development blocked, with real features to be merged later.
- **Selected approach:** Introduce a distinctly labeled, local synthetic-only reference contract `gaugeit.patchit.provisional.0` with known-value fixture, in-memory immutable snapshot identity, no network/outbound PatchIt connection, in-process mocked tenant roles, fail-closed version/metric checks, cutoff age, source-window conflict and denominator N/A handling. Apply independently of PatchIt implementation and do NOT alter PatchIt.
- **Not decided by this authorization:** Actual producer schema, production authentication/roles, tenant namespace, privacy/retention, real reporting denominators or method versions, release freshness threshold or compliance interpretations. Provisional fixture is not proof of producer/consumer interoperability.
- **Approach comparison:** Real-schema wait prevents synthetic progress but is unnecessary under owner's new delegation; a synthetic-only reference keeps work moving without masquerading as producer output. Live DB/API coupling violates the suite architecture.
- **Review and release gate:** Original acceptance items needing a genuine producer payload, compiled Spring backend, persisted API/browser UI and real security/CI testing remain IN REVIEW; must be verified before release or accepted phase merge. Session ceiling JR-010, no Session 02.

### DEC-2026-04 | PENDING OWNER POLICY | JR-012–JR-015 | Minimum cohort, roles and retention
- **RECOMMENDED ANSWER:** Fail-closed operationally and keep all actual reports/exports disabled until the owner approves role/tenant mapping, minimum group and complementary-cell thresholds, retention/deletion and sensitive identifier classification. Permit `preview-privacy-v0` with synthetic group size 5 **only in test reference**.
- **Why:** A test threshold is not a real privacy policy. Total and complementary-cell size checks reduce synthetic small cohort leakage; do not claim production anonymity or allow raw identifiers.
- **Alternatives:** No preview delays tests; permissive aggregate export risks disclosure; broad live connector violates isolation. Recommended synthetic-only test adapter is reversible.
- **Affected JRs:** JR-012–JR-015 IN REVIEW until signed policy and production auth; JR-002–JR-005 also keep full acceptance pending.
- **Approval:** PENDING, owner delegation to use provisional assumptions is NOT approval of group size, role map or retention.

### DEC-2026-05 | PENDING REVIEW APPROVAL | JR-017–JR-020 | Mapping and certification
- **RECOMMENDED ANSWER:** Allow preview `candidate` and `reviewed` records only with explicit framework ID/version, reviewer and limitations, and `validated` only after real authorized control testing verified in production. No certification from mappings.
- **Why:** Review of a candidate crosswalk cannot establish control implementation or compliance. Tests cannot substitute human audit evidence.
- **Alternatives:** Treat reviewed as compliant (unsafe, reject) or omit review lifecycle (less useful, reject).
- **Approval:** PENDING compliance owner and reviewer, scope restricted to synthetic harness.

### 2026-11-06 | DEC-2026-04/05 execution review | NOT AN OWNER OR COMPLIANCE SIGN-OFF
- Synthetic reference Node 24 regression is 42/42 PASS at GitHub Actions run 42227990047, with known 6/12=50% privacy preview and explicitly no certification; 3/10 original synthetic sample withheld under test-only minimum group five.
- This **does not** approve minimum cohort, roles, tenant namespace, retention, genuine PatchIt contract, actual control tests, framework edition, reviewer authority or report wording. DEC-2026-04 and DEC-2026-05 remain PENDING. Phase 01 accepted merge remains blocked. Recommendation unchanged: keep production exports and validated claims disabled until verified policy and control evidence.

### DEC-2026-06 | 2026-11-07T04:27:26.975Z | Provisional backend version and readiness scope (JR-022)
- **Recommended and selected for reversible development:** Java 21, Spring Boot 4.1.2 GA, Boot-managed Flyway/JDBC, PostgreSQL 16; bind localhost by default and expose only Actuator health/readiness with JDBC included. Build on stacked phase branch, never accept Phase 01 gate by implication.
- **Why:** published Boot 3.5.16 is last 3.5 OSS release (https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now); Boot 4.1.2 announced 2026-10-23 (https://spring.io/blog/2026/10/23/spring-boot-4-1-2-available-now). Avoid unmaintained base when starting new backend; Boot 4 is a deliberate candidate divergence from old spec, pending owner build stack approval.
- **Alternatives rejected for this phase:** Boot 3.5.16 EOL; unsupported release candidates; H2 substitution as proof of PostgreSQL schema; public/unauthenticated metrics API.
- **Pending:** CI actual compile and database tests; owner ratification of stack, authenticated policy, infrastructure and production exposure, real PatchIt schema. JR-022 IN REVIEW, not signed approval.

### DEC-2026-07 | 2026-11-07T04:31:53.966Z | Provisional Phase 02 database model, pending owner/data governance review
- **Selected:** PostgreSQL 16 GaugeIt-owned V1 Flyway tables for local tenant UUID, immutable synthetic-only provenance snapshot and candidate/reviewed mappings with composite cross-tenant FK. Declared source version `gaugeit.patchit.provisional.0` explicitly non-production; no actual import endpoint or certification state.
- **Rationale:** Preserves origin, period and numerator/denominator without inventing real producer semantics; immutability and FK/PK constraints are enforceable now. No raw customer JSON or operational tickets. Future signed producer contract requires explicit migration, adapter and authentication review, not silent acceptance.
- **Alternatives:** shared PatchIt DB (prohibited), broad JSONB unvalidated operational payload (privacy risk), treating mapping review as validated compliance (false claim). No Phase 01 acceptance override.
- **Unapproved:** production tenant/access mapping, retention and minimum cohorts, real producer version, reviewed controls/evidence authority, overlap policy, actual data import. JR-027 IN REVIEW.

### 2026-11-07T04:36:45.036Z | JR-030 migration validation correction to DEC-2026-07
- Initial test run 42339075369 FAIL (13/14). Flyway default future migration exception would allow unexpected applied schema V999, inconsistent with specified fail-closed contract. Selected empty `spring.flyway.ignore-migration-patterns` (and isolated Flyway test override), retaining validation on migrate. Tradeoff: a DB with a newer migration cannot start an older binary; this is intentional until explicit controlled upgrade/rollback plan. No schema history tampering or repair command used. Need real CI confirmation, not accepted at commit time.


### DEC-2026-08 | 2026-11-08T09:55:17.617Z | JR-032 | Explicit UTC-only synthetic domain V2
- **Selected reversible design:** type immutable synthetic snapshots in Java records and persist `reporting_timezone='UTC'` through additive Flyway V2; reuse V1 tenant/scoped identity, provenance and counts; no raw producer data or authenticated API.
- **Why:** Original v0 is UTC-only; explicit timezone keeps a source fact rather than relying on JVM default. Derived percentages N/A for zero denominator. Reject non-UTC rather than guessing offsets.
- **Alternatives:** Store arbitrary timezones (not producer-approved); overwrite V1 (breaks applied migrations); dynamic customer JSON (privacy/release breach). Rejected.
- **Pending:** Real PatchIt sample/producer signature, tenant authorization/retention and metric methodology approval. This is not product owner sign-off, PR approval or release authorization; JR-032 remains IN REVIEW.


### DEC-2026-09 | 2026-11-08T10:03:23.666Z | JR-037 | Local-only Compose and fail-closed HTTP
- **Selected:** replace old root Compose with backend/DB only, force local host 127.0.0.1 binds, required env, nonroot backend container, real CI Compose config/up. Keep /api/v1/contract metadata-only and snapshots 403 until authenticated tenant rights exist. Bound page 1–100/0–10000 and static error payloads.
- **Why:** old public Postgres and public backend host mappings are unsafe; a synthetic database adapter must not become an unapproved dashboard API.
- **Rejected:** publish 5432/8080 on all interfaces, retain nonexistent frontend placeholder, invent users/privacy policy or expose raw source aggregates. Separate production deployment remains forbidden.
- **Pending:** actual Compose/HTTP CI and owner policy/signed producer, real security. Not production or human contract approval.

### DEC-2026-10 | 2026-11-09T18:27:43.688Z | JR-042 | Provisional one-tenant server-owned identity (PENDING policy)
- **RECOMMENDED reversible implementation:** Authenticated server session with PostgreSQL users/membership provisioned offline (no default user or public registration), BCrypt12 password hashes, Spring Security CSRF for all unsafe methods including login/logout, strict HttpOnly/Secure session cookie, 15-minute inactivity timeout, roles CISO/REVIEWER/BOARD_VIEWER. One tenant per login for test-only preview, no client-provided selection; preview disabled by default.
- **Why:** Ensures tenant context cannot be forged by a URL/header and avoids exposing synthetic imports while policy is unresolved. Test fixtures are synthetic; roles and tenant assignments have not been signed. Official references dated 2026-11-09: https://docs.spring.io/spring-security/reference/7.0/servlet/authentication/passwords/form.html ; https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html ; https://docs.spring.io/spring-boot/reference/web/servlet.html .
- **Rejected:** placeholder hard-coded credentials, trusting X-Tenant-ID, disabling CSRF for sign-in, enabling all snapshot data, treating reviewed mapping as certification.
- **Owner approval required (NOT GRANTED):** real account identity lifecycle/SSO, role matrix and reviewer independence, tenant membership authority, HTTPS/session cookies, retention/privacy/export controls, correct PatchIt producer sample. Affects JR-042–050 and Phase03 acceptance; subsequent synthetic implementation IN REVIEW. No deployment.

### DEC-2026-11 | 2026-11-09T18:34:50.205Z | JR-047 | Per-request tenant membership recheck and synthetic-only preview (PENDING policy)
- **Recommended reversible design:** Require database-authoritative enabled account + matching tenant UUID/role every read, not just sign-in, and constrain all selects by same tenant; fail 403 for mismatch/revocation. Opt-in read-only synthetic 3/10 data and mock REVIEWED mapping state in isolated tests; default disable. No real report access.
- **Why:** A JDBC repository method accepting tenant UUID is not a complete authorization boundary. Membership can be disabled after session issuance. Composite tenant+snapshot FK prevents cross-tenant mapping joins; guard prevents URL/header spoof. No tenant policy or external PatchIt ID ownership approved.
- **Alternatives rejected:** trust tenantId request/header, rely solely on login-time membership/role, enable synthetic preview for all users, treat REVIEWED as compliance certified, tenant switching without audit.
- **Pending owner decision:** actual role/membership matrix, multi-tenant identity model, privacy minimum cohorts/export and revocation semantics, evidence governance (JR-047–050); status IN REVIEW not accepted.

### DEC-2026-12 | 2026-11-11T12:41:53.160Z | JR-052 | Provisional SPA CSRF and HTTP safety caps (PENDING owner/security)
- **Recommended reversible design:** Keep Spring Security synchronizer CSRF in HttpSession, add explicit same-origin JSON token bootstrap for React and refresh after authentication; rate limit per server-authenticated principal at 60 tenant requests/min in one JVM (2048-entry bounded LRU), cap declared HTTP request at 1MiB/multipart at 1MiB and tenant preview serialized body at 64KiB; static 429/413/503, no-store and Retry-After. Continue deny all real import, mapping edit, report and export.
- **Why:** No owner-approved import/export roles, privacy/retention, genuine PatchIt schema, distributed rate architecture or final transport policy. Testable reversible caps prevent development preview from becoming an open data service.
- **Alternatives rejected:** disable CSRF for SPA, expose bearer secret in URL, enable import/mapping mutation based on synthetic data, unlimited exports, trust forwarded tenant. Production proxy-level limits/independent security review remain required.
- **Approval:** NONE. Original JR-052, JR-053–055 IN REVIEW; no release or phase-merge acceptance.

### DEC-2026-13 | 2026-11-11T12:52:57.573Z | JR-057 | Provisional same-origin React shell (PENDING approval)
- **Recommended choice:** React19 stable/React Router7/Vite8/Node24 TypeScript, /sign-in distinct from Spring backend /login, protected dashboard/reports and 401/403/offline. Browser roles never authorize backend; server sessions and CSRF remain authoritative. No current metrics, real importer or report download.
- **Why/alternatives:** UI-only navigation with no customer data is reversible; reject JWT/localStorage and client-derived tenant or fake reports. Backend HTML template instead would not satisfy original React roadmap. HTTPS cookie, CSP, privacy, production gateway and independent mobile/accessibility review remain mandatory.
- **Sources:** React https://react.dev/versions and https://www.npmjs.com/package/react, Vite https://vite.dev/releases, Router https://reactrouter.com/api/declarative-routers/BrowserRouter checked 2026-11-11. Owner review NONE; JR-057–060 IN REVIEW for original gates.

### 2026-11-11T12:59:03.936Z | DEC-2026-13 tooling correction | JR-060
- Vite8.3.6 and Vitest4.0.14 on Node24 caused duplicate incompatible Vite7 vs Vite8 plugin TypeScript types at Actions 43024765441. Select Vitest5.1.0 with Vite8 installed as direct peer (official https://vitest.dev/guide/migration/ and https://vitest.dev/releases.html, checked 2026-11-11). No change to browser auth, CSRF, tenant guard or privacy; evidence needs fresh CI before any readiness claim.

### DEC-2026-14 | 2026-11-11T19:30:00.519Z | JR-062–JR-065 | PROVISIONAL parser, genuine producer acceptance PENDING
- **Recommended implemented choice:** Strict internal synthetic-only `gaugeit.patchit.provisional.0` parser, exact fixture fields, Jackson3 duplicate-key protection, bounded 8KiB original bytes, source SHA256, caller-provisioned source tenant alias distinct from local UUID; no HTTP upload. Producer still owns actual schema and signed sample.
- **Why:** Existing Java V1 accepts synthetic-only and cannot substantiate real producer method/tenant/source signatures. A replaceable boundary permits local tests without inventing production acceptance.
- **Alternative rejected:** Accept arbitrary real JSON or trust source-asserted tenant; direct PatchIt API/DB; silent mapping. Owner and PatchIt/independent security acceptance PENDING. Sources official Boot4 Jackson3 docs https://docs.spring.io/spring-boot/4.0/reference/features/json.html and StreamReadFeature https://javadoc.io/static/tools.jackson.core/jackson-core/3.2.2/tools.jackson.core/tools/jackson/core/StreamReadFeature.html checked 2026-11-12. Rollback class/method; no production state. INT-008.

### DEC-2026-15 | 2026-11-11T19:34:28.561Z | JR-067–JR-070 | Immutable synthetic import attempt journal, not production approval
- **Recommended selected implementation:** private transactional PostgreSQL row lock on local `tenant_scopes`, compare original-byte digest before insert, append immutable IMPORTED/DUPLICATE/CONFLICT attempt metadata with no raw payload. V4 additive migration, existing immutable V1 snapshots preserved. Only PatchIt-mock source allowed while producer source/ID key ownership unresolved.
- **Why:** prevents duplicate snapshot metrics and changed-ID overwrite in a reversible local one-way adapter; no unreviewed real PatchIt upload. Avoid trust in payload tenant (caller-provisioned alias), no public HTTP mutation or retention deletes.
- **Alternatives rejected:** optimistic duplicate insert exception with lost attempt audit, raw JSON retained in DB, silent UPSERT, accepting same ID with changed content, direct PatchIt DB/API, globally enabling upload. Owner tenant/retention/privacy/real producer/multi-source approvals and independent tests still PENDING. INT-009.

### 2026-11-11T19:50:24.191Z | Session07 JR061–070 evidence review, NOT owner approval
- Chosen DEC-2026-14/15 safe provisional directions implemented; source ee702111 GitHub Actions Java21/PostgreSQL16 59/59 + Compose PASS; frontend 8/8 and JS synthetic 42/42 PR CI PASS, no real producer proof. Read-only PatchIt main tree `9b492fb2783cdfd3ee37968b3c7a585e2b6c5624` remains planning-only, exporter/source/sample absent. Sign-off on version, tenant, source identity, overlap, retention and auth/privacy NOT obtained; no release or phase acceptance. Previous CI failures, fixes and all JRs in SESSION-07-READINESS.md.

### DEC-2026-16 | 2026-11-22 | JR-072–JR-075 | Provisional complete-window chronology

Choose adjacent half-open windows, reject overlapping identities, require cutoff at or after end, and reject inversions across complete periods independently of arrival order. This conservatively admits late historical delivery only when the source cutoff remains compatible with accepted windows. Isolate the policy in the synthetic validator and leave V1–V4 unchanged. A source report-generation timestamp is unknown. PatchIt and GaugeIt reporting owners still need to agree cutoff, backfill and replacement policies. See INT-010.

### DEC-2026-17 | 2026-11-22 | JR-077–JR-080 | Isolated synthetic import review

Choose an explicitly enabled test profile with a fixed server-configured tenant/alias and active CISO session, bounded application/json streaming and CSRF. A single typed result displays facts only for a newly persisted snapshot and explicit warnings for duplicate, conflict or invalid input. Neither a freshness threshold nor producer report time is approved. Production upload, distributed quotas and real identities remain unapproved. The profile is opt-in; rollback of the preview is disabling the profile and flag without altering immutable history. See INT-011.

### DEC-2026-18 | 2026-11-23 | Provisional versioned population semantics

Keep existing v0 net eligibility and document it separately from the gross synthetic fixture. This preserves historical percentages and makes a future producer-specific adapter replaceable. Treat unknown scope/revision and real source compatibility as unverified. PatchIt and GaugeIt reporting owners must approve any production revision and reconcile it against actual exports. See INT-012.

### DEC-2026-19 | 2026-11-23 | Explicit remediation method and separate ticket cohorts

Accept only named synthetic method revision evidence within one report fixture. Consume aggregate duration sum plus resolved count and breach count plus assessed count. The count-weighted input preserves exact evidence without importing raw tickets or substituting asset totals. Suppress unknown and mixed revisions. PatchIt and GaugeIt reporting owners must establish the actual clocks, calendar, SLA exceptions and sign the official fixture before use. See INT-013.

### DEC-2026-20 | 2026-11-23 | JR-092–JR-095 | Distinct ticket and finding cohorts

Use explicit synthetic ticket membership and separate CVSS-B finding counts. A grouped ticket handles multiple findings. Reject duplicate ticket and finding IDs and unknown severity labels. Expose excluded unscored items and accepted tickets without treating those as certified exclusions or business exposure. Keep the adapter offline, immutable and replaceable. See INT-014.

### DEC-2026-21 | 2026-11-23 | JR-097–JR-100 | Reason codes and suppression for quality

Use a trusted fixture review plan and explicit per-point caveats. Keep missing windows, coverage and counts distinct. Require compatible revisions before displaying metrics, and check latest freshness against the passed clock so historical observations remain useful. Avoid a weighted quality score or zero substitution. Production thresholds and partition evidence are unapproved. See INT-015.

### 2026-11-23T14:14:07Z | DEC-2026-20 and DEC-2026-21 | Keep the development export quarantined

PatchIt draft output uses a ticket-at-cutoff severity distribution including INFO and provides no coverage partition evidence. The chosen adapters remain versioned, offline and synthetic because a mapping would change the counting unit, cutoff and coverage assumptions. Both adapters rejected the generated producer draft with INVALID_FIELDS. Keep raw ticket/findings out of real exports and seek sign-off on explicit aggregate provenance and policy from both app owners. No change to release gates. See INT-014/015 and Session 10 readiness.

### DEC-2026-22 · 2026-11-24 · JR-102–JR-105 · UTC calendar buckets

Choose exact UTC source windows for monthly and quarterly review. Preserve the producer cutoff and original denominator. Combining component snapshots could count the same assets or tickets more than once, so missing calendars stay unavailable. The same one-tenant preview and provisional authorization apply. Producer sign-off, acceptance of calendar policy, and phase acceptance are open.

### DEC-2026-23 · 2026-11-24 · JR-107–JR-110 · Use a versioned aggregate extension

Keep the current aggregate asset source readable and extend only the explicitly synthetic version with five ticket counts. Persist those counts with the immutable snapshot so they retain the same tenant, period and source digest. Reuse the offline JSON import and current access controls without accepting unsupported PatchIt draft fields. Compute rates server-side and expose a gap for missing populations. Owner and producer approvals remain open.

### DEC-2026-24 · 2026-11-24 · JR-112–JR-115 · Compare exact aggregate ratios

Choose a V2 offline synthetic aggregate alongside V0/V1. Compute from signed-off-in-future duration sums and explicit denominators rather than trying to recover them from the PatchIt draft mean. Use the immediate calendar predecessor and require a matching method, cohort definition, and policy. Allow different sample counts within an identical cohort definition. Retain absolute change for a zero baseline and withhold percent. Compare original source windows only, with no annual rollover or missing-period bridge. Production definitions require owner approval.

### DEC-2026-25 · 2026-11-24 · JR-117–JR-120 · Measure source age independently from import time

Use one server UTC instant and the latest observed calendar bucket for the authorized trend selection. Label stale at 90 elapsed days as a fixed synthetic preview threshold. Display the cutoff and separate import time. Preserve historical observations and show an unavailable assessment for incomplete or logically reversed timing evidence. A policy tied to the approved source cadence and reporting purposes requires owner acceptance.

## DEC-2026-26 · Session 13 synthetic identity

Use one bounded offline JSON version with exact asset population and opaque, tenant-scoped synthetic keys. Bind each alias to the period that declared it and compare only stable keys. Avoid cross-period alias carry-forward, which could join unrelated assets when an alias is reused. Publish no identity data through HTTP or exports in this session. The real PatchIt namespace, authorized aliases and counting policy require producer and reporting/security/privacy approval. See INT-020.

## DEC-2026-27 · Session 13 group method

Use open critical ticket–asset assignments as the single rank input. Maintain separate partitions for severity, source business exposure and source criticality. Report optional dated EPSS with its coverage and no derived group probability. Weighted ranking would need approved coefficients and would mask missing evidence. Group methods, source categories, release privacy and any production EPSS use require owner and producer agreement. See INT-021.

## DEC-2026-28 · Session 14 synthetic heatmap disclosure

Use a separate default-disabled, CISO-only synthetic GET with a server-owned
allowlist. Withhold the entire period if any nonempty group has fewer than three
eligible assets. This avoids releasing a small group indirectly through the same
response. A ranked or filterable view would expose more information and would
need a reviewed disclosure policy. Keep asset and ticket drilldowns disabled.
The synthetic threshold and roles are preview choices. Production permission,
contributor thresholds, retention and repeat-query rules require approval.

## DEC-2026-29 · Session 15 reference catalog and mapping review

Pin the framework, edition and control tuple and retain its publisher pointer.
Keep the synthetic review behind two explicit gates on a separate table with
a foreign key to an immutable tenant snapshot. This prevents either a catalog
fallback or a legacy row from becoming preview evidence. Use active CISO
proposal, independent REVIEWER confirmation and a bounded rationale code. A
free-text note or automatic equivalence could introduce private data or overstate
the evidence. Direct control validation, retention, publisher rights, approved
roles and production scope are open decisions. See INT-023.

### 2026-11-26 | Routine engineering decision | JR-152–JR-160

Show only an explicit evidence gap and unavailable exception status for each
synthetic advisory record. Keep the current validation gate and persistence
model. A separate approval must define qualified control tests, exception
decisions, privacy and production authorization. PatchIt aggregate or
risk acceptance values do not populate either status. See the
[evidence contract](../compliance/EVIDENCE-SUFFICIENCY.md).

### 2026-11-26 | Routine engineering decision | JR-157–JR-160

Use the complete small synthetic catalog with explicit unmapped rows and
a fixed result limit. Reject filter parameters and overflow. The dashboard
route uses the existing CISO and REVIEWER read rule, while the backend
continues to verify live membership. Keep the board route and export
outside this preview. See [framework report](../compliance/FRAMEWORK-REPORT.md).

### 2026-11-27 | JR-162 | Executive dashboard source and ownership

Reuse authenticated snapshots, freshness and existing server-calculated metric
semantics. A separate severity/cohort population must stay out of the dashboard
until its source, window and population are compatible. The existing CISO
Asset risk view can still be reached through its guarded route. Keep the
dashboard synthetic and the reporting route subject to its existing gates.

### 2026-11-27 | JR-167 | Bounded quarterly dashboard filters

Use a single quarter as the response page and a closed metric allowlist.
Retain the existing bounded annual candidate query so a quarter cannot
hide an earlier cutoff regression. Derive selected values on the server
and echo the request identity. Drop superseded requests in the client.
Unbounded arbitrary ranges and source switching require an approved source
catalog and disclosure policy.

### 2026-11-27 | JR-172 | Specify accessible quarterly chart contract

Use native HTML for the one-quarter proportional mark and semantic value table. An additional visualization package would duplicate native behavior and introduce maintenance. Revisit for work requiring accessible multi-series interaction.

### 2026-11-27 | JR-177 | Specify distinct actionable evidence states

Distinguish missing evidence within the requested window from a measured zero. A rejected export stays an import event and does not supersede accepted historical data. Dashboard retry repeats the same read with the existing tenant and filters.

### 2026-11-28 | JR-182 | Executive draft ownership

Reuse the existing quarterly evidence query and active tenant guard for a default-off, CISO/reviewer-only read. Keep report approval and distribution outside the preview. A versioned in-memory template avoids a premature retention model. Owner approval remains open for the reporting population, scope and disclosure rules.

### 2026-11-28 | JR-187 | Evidence-backed narrative

Generate deterministic count statements and reuse the existing MTTR comparison. A bounded historical statement can be reviewed against the matching snapshot digest and source cutoff. Free-form report claims and a broader posture judgment lack the evidence the owner must approve.

### 2026-11-28 | JR-192 | Print-safe report artifact

Use an offline, semantic HTML attachment with a fixed filename and a closed resource policy. Reuse the quarterly projection and preserve its scope, counts and source cutoffs. Preserve the exact bytes so review and download can be compared by SHA-256. PDF would add a renderer and separate accessibility acceptance. Production disclosure and human business-context review remain open.

### 2026-11-28 | JR-197 | Independent review and archive retention

Use an immutable revision plus a separate append-only review bound to the exact digest and staging actor. Keep roles server-verified. A review records attribution inside GaugeIt and exposes only review time to the board. Limit synthetic storage to 100 revisions per tenant. Keep all archive activity default-off until isolated verification. Production identity retention, expiration and deletion require owner and security decisions.

### 2026-11-29 | JR-202 | Scope the JSON depth limit to the synthetic import adapter

Set the parser ceiling to four JSON containers because the deepest existing v2 shape uses three. Preserve the existing byte limits and HTTP error contract. A global mapper setting would also affect unrelated APIs. The signed producer contract and production gateway budget need independent approval.

### 2026-11-29 | JR-207 | Isolate recovery and compare evidence before approval

Use PostgreSQL 16 custom archives and transactional restores into fresh disposable databases. Verify Flyway version/checksum history, source and artifact hashes, counts, cutoffs and review attribution with a read-only gate. This exercises the database and ownership boundary with fewer moving parts than a hosted restore. Separate owner and security approval remains necessary for production RPO/RTO, protected archive custody, grants and promotion.

### 2026-11-29 | JR-212 | Require reproducible provisional CI

Keep the existing backend, frontend and reference checks and add a separate
blocking supply-chain workflow. Use publisher Action commit SHAs, Docker
manifest digests and npm ci. Use the Semgrep and Trivy CLIs in read-only CI
without a scanner service credential. Track Semgrep rules in the repository.
Keep Trivy's vulnerability database current and treat findings and infrastructure
errors as failed checks. Exact-source comparisons and a disposable Compose
credential refusal provide evidence for the gate. The repository owner still
controls branch rules and required check selection. See the
[CI gate specification](../operations/CI-SUPPLY-CHAIN.md).

### 2026-11-29 | JR-217 | Bound one synthetic historical read

Apply a two-second limit to the existing tenant-scoped trend statement and
retain the 100-row guard and existing window ordering. This keeps the
budget local and avoids changing report and import queries. Record only
fixed outcome and elapsed time, with a fixed availability error on DB
failure. A wider application timeout or production collector would need
a separate latency, privacy and operational policy. See
[the trend performance specification](../operations/TREND-PERFORMANCE.md).

### 2026-11-30 | JR-222 | Keep the producer preview outside trusted reporting

Use the existing versioned offline synthetic adapter to exercise import and report behavior. Keep the upstream unsigned preview as a byte-exact refusal fixture. Accepting its asset or eligible-ticket values into the existing series would imply unapproved population and cohort equivalence. Both app owners must agree to the signed schema, tenant binding, identity and metric semantics before a durable adapter is approved.

### 2026-11-30 | JR-227 | Reconcile the same source through approved report bytes

Use the existing trusted synthetic import and report routes for a two-quarter verification. Compare count and duration semantics at the trend and executive endpoints and inspect the exact reviewed HTML in Chromium print output. This keeps file custody and disclosure tied to the existing archive review path. No new export format or attestation policy is introduced.

### 2026-12-01 | JR-232 | Keep candidate evidence local and revision-bound

Use a read-only offline metadata checklist. Reuse the existing Maven, frontend, HTTP, scan and restore commands as sources of evidence. Running a deployment workflow would require reviewed private infrastructure and change authority. Hold candidate evidence for independent review even when every record is populated. Release and signed producer decisions remain with their owners.
