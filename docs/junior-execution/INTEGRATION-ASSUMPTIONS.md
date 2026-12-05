# GaugeIt: provisional cross-application integration ledger

This is the persistent reconciliation backlog for **PatchIt posture-metrics import**. The owner authorizes implementation using reasoned provisional assumptions while other apps are unfinished. **No entries are confirmed until the real producer and consumer are tested together.** Provisional contracts are not approval to rewrite producer-owned semantics or break deployed behavior.

After every JR involving another app, append/update the relevant entry and reference its ID from `STEP-LOG.md` and `SESSION-HANDOFF.md`. Carry the unverified integration obligation into the final session readiness verdict. A synthetic passing fixture is real evidence for *local fixture behavior only*, never for external interoperability.

## Entry template

### INT-001 | PROVISIONAL | JR-XXX | Interface or behavior

- **Scope:** PatchIt posture-metrics import
- **Producer / consumer:** PatchIt → GaugeIt
- **Current ground truth:** Repo, file paths, commit SHAs and JSON examples actually inspected; state what is verified and what is inferred
- **Recommended assumption chosen:** Explain the interim behavior and why it is reasonable
- **Assumed contract:** Version, schema path, fields, identifiers, units, null/error behavior, UTC rules and ownership
- **Replaceable integration boundary:** Adapter/validator module and tests; never direct shared database writes
- **Fixture paths:** Synthetic producer/consumer input and expected output with reproducible commands
- **Actual local test outcome:** Command, environment, exit code, expected versus observed
- **Real producer/consumer verification:** PENDING until tested with real output; link evidence when eventually confirmed
- **Reconciliation task:** Specific future adaptation and owners, applicable JR IDs or GitHub issue
- **Status:** PROVISIONAL / CONFIRMED / SUPERSEDED, never implicitly upgraded
- **References:** STEP-LOG JR, decision ID, commit SHA and PR

## Existing provisional entries

### INT-001 | PROVISIONAL | JR-007–JR-015 | PatchIt synthetic snapshot and privacy preview
- **Scope:** PatchIt offline posture-metrics JSON → GaugeIt, one-way only.
- **Ground truth:** Phase branch session-01-reference/provisional.schema.json and valid/zero.synthetic.json, consumer.mjs; actual PatchIt export and signed schema absent. Earlier PatchIt main inventory at `7720806e3384574f07ae3713f75220aa4183b90e` found no producer; not retested here.
- **Assumed version and fields:** `gaugeit.patchit.provisional.0`; `sourceApp=PatchIt-mock`, `synthetic=true`, `snapshotId`, `tenantId` (local mock IDs), `periodStartUtc` inclusive, `periodEndUtc` exclusive, `sourceCutoffUtc`, `population.methodId=distinct-eligible-assets-v0`, `eligibleAssets`, `affectedAssets`, `excludedAssets`, `provenance.producerRevision`. UTC second-precision Z. Unit: distinct assets for counts and unrounded percent = 100 * affected / eligible. 0 denominator ⇒ null/N/A, not zero. No production real method approval.
- **Fixture and periods:** `session-01-reference/fixtures/valid.synthetic.json` Q1 window 2026-01-01T00:00:00Z to 2026-04-01T00:00:00Z, cutoff 2026-04-02T00:00:00Z, 3 affected of 10 eligible, 2 excluded (outside denominator); `zero.synthetic.json` zero denominator. Cutoff, not import time, determines freshness; 172800s threshold **demo assumption only**, not release policy. Same-ID repeat is idempotent, changed ID content conflicts, same-tenant overlapping windows reject.
- **Replaceable adapter:** `session-01-reference/consumer.mjs` + `session-02-reference/governance.mjs` (when added); never direct DB/API call to PatchIt. Schema validation structurally via Draft2020-12 and semantic UTC checks in code. Unknown version/method/fields fail closed.
- **Privacy:** Test-only minimum group 5 for eligible, affected and unaffected complement, illustration not approved client release rule; small cells and stale/future/unclassified aggregate withheld; no asset identifiers or detailed export, no retention configured.
- **Local evidence:** Session 01 Node 20/20 PASS and Python jsonschema fixture 5/5 PASS recorded in STEP-LOG; Session 02 adds separate checks. Real external compatibility **PENDING**.
- **Reconciliation:** PatchIt producer schema and samples, source cutoff periods, population/units/exclusions/methods, authentic tenant/auth policy, privacy thresholds and retention plus consumer adapter replacement and tests, later import/metrics/auth phases JR-041+, JR-061+, JR-081+.
- **References:** DEC-2026-03, STEP-LOG JR-007–JR-015, Phase 01 branch. Status PROVISIONAL.

### INT-002 | PROVISIONAL | JR-016–JR-020 | Compliance mapping evidence boundary
- **Assumption:** Mock `candidate` and `reviewed` mapping states with synthetic framework version and references, no real control test; `validated` must fail closed until authorized reviewer and actual test evidence are checked. Review is not certification.
- **Fields:** tenant namespace, snapshotId, framework ID/version, control ID, evidence refs, review actor/date and limitations, all in test-only reference. No real framework implementation or control mapping claimed.
- **Reconciliation:** Map real control catalog/version and approved evidence references, authenticate reviewers, verify actual control tests and admissible claims, later compliance phase JR-141–JR-160. Status PROVISIONAL; real compliance audit **PENDING**.


### Session 02 compliance survey supplement, 2026-11-06
INT-002 remains PROVISIONAL. Source: `GaugeIt - Product Spec.md`, original JR-016–020; no actual validated mappings, framework edition or control test evidence in app tree. `SYN-*` is an illustration-only evidence reference format, not a real proof/URI, and null certification cannot be interpreted as pass. Future replacement must authenticate reviewer, verify source evidence and tested control period, record applicable framework edition, track revocation and independent audit approval. Actual control tests/certification **PENDING**.

### Session 02 local verification and pending producer reconciliation, 2026-11-06
- INT-001 remains PROVISIONAL despite actual Node 24 synthetic CI 42/42 PASS (run 42227990047, job 127926276983). Fixture is `PatchIt-mock` not exported by PatchIt; Q1 source period start inclusive 2026-01-01T00:00:00Z, end exclusive 2026-04-01T00:00:00Z, cutoff 2026-04-02T00:00:00Z, 3/10=30% original but suppressed in privacy preview, 6/12=50% edited local known case. Counts are **distinct assets**, affected≤eligible, excluded outside denominator; percent unrounded. Source age at 2026-04-03 is 86400s and 172800s freshness threshold is **demo-only**, not approved policy. Synthetic preview policy `preview-privacy-v0` requires at least five total, affected and unaffected complement, not approved client anonymity. Zero denominator and stale/future cutoffs are withheld. No real assets, period/denominator population signoff, consumer compatibility or threshold approval.
- INT-002 remains PROVISIONAL despite synthetic compliance candidate/mock-reviewed Node tests PASS. `Example-Framework/draft-v0/EX-1`, `SYN-ref1` are inventions for test-only; no accepted real framework version, control catalogue, control testing period, evidence integrity, verified reviewer or certification. No validated control claim can be produced in the adapter.
- **Replaceable boundaries:** `session-01-reference/consumer.mjs`, `session-02-reference/governance.mjs`, `session-02-reference/compliance.mjs` and `test.mjs`; rebuild adapters using PatchIt producer-owned schema and real authenticated tenant authorization, independent control test evidence and audit trail in later Phases 02–04/08/12. Revalidate duplicates, overlap, source age, sparse cohorts, lossless provenance, and all negative fixture cases. No production deployment or cross-app source change was performed.

### INT-001/INT-002 latest verified local synthetic evidence, 2026-11-06T13:50:56.814Z
- JR-020 commit `48addeced4069c494862bf5e808c5181dee989f1` and CI run https://github.com/Edison3060/GaugeIt/actions/runs/42228640514, job 127928500868, Node 24 **42/42 PASS** with numerical 6/12=50% and compliance candidate/reviewed NOT_ASSESSED; does NOT upgrade either entry to CONFIRMED. Must replace with genuine PatchIt and real control reviewer verified evidence before release.

### INT-003 | PROVISIONAL | JR-027–030 | Isolated PostgreSQL schema for synthetic PatchIt aggregates
- **Ground truth:** GaugeIt phase-02 backend and Flyway plan; genuine PatchIt producer schema/export still absent. Earlier INT-001 `gaugeit.patchit.provisional.0` mock 3/10 valid fixture, 2026-01-01..2026-04-01 period, cutoff 2026-04-02, 2 excluded. No producer source accepted.
- **Assumed contract:** non-null UUID tenant, snapshotId per-tenant, source namespace/version/revision, 64-hex SHA256, UTC instants start inclusive/end exclusive/cutoff and received time, methodId distinct-assets-v0, eligible/affected/excluded BIGINT; synthetic-only v0 allowed. No direct network/shared DB or sensitive raw JSON. Mapping candidate/reviewed and fictional evidence refs, no validation/certification.
- **Boundary:** PostgreSQL V1 + future importer adapter (Phase 04); no cross-app calls, independent DB; app authentication Phase 03.
- **Fixtures/tests:** docs/backend/SNAPSHOT-DB-CONTRACT.md synthetic-q1; real Postgres16 CI migration tests will run JR-028–030, results tracked in step log. Actual PatchIt interoperability: **PENDING**, local test never confirms real producer.
- **Reconcile:** PatchIt producer field ownership, evidence byte hashes, source cutoff, population/method and tenant contract; swap version checks via new migration; approved privacy, authorization, control evidence and retention. Owners PatchIt producer / GaugeIt consumer and compliance reviewers. Status PROVISIONAL.

### 2026-11-07T04:39:17.237Z | INT-003 actual PostgreSQL CI reconciliation (still PROVISIONAL)
- `gaugeit.patchit.provisional.0` remains synthetic-only and SQL-enforced; V1 offline import storage has no real PatchIt input/authorized import endpoint. Fake payload SHA 'a'*64 is synthetic not source integrity validation.
- Real ephemeral PostgreSQL16 backend run 42339224150 (source 1e97fc27) Maven 14/14 PASS including exact UTC Q1, cutoff, 3/10=30%, 2 excluded, Flyway replay no-op, unknown V999 reject with strict validation, duplicate tenant+snapshot denial, immutable row and cross-tenant FK. Node24 run 42339224260 42/42 synthetic success. Initial failed run 42339075369 13/14 default future-ignore retained in STEP-LOG.
- **Required real interoperability: PENDING** upstream producer-owned signed schema, authentic JSON and method/tenant/population fields; final auth/privacy/control review and reconciliation migration in Phase03/04/08/12. No certification, not confirmed. No sibling repository edits.


### INT-004 | PROVISIONAL | 2026-11-08T09:55:17.617Z | JR-032–035 | Typed synthetic persistence projection
- **Ground truth:** GaugeIt `work/gaugeit-phase-02` Flyway V1, no authentic PatchIt JSON; reference `session-01-reference/fixtures/valid.synthetic.json`, 3/10=30%, excluded 2, UTC Q1 source cutoff 2026-04-02; INT-001/003 provisional. No sibling edits.
- **Assumption/version:** `gaugeit.patchit.provisional.0`, UTC-only timezone stored by V2, `distinct-eligible-assets-v0` counts and method, synthetic provenance SHA256 lower-hex provided by caller but not independently verified against source bytes yet. No percentage, privacy policy, or certification. Tenant UUID is local only.
- **Replaceable boundary:** `domain/PostureSnapshot.java`, `MetricValue.java`, `repository/SnapshotRepository.java`, V2 Flyway. No network/shared DB. Tests planned `mvn -B -f backend/pom.xml verify` with Postgres16; actual results to append after CI. Invalid counts/period/version/timezone and cross-tenant ID must deny without mutation.
- **Reconciliation:** PatchIt producer/consumer sign version/fields, timezone/offset semantics, digest verification and method/population, approved tenant auth/privacy/retention and new migration/adapter; responsible PatchIt/GaugeIt owners in Phases 03/04/08/12. **PROVISIONAL, interoperability PENDING**.


### 2026-11-08T09:56:56.016Z | INT-004 implementation checkpoint JR-033 (PROVISIONAL)
- Added Java immutable records, typed JDBC repository and additive Flyway V2 `reporting_timezone='UTC'`; no real producer adapter/import HTTP or digest byte verification. New DomainValueTest and CI Maven/Postgres pending at push. No external interoperability claimed. All policies and upstream contract remain PENDING.


### 2026-11-08T09:58:29.999Z | INT-004 JR-034 test fixture evidence status
- Three newly committed Postgres JDBC integration tests use synthetic IDs, method/version and UTC intervals only; expected 3/10=30%, 2 excluded, empty rate when eligible=0 and tenant-scoped reads. GitHub Actions execution PENDING at checkpoint; no real PatchIt exports or approved privacy threshold. Contract remains PROVISIONAL.


### 2026-11-08T09:59:59.531Z | INT-004 JR-035 validation and regression evidence
- Real JR-033 CI run 42469326208 FAIL 15/16: fixed-rank Flyway negative test collided after additive V2; correction uses dynamic history rank in isolated throwaway schema. Added 5 JUnit negative cases for source fields/period, nonfinite decimal not representable, page bounds; CI rerun PENDING. Real producer schema/auth/privacy still PENDING, no external confirmation.


### 2026-11-08T10:03:23.666Z | INT-004 JR-033–035 real local test reconciliation, STILL PROVISIONAL
- Java21/Postgres16 Actions run 42469525492 job128696820029 `mvn -B -f backend/pom.xml verify` 24/24 PASS, synthetic 3/10, 2 excluded, UTC cutoff, zero N/A, tenant read scoping and invalid cases. Repaired V2 Flyway test; previous failures 42469326208 and 42469424258 retained. No authentic PatchIt bytes/source/hash match or real authorization/privacy approval. Future reconciliation unchanged.


### 2026-11-08T10:05:23.798Z | INT-004/JR-038 security boundary checkpoint
- Local-only static HTTP contract exposes no real/synthetic metrics, denies snapshots (403). No PatchIt network call or source payload; only internal tenant-scoped JDBC repository persists synthetic test fixtures. Dockerfiles/Compose are provisional development, not producer interoperability or deployment acceptance. Test execution pending at push.


### 2026-11-08T10:07:46.133Z | INT-004/JR-039 local Compose test scope
- Added isolated ephemeral CI Docker Compose proof for static v0 contract and DB readiness, not a real PatchIt adapter. The snapshots HTTP endpoint remains forbidden. CI results pending; no signed producer schema, digest byte verification, owner privacy acceptance or actual customer database.


### 2026-11-08T10:09:36.986Z | INT-004 JR-040 fail-closed Compose security assertions (execution pending)
- CI-only missing secrets and port-conflict test plus oversized query envelopes and source-row count=0 added; no data import method enabled. On real source signatures and owner auth/privacy approval still PENDING, local CI will not upgrade interoperability from PROVISIONAL.

### 2026-11-08T10:14:57.918Z | INT-004 final Session04 reconciliation, synthetic-only confirmed locally, interoperability PENDING
- Actual GitHub Java21+PostgreSQL16 **27/27 PASS** and Docker Compose real stack/negative HTTP run **42470235415**, jobs 128699060753/128699060896, source SHA 6b082c1181f590ce149622abf758a9866bc78c43. Node24 synthetic reference run **42470235343 42/42 PASS**. Expected 3/10=30%, 2 excluded, UTC Q1/cutoff and 0-denominator N/A read back by repository. No real producer JSON, signature, source-byte digest comparison or authenticated tenant import.
- CI evidence covers isolated local fixture persistence, loopback Compose and static metadata-only HTTP, denies snapshot endpoint 403, 7 invalid-page cases 400, missing secrets and occupied host port rejected, source table unchanged. **INT-001/003/004 remain PROVISIONAL**; cannot promote to producer/consumer CONFIRMED, approved privacy/reporting or compliance status.
- Future required reconciliation owner tasks: signed PatchIt schema and real export sample; producer cutoff, timezone/method population and digest bytes; authenticated tenant roles, row scoping, CSRF, privacy/retention and minimum cohort; framework evidence/review authority and migration approval; true interop tests in later Phases03/04/08/12. This phase's PR #1 is DRAFT/unmerged, no deployment.

### INT-005 | PROVISIONAL | 2026-11-09T18:36:58.017Z | JR-047–050 | Local tenant identity vs unknown PatchIt tenant namespace
- **Producer/consumer:** PatchIt → GaugeIt; actual producer-owned tenant/source JSON sample **ABSENT**. Verified GaugeIt V1/V2 synthetic `gaugeit.patchit.provisional.0` and V3 local offline `app_users/tenant_memberships`, SnapshotRepository tenant SQL. No sibling repo edit, no direct DB/network integration.
- **Assumption/version:** Server session holds one GaugeIt-local UUID, not a producer-supplied tenant claim. Roles CISO/REVIEWER/BOARD_VIEWER v0 test-only; PatchIt source snapshot Q1 3/10 (distinct assets), 2 excluded and UTC cutoff synthetic with explicit provisional namespace, zero=N/A. Tenant mapping from real PatchIt must be approved before importer or preview goes live.
- **Replaceable boundary/fixtures:** `security/TenantGuard.java`, `web/TenantPreviewController.java`, V3 migration, future test-owned PostgreSQL A/B fixtures. No actual customer data/certification. Preview disabled by default. Mapping state REVIEWED remains NOT_CERTIFIED.
- **Tests:** CI previous auth 29+ tests green; new guard tests JR-049/050 PENDING. Genuine producer/consumer integration PENDING regardless of synthetic test outcome.
- **Reconciliation:** PatchIt producer tenant identifiers and source schema/claims, authenticated tenant provisioning & revocation, review role and privacy cohort/retention, independent compliance evidence. GaugeIt and PatchIt owners JR-061+, JR-141+, JR-221+. DEC-2026-10/11 and STEP-LOG JR-047/048; status PROVISIONAL.

### 2026-11-09T18:43:57.151Z | INT-005 final Session05 local synthetic reconciliation (STILL PROVISIONAL)
- Real GaugeIt Java21/Postgres16 Actions 42675906597 at JR-050 SHA `04e416f5dca65d0fcffd71c0ed9647277e58982d` 36/36 PASS; A/B tenant same `snapshotId` and mapping-ID tests, cross-tenant path/header/report and membership revocation denial, zero=N/A and Q1 UTC cutoff. Compose job SUCCESS with loopback/default block, no data mutations. Node24 42676011104 42/42 PASS synthetic, explicit non-certifying mapping. No authentic PatchIt export and no actual end-to-end producer identity or tenant contract, despite local passed assertions.
- Source contract remains `gaugeit.patchit.provisional.0`; all fixtures synthetic (PatchIt-mock), one local tenant UUID per server-loaded test account. Production cohort privacy, reviewer roles, retention, tenant origin and real source schema/version/digest/cutoff/denominator still unapproved. No direct PatchIt API/database access and no producer change; preview OFF by default.
- Status INT-001/003/004/005 = PROVISIONAL; reconciliation stays with PatchIt producer, GaugeIt consumer, policy/security owners later JR-061+, JR-141+, JR-221+. PR #2 DRAFT, no production use.

### INT-006 | 2026-11-11T12:41:53.160Z | PROVISIONAL | JR-052–055 | HTTP import/export cannot validate real PatchIt handoff
- **Producer/consumer:** PatchIt posture-metrics offline JSON → independent GaugeIt DB; actual producer bytes/schema/namespace and signed report/privacy/tenant contract ABSENT. GaugeIt's `gaugeit.patchit.provisional.0` synthetic 3/10 distinct assets, 2 excluded, UTC period and cutoff is not producer output.
- **Assumption:** NO real upload/mapping-review mutation/report export until authenticated roles, schema digest, minimum cohort, privacy/retention and report wording approved. CSRF token/bootstrap and dev-only per-user rate 60/min, 1MiB inbound and 64KiB output limits are replaceable implementation controls, not producer schema or customer authorization.
- **Tests/reconciliation:** Java/PG16 and HTTP MockMvc/synthetic suite planned JR-053–055; genuine producer contract test pending JR-061+, JR-221+. Verify PatchIt export byte/hash/version/tenant, auth policy, distributed limits, privacy/export approval; maintain one-way file and isolated DB. PENDING owner/security, no cross-app edit.

### INT-007 | 2026-11-11T12:52:57.573Z | PROVISIONAL | JR-057–060 | React UX does not establish real PatchIt interoperability
- **Ground truth:** GaugeIt Spring session/CSRF and disabled synthetic preview exist; PatchIt genuine producer JSON, tenant namespace/hash/source cutoff and owner-approved privacy/roles absent.
- **Assumption:** Versioned UI consumes only GaugeIt-owned session JSON (username,tenantId,role,source), same-origin, no PatchIt calls, no production data; localhost test-only shell. Future one-way approved JSON is a distinct producer adapter. Real reports unavailable and reviewed control mappings are not certifications.
- **Evidence/reconciliation:** Java21/PG16 synthetic security and Node24 React DOM/type/build tests, no genuine exporter or browser/mobile/HTTPS. Later JR-061+/JR-221+, owner security/privacy and accessibility reviewers must confirm real signed producer semantics before release. Status PROVISIONAL.

### 2026-11-11T13:03:31.692Z | Session06 verified INT-006/INT-007 reconciliation, STILL PROVISIONAL
- Real Java21/PG16 Actions 43025051621 41/41 PASS and Compose actual local security/negative cases, Node24 frontend Actions 43025051512 8/8 jsdom/typecheck/bundle PASS, synthetic reference 43025060792 42/42 PASS. This verifies GaugeIt-owned CSRF/preview/type-safe UI using synthetic fixtures, **NOT real PatchIt producer/consumer interoperability**, privacy permission, genuine HTTPS/mobile use or report/export authority. INT-001/003/004/005/006/007 remain PROVISIONAL, owner and security approvals still absent. Correction of failed frontend TypeScript/Vite CI at 300e729c and a917c344 was needed before final green.

### INT-008 | 2026-11-11T19:30:00.519Z | PROVISIONAL | JR-061–JR-065 | Private synthetic PatchIt parser
- **Actual source:** GaugeIt Phase03 Java `PostureSnapshot`, `MetricValue`, V1/V2/V3 and `session-01-reference/provisional.schema.json`, `fixtures/valid.synthetic.json`. No authentic PatchIt export or signed JSON schema inspected. PatchIt-mock fixture Q1 3/10 distinct assets, 2 excluded, UTC cutoff 2026-04-02.
- **Assumed contract:** `gaugeit.patchit.provisional.0`; strictly synthetic JSON with exact keys/version, original bytes SHA256, caller-trusted GaugeIt UUID separately mapped to opaque `tenant-a` source alias, method `distinct-eligible-assets-v0`, counts as safe integers, zero => N/A, UTC second-precision inclusive/exclusive range. 8KiB cap; no live connectors.
- **Replaceable boundary:** `backend/.../ingest/PatchItMetricsParser.java`, synthetic fixture and planned JUnit tests. No PatchIt edits, shared DB, HTTP import or reports.
- **Local test:** At spec commit, parser CI pending; evidence in JR-063–065 and subsequent Actions logs. Synthetic test cannot confirm interoperability.
- **Reconciliation:** PatchIt/GaugeIt sign producer-owned Schema2020-12, authentic bytes/hash/namespace/method/tenant/cutoff/exclusion rules, verify actual output and security/privacy before importer release (JR-221+). Status PROVISIONAL not CONFIRMED. DEC-2026-14.

### INT-009 | 2026-11-11T19:34:28.561Z | PROVISIONAL | JR-066–JR-070 | Snapshot import attempt audit and dedup
- **Ground truth:** GaugeIt existing `SnapshotRepository`, Flyway V1 immutable `(tenant_id,snapshot_id)` PK, V2 UTC, V3 local tenant accounts, JR063 synthetic-only parser. Real PatchIt producer schema/export/tenant namespace not present or verified; expected dataset 3/10=30%, Q1 cutoff 2026-04-02, excluded2.
- **Provisional assumption:** One source `PatchIt-mock`, `gaugeit.patchit.provisional.0` only. Source+tenant+ID compared with exact original-byte SHA256; trusted local UUID not obtained from source. First import=IMPORTED, replay=DUPLICATE audit, changed content=CONFLICT audit without overwrite; malformed inputs never persist. Attempts retain only hash, outcome, original source namespace/ID, timestamp; no raw JSON or client data. No approved retention policy.
- **Replaceable boundary:** V4 additive SQL `snapshot_import_attempts`, `repository/ImportJournalRepository.java`, `service/SnapshotImportService.java`, Java PG16 tests; no public endpoint or cross-app network/shared DB. No multi-source since V1 PK narrower; must reconcile contract before accepting real source namespace.
- **Actual tests:** At spec step tests pending (see JR-068–070). Local-only test success never confirms authentic producer compatibility. Future PatchIt+GaugeIt owners sign identity/bytes/namespace/tenant and window/dedup/retention policy; JR-071–075 overlap, JR-221+ authentic integration. DEC-2026-15. Status PROVISIONAL.

### 2026-11-11T19:50:24.191Z | Session07 INT-008/INT-009 actual read/test reconciliation: STILL PROVISIONAL
- Rechecked **actual PatchIt main** read-only Git tree `9b492fb2783cdfd3ee37968b3c7a585e2b6c5624` (59 tracked tree entries) and producer Phase10 planning blob `ab67b6c95401da89abac17487fbbf470f7b3bbac`: proposed export and schema/denominator/window/cutoff only, no genuine producer exporter or real posture-metrics.schema.json/sample/source. This updates prior 2026-11-06 source survey. No sibling repository writes.
- GaugeIt final source ee702111: original-byte strict parser, tenant alias separately provisioned; V4 immutable audit and per-tenant transactional dedup plus deny-overlap. Real GitHub Java21/PG16 final push 43089820148 **59/59 PASS + isolated Compose SUCCESS**, PR 43090037830 **59/59 + Compose**, Node24 React PR 43090037749 **8/8 + type/build**, synthetic reference PR 43090037941 **42/42**. Synthetic Q1 3/10=30%, 2 excluded and 2026-04-02 cutoff; same bytes import once and duplicate journal, changed source bytes conflict with no rewrite; no authentic producer file or signoff.
- Earlier CI failed Jackson3 fieldNames compilation 43088051637/43088072190, and one positive test fixture replacement failed at 43089054757; corrected da7a42d/dc38722a, retained in STEP-LOG. Genuine signed PatchIt producer Schema2020-12, source/version/tenant/cutoff/method, privacy/retention and approved auth, multi-source identity and overlap policy unresolved; INT-008/009 and all legacy entries remain PROVISIONAL. Reconciliation PatchIt exporter owner, GaugeIt importer owner and security/tenant/privacy approvers in JR071+, JR221+. No production use.

### INT-010 | 2026-11-22 | PROVISIONAL | JR-072–JR-075 | Reporting periods and cutoff

PatchIt planning at tree `9b492fb2` and the GaugeIt mock fixture ground the one-way offline design only. The assumed v0 scope is UTC whole-second [start, end), nondecreasing source cutoff at or after end, one preassigned source alias per tenant, integer eligible/affected/excluded asset counts, and unknown producer report time. The replaceable Java validator checks these assumptions and PostgreSQL tests use synthetic Q1/Q2. Authentic counterpart evidence is pending from the PatchIt exporter owner, with GaugeIt reporting owner review of revision, backfill, cutoff and denominator semantics before producer enablement (JR-221+).

### INT-011 | 2026-11-22 | PROVISIONAL | JR-077–JR-080 | Test-only import review

The app-owned response contract derives one-file counts and source facts from the mock v0 adapter and accepted persisted row. No report time or approved freshness policy exists. Tenant alias/server UUID mapping is environment-configured for one isolated fixture tenant; neither constitutes a producer crosswalk. MockMvc/PostgreSQL and React DOM regressions validate the consumer locally with synthetic data. PatchIt exporter and GaugeIt security/reporting owners still need to reconcile real bytes/schema/hash, cutoff/exclusions, final upload roles/CSRF/proxy quotas, privacy, retention and real browser evidence at integration/release review. No producer or sibling data access is added.

### INT-012 | 2026-11-23 | PROVISIONAL | JR-082–JR-085 | Asset denominator metadata

PatchIt main at tree `9b492fb2` supplies planning only. GaugeIt retains `distinct-eligible-assets-v0` as net eligibility. The offline `fixture-covered-assets-v1` adds a named synthetic scope and gross eligibility minus exclusions with zero/missing unavailable. Neither source scope identity nor counts are guessed on historical rows. Use existing one-way offline boundaries and isolated storage. PatchIt exporter and GaugeIt reporting/privacy owners must reconcile the real denominator, ticket populations, scope, cutoff and disclosure before any activation. See `docs/metrics/POPULATION-CONTRACT.md`.

### INT-013 | 2026-11-23 | PROVISIONAL | JR-087–JR-090 | Remediation methodology

PatchIt main tree `9b492fb2` has no executable clock or export. The replacement boundary is the bounded offline `gaugeit.remediation.fixture.1` adapter and `fixture-remediation-v1` calculation. It assumes UTC wall-clock seconds from ticket open through final verification, a separately assessed SLA cohort, locally bound synthetic tenant and complete reporting cutoff. Genuine exporter bytes, operations/policy agreement on clock, reopen, thresholds/risk acceptance, tenant/privacy and comparison rules are pending from PatchIt and GaugeIt owners. No HTTP, shared DB or customer records enter this boundary. See `docs/metrics/REMEDIATION-CONTRACT.md`.

### 2026-11-23T02:14:14Z | INT-012 and INT-013 | Session 09 verification

Java 21/PostgreSQL 16.16 `mvn -B -f backend/pom.xml verify` 76/76, including four denominator cases and five remediation cases. The same run passed isolated Compose and the HTTP/DB checks. Node 24 frontend typecheck, build and DOM 16/16, and Node 24 reference 42/42. [backend and Compose](https://github.com/Edison3060/GaugeIt/actions/runs/45098809432), [frontend](https://github.com/Edison3060/GaugeIt/actions/runs/45098809403), [reference](https://github.com/Edison3060/GaugeIt/actions/runs/45098809396). The synthetic scope/revision, offline JSON, local tenant binding and rule outcomes were verified locally and in GaugeIt CI. Production population/cutoff, signed real producer bytes and policy approvals remain open. Both assumptions stay PROVISIONAL.

### INT-014 | 2026-11-23 | PROVISIONAL | JR-092–JR-095 | Ticket and finding cohorts

PatchIt main at `9b492fb2` has no producer export. The synthetic file uses locally bound tenant, UTC period/cutoff, unique ticket and finding IDs, state at cutoff, explicit overlapping cohort flags, CVSS:4.0/CVSS-B and nullable severity. PatchIt and GaugeIt reporting owners must approve actual identities/cardinalities, event/window semantics, risk acceptance, scoring nomenclature, schema and signed bytes. Security/privacy owners must approve cohort disclosure. See `docs/metrics/RISK-CONTRACT.md`.

### INT-015 | 2026-11-23 | PROVISIONAL | JR-097–JR-100 | Coverage and comparability semantics

Synthetic adapter `gaugeit.quality.fixture.1` accepts optional observations for exact local-plan windows. It assumes an authoritative fixed source, partition set, population/method revisions and explicit review clock. Missing coverage, unknown or insufficient denominator, future cutoff, incompatible methodology and stale current cutoff suppress affected counts. PatchIt and reporting owners must align official coverage and time rules and verify genuine signed bytes. Privacy/security owners must approve any public presentation. See `docs/metrics/QUALITY-CONTRACT.md`.

### 2026-11-23T14:14:07Z | INT-014 and INT-015 | PatchIt development draft reconciliation

PatchIt development branch `work/patchit-phase-05` at `459ddb5a3ac1d7563e7c7c3106fb8160a4a1c08a` contains a provisional `patchit-posture/0` exporter and schema. OpenJDK 21.0.13 compiler module `-source 21 -target 21` built the exact `PostureMetricsAdapter.java`, `SlaVerificationPolicy.java` and `Session02ContractTest.java`. Running `java -ea -cp <classes> io.muzoo.ssc.patchit.domain.Session02ContractTest <generated.json>` passed 55 assertions. The first compiler invocation with `--release 21` exited 123 because the local Java runtime lacks the release image. Python Draft 2020-12 schema validation passed and parsed generated output matched the tracked `valid-posture.json` fixture. Generated bytes SHA-256 `48b99c7b6b56127b2111a11f955489279474b24856732cdca6f2a40445df75f0`. Two separate GaugeIt adapter probes returned `INVALID_FIELDS` with those bytes and matching tenant, as expected.

The producer output has 2 tickets, 1 open, 1 verified resolution in the window, 1 breached SLA, 1 active acceptance, and 1 critical open ticket in a severity distribution that includes `INFO`. Its cutoff is November 4 within an interval ending November 11 UTC. It lacks a reopened count, distinct-finding distribution, CVSS nomenclature, completeness attestations and coverage partitions. `PROVISIONAL_UNVERIFIED` stays unavailable as coverage evidence. Record the draft output as separate evidence and preserve reject-by-default. The owners must reconcile in-period cutoff, resolution/reopen populations, open-ticket severity versus distinct finding CVSS, `INFO`, coverage, denominator, provenance and signing before accepting a production handoff.

### INT-016 · 2026-11-24 · JR-102–JR-105 · Calendar observations

GaugeIt assumes UTC exact-alignment for synthetic monthly and quarterly periods. Use the immutable Phase 05 V0 asset fixture and its original cutoff, producer revision and payload hash. Weekly, partial and irregular producer windows cannot establish coverage of a monthly or quarterly bucket. PatchIt and GaugeIt owners need to reconcile the cadence and cutoff rule using signed producer bytes and confirm acceptable rollup semantics. See the trend preview contract and JR logs for local observations.

### INT-017 · 2026-11-24 · JR-107–JR-110 · Ticket observations

Use the provisional V1 aggregate fields and isolated tenant alias; preserve legacy V0 null ticket values and identical original-byte replay behavior. The PatchIt draft producer at `0863e280` still has an in-period cutoff and no approved SLA-evaluated cohort. GaugeIt cannot derive that cohort from the draft. Both application owners must agree on cutoff, distinct counts, resolution/reopen semantics, SLA eligibility, source revision and privacy before accepting signed interoperability. The provisional HTTP read remains under the existing synthetic preview flag.

### INT-017 verification · 2026-11-24

The exact PatchIt draft bytes at `0863e280` had SHA-256 `48b99c7b6b56127b2111a11f955489279474b24856732cdca6f2a40445df75f0`. The loopback application responded with HTTP 400 and `INVALID_FIELDS` during a real authenticated browser session. The three separate GaugeIt synthetic V1 fixture imports and their known values passed. This verifies the intended provisional boundary without resolving signed interoperability or accepting the draft cutoff or SLA cohort.

### INT-018 · 2026-11-24 · JR-112–JR-115 · MTTR duration cohorts

V2 assumes whole elapsed seconds, measured from synthetic import or triage to independent verification. The cohort is either all verified resolutions in the window or the standard-workflow subset. Explicit synthetic policy revisions must match for comparison. No draft PatchIt field is coerced into these assumptions. The PatchIt Phase 06 draft `c7360138` supplies a rounded integer mean, resolution count and in-period cutoff with unverified completeness. PatchIt and GaugeIt owners must reconcile clocks, reopen rules, denominator, distinct-cohort proof, cutoff and signed original bytes. See the trend contract and JR logs.

### INT-019 · 2026-11-24 · JR-117–JR-120 · Source freshness

The trend preview assumes its original UTC source cutoff is the evidence date and the database timestamp is receipt time. The selected view determines the latest observed period. Use synthetic 90-day age only and preserve explicit no-observation and invalid-time states. PatchIt draft c7360138 reports a source cutoff only. Owners still must reconcile producer cutoff semantics, cadence, trusted clock, freshness limits and verification using genuine signed delivery. See the trend contract and JR logs.

## INT-020 · Asset identity preview (provisional)

PatchIt Phase 06 at `c748bacba` publishes total affected and eligible assets with no key, alias or group fields. The GaugeIt-only `gaugeit.asset-risk.fixture.1` offline JSON uses a trusted local tenant UUID, a UTC reporting window and cutoff, a synthetic revision, opaque stable keys and period-local aliases, a single group per key and a complete distinct-asset denominator. This is an isolated immutable input adapter. PatchIt and GaugeIt owners need approved producer bytes and a signed version, namespace, key ownership/non-reuse, permitted aliases, eligible population, privacy and disclosure policy before activation. See [contract](../metrics/ASSET-RISK-CONTRACT.md).

## INT-021 · Open assignments and group methodology (provisional)

The PatchIt draft at `c748bacba` has no per-asset group counts or dated EPSS. GaugeIt's synthetic fixture assumes mutually exclusive source partitions of open ticket–asset assignments at cutoff and exact eligible asset membership. Optional exposure and criticality classifications remain separate. One fixture-wide date applies to optional EPSS probabilities, with group maxima limited to supplied values. Signed counterpart evidence needs to establish assignment deduplication, severity taxonomy, group coverage, classification and EPSS semantics. Confirm group disclosure, retention and production role/tenant rules before use. See [contract](../metrics/ASSET-RISK-CONTRACT.md).

## INT-022 · Aggregate heatmap preview (provisional)

The PatchIt Phase 07 draft at bca37b14 emits overall counts and lacks signed asset
group evidence. GaugeIt adds a bundled fixture with two known groups and three
distinct eligible assets per group. Its six severity buckets count open
ticket–asset assignments at cutoff. The CISO-only view accepts no filters or
detail requests and withholds all data for a small group. Reconcile signed
producer fields and methods, production access roles, disclosure and retention
before activation. See [preview contract](../metrics/ASSET-HEATMAP-PREVIEW.md).

## INT-023 · Synthetic mapping evidence (provisional)

PatchIt Phase 07 draft `4e603619` publishes unsigned aggregate counts with an
in-period cutoff and no framework/control identifiers, test evidence or scope
attestations. GaugeIt uses the existing versioned one-way offline
`gaugeit.patchit.provisional.0` fixture with a complete UTC period and known
distinct eligible asset denominator. The catalog and reference review are
GaugeIt-owned. An active synthetic reviewer records mapping relevance only.
PatchIt and GaugeIt owners must verify signed source bytes, reporting periods,
scope and denominator. Compliance and security owners must verify standards
usage, direct testing, applicability, reviewer and privacy policy before release.
See [the mapping contract](../compliance/MAPPING-PREVIEW.md).

### INT-024 | PROVISIONAL | JR-152–JR-160 | Advisory evidence and report projection

PatchIt Phase 08 `8914caf7` retains `PostureMetricsAdapter.java` and
`contracts/patchit-posture-v0.schema.json` at the draft `patchit-posture/0`
boundary. The adapter trusts a producer-supplied asset population and permits
the cutoff inside the reporting window. GaugeIt does not map those semantics
to its own complete-period synthetic v0, or interpret PatchIt risk acceptance
as a control exception. The report uses existing GaugeIt immutable fixture
provenance. See the [evidence contract](../compliance/EVIDENCE-SUFFICIENCY.md).
Both owners must reconcile signed bytes, cutoff, population and version before
a real one-way offline handoff can support reporting. GaugeIt compliance must
separately approve direct evidence, exception authority and framework scope.

Local verification at `29d3fd37`: the exact unsigned producer draft fixture at blob
`37af0a149067a5c65d8cfb87b47b88828a28fb3a` was rejected by GaugeIt's
`PatchItMetricsParser` with `INVALID_FIELDS`. The accepted GaugeIt Q1 fixture
`backend/src/test/resources/fixtures/patchit-provisional-valid.json` rendered
3 of 10 eligible distinct assets, 2 excluded and the original UTC cutoff in a
real PostgreSQL and Chromium run. The report displayed unavailable evidence
and exception status. This is local fixture verification. Genuine producer and
control-assurance reconciliation remains pending.

### INT-025 | PROVISIONAL | Session 17 dashboard preview

PatchIt Phase 08 `c441d591` still exposes unsigned `patchit-posture/0`. The
adapter accepts an in-window cutoff and owns producer-side open severity
counts. GaugeIt uses only existing synthetic complete-window trend fixtures.
The independent CISO risk fixture cannot identify a compatible dashboard
cohort. Both owners must reconcile signed bytes, scope, cutoff, eligible-asset
population and evaluated-SLA ticket method before real dashboard use. See
[preview contract](../dashboard/EXECUTIVE-PREVIEW.md).

Verified locally through Session 17 against Spring HTTP, PostgreSQL 16.16
and Chromium. PatchIt draft fixture blob
`37af0a149067a5c65d8cfb87b47b88828a28fb3a` returned HTTP 400
`INVALID_FIELDS`. The independent GaugeIt v1 fixtures produced Q1 3 affected
of 10 eligible assets, 2 breached of 8 evaluated tickets, and Q2 six verified
resolutions with each original cutoff. Real producer interoperability is
still unverified.

### INT-026 | PROVISIONAL | Session 18 chart and evidence states\n\nGaugeIt derives visualization and presentation from its existing synthetic quarterly contract. PatchIt Phase 09 at `dba46e66541af5414c21f489a5778d83fa2bcb8f` still contains unsigned `patchit-posture/0` fixture `37af0a149067a5c65d8cfb87b47b88828a28fb3a`. Its in-window cutoff and population fields require signed bytes and owner reconciliation of complete-quarter windows, denominators and freshness. No new API, schema or shared database. See [the dashboard contract](../dashboard/EXECUTIVE-PREVIEW.md).

**INT-026 verification, 2026-11-27.** The exact unsigned fixture `37af0a149067a5c65d8cfb87b47b88828a28fb3a` was rejected on the loopback Spring import endpoint with HTTP 400 `INVALID_FIELDS`. GaugeIt-owned synthetic fixtures exercised the quarter visualization and data states in Chromium with PostgreSQL-backed imports. That result leaves genuine producer interoperability unverified.

### INT-027 | PROVISIONAL | Session 19 executive draft

PatchIt `6c3ba0c782450fd87e3ab28397fa673b2386dd95` still produces the unsigned `patchit-posture/0` draft. Its adapter permits an in-window cutoff and provides a producer ticket population, unknown due-date count and mean duration. GaugeIt report drafts use their own synthetic v0–v2 snapshot inputs and require complete calendar windows, eligible-asset and evaluated-SLA denominators, and a versioned duration cohort. No producer fields, database coupling or onward handoff were added.

The copied byte-identical upstream test fixture `37af0a149067a5c65d8cfb87b47b88828a28fb3a` was rejected by the real GaugeIt parser with `INVALID_FIELDS`. Local PostgreSQL and Spring MVC checked count provenance and compatible Q1/Q2 duration change. PatchIt and GaugeIt owners must reconcile signed bytes, tenant identity, cutoff, population and cohort semantics before approving the real report. Governance still owns review, approval, privacy, retention and cost/benefit methodology. See [executive draft](../reporting/EXECUTIVE-DRAFT.md).

### INT-028 | PROVISIONAL | Session 20 reviewed archive

PatchIt Phase 10 `00ef43e93fde71d9cd4bf465fb89dd3803ad2936` adds an offline `patchit-posture-export/0` preview. Its fixture `d2fbebbe53b3060412bff93cdd3722249042e930` uses a February 2025 window and `patchit-posture-aggregation/0`, eligible-ticket counts and observed SLA breaches in the period. It declares `UNSIGNED_PREVIEW` and `SOURCE_UNVERIFIED`. GaugeIt uses only its existing synthetic v0–v2 types with audited calendar boundaries and evaluated-SLA denominators. The Phase 10 GaugeIt archive creates no producer migration, DB coupling or onward integration. Both owners must reconcile a signed export, tenant mapping, eligible populations, cutoff and cohort, with separate release and retention approval. See [archive contract](../reporting/EXECUTIVE-ARCHIVE.md).

**INT-028 local verification, 2026-11-28.** Verified blob identity for the new unsigned PatchIt fixture and sent its exact bytes through loopback Spring import. The new and legacy unsigned files both returned HTTP 400 `INVALID_FIELDS`. GaugeIt-owned synthetic v2 fixtures verified download and archive behavior with PostgreSQL. Genuine PatchIt acceptance remains open.

### INT-029 | PROVISIONAL | Session 21 transport and recovery

The GaugeIt-owned v0–v2 synthetic contract and app-owned database remain the only inputs to the HTTP and PostgreSQL verification. INT-028's unsigned export is a rejection fixture. Before real use, reconcile signed bytes, tenant mapping, reporting cutoff, population and cohort with PatchIt. GaugeIt operations and security own production recovery access, encrypted storage, RPO, RTO and promotion approval.

**INT-029 transport verification, 2026-11-29.** PatchIt Phase 11 `0544daf148519ae68bed24e9303012af80ae2990` still encodes `UNSIGNED_PREVIEW` with its own eligible-ticket and observed-breach semantics. Its exact export preview blob `d2fbebbe53b3060412bff93cdd3722249042e930` returned HTTP 400 `INVALID_FIELDS` on the packaged loopback service. An isolated PostgreSQL query confirmed the rejected input left the accepted synthetic snapshot, provenance hash and single import journal record intact.

**INT-029 recovery verification, 2026-11-29.** A PostgreSQL 16.16 round trip on an app-owned disposable cluster preserved the Q1 aggregate, exact source digest, reviewed mapping and exact approved HTML and review attribution. Missing report data and the wrong Flyway revision failed the read-only gate. The source fixture is GaugeIt-owned. No real producer bytes, durable backup policy or production recoverability were approved.

### INT-030 | Session 22 synthetic history and telemetry

The large-history drill uses 2,400 generated historical aggregate windows
and the existing provisional v2 Q1 fixture. It exercises GaugeIt's own
database and private timing meter. The other app owns the authentic signed
export. No producer format, application transport or database ownership
changed. Reconcile signed source provenance and the production load shape,
query SLO, metric and warning retention, allowed collectors and access
policy with PatchIt and the security/operations owners. The reference
counts and timing are reproducible only for the documented synthetic run.
See [trend performance](../operations/TREND-PERFORMANCE.md).

### INT-031 | PROVISIONAL | Session 23 producer and consumer

PatchIt Phase 11 `5d59428e633f25f176236962cdd96a5c040e7584` owns `patchit-posture-export/0`. It assigns a canonical content ID to a tenant UUID, half-open calendar month, UTC cutoff, methodology, eligible assets and tickets, exclusions and summary counts. The nullable remediation mean is in seconds. The source declares `UNSIGNED_PREVIEW` and `SOURCE_UNVERIFIED`. The exact fixture is blob `d2fbebbe53b3060412bff93cdd3722249042e930`.

GaugeIt v0–v2 uses an out-of-band synthetic tenant alias, exact byte digest and immutable app-owned PostgreSQL storage. An observed-period breach count cannot be divided by eligible tickets to reproduce GaugeIt's evaluated-at-cutoff rate. A nullable source mean cannot reconstruct its method, resolution total and verified cohort size. PatchIt and GaugeIt owners must reconcile signed bytes, trust roots and tenant identity, count semantics, time alignment and replay. See JR-221–225 for local evidence.

### INT-032 | PROVISIONAL | Session 24 release evidence

PatchIt Phase 12 `326dd2a14aa3ecdb3075d7635e1985fff5a4e19e` still includes the `patchit-posture-export/0` preview fixture, Git blob `d2fbebbe53b3060412bff93cdd3722249042e930`. The release checker only reads operational metadata. It adds no producer acceptance path, database sharing, real tenant mapping or downstream export. The `signed_patchit` gate requires authenticated bytes and both owners' approval of source identity, reporting windows, populations, units and cohorts as documented in INT-031. Local synthetic metadata cannot satisfy it.
