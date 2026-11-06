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

### DEC-2026-01 | PENDING | JR-002–JR-005 | Leadership periodic report/view boundary
- **Exact question requiring owner approval:** May GaugeIt proceed with an initially **read-only periodic aggregate report shell**, sourced exclusively from manual offline PatchIt JSON, with ALL ratio/chart views unavailable until signed populations, metric methods, user roles/tenant policy and source freshness thresholds exist? Which leadership roles and permitted aggregate categories are approved for the first shell?
- **RECOMMENDED ANSWER:** Approve the **offline, tenant-authorized read-only summary boundary** now and keep numerical/report claims and sensitive asset identifiers disabled until separately approved schema, denominators, freshness and access policy. Preserve explicit source cutoff and methodology in any eventual display.
- **Why:** Locked suite architecture already prohibits live ticket access; the first-pass GaugeIt Product Spec is unsigned, no actual PatchIt producer payload exists, and missing denominators could produce misleading charts. This option avoids false status or privacy exposure while enabling later implementation.
- **Alternatives / trade-offs:** (a) Develop provisional chart and fake payload now: faster demo but hardcodes owner-reserved schema/denominators and risks rework; **reject**. (b) Live PatchIt DB/API queries: violates suite boundary; **not an option**. (c) Wait for every policy before even designing UI: safest but delays independent boundary documentation.
- **Blocked JR IDs:** JR-002 contract acceptance; JR-003 implementation; JR-004 output verification; JR-005 runtime negative tests. JR-006 survey remains independently eligible.
- **Owner approval and timestamp:** PENDING, no signature or authorized roles/population/freshness threshold provided.
- **GitHub issue, commit or PR:** `work/gaugeit-phase-01`; see JR-002 checkpoint and STEP-LOG.

### DEC-2026-02 | PENDING | JR-007–JR-010 | PatchIt producer-owned versioned posture metrics handoff
- **Exact question requiring owner approval:** Require a field-by-field producer+consumer signature and an actual PatchIt-generated JSON fixture before implementing or accepting GaugeIt's importer? Confirm source/tenant namespace, time-window boundaries, freshness rule, eligible populations/denominator/exclusions, metric methods/units and unknown-version/conflict/overlap handling when the producer is ready.
- **RECOMMENDED ANSWER:** **Yes: keep JR-007–JR-010 blocked** pending a real PatchIt export, producer-owned versioned JSON Schema (Draft 2020-12 suggested, subject to producer compatibility), signed metadata/units, tenant/freshness/denominator rules, and positive, stale, sparse and invalid fixtures. Default to fail-closed for unknown versions, undefined semantics or absent cutoff; show N/A for zero denominator. No backward workflow or direct DB/API access.
- **Why:** Current PatchIt repo main `7720806e3384574f07ae3713f75220aa4183b90e` has 48 tracked planning/config files but no producer source, exported payload or tests (checked 2026-11-06). Suite handoff research is explicitly a 2026-11-02 **draft for approval**, not signed. A consumer-chosen schema would claim unsupported compatibility and could hide cohort or age errors.
- **Alternatives / trade-offs:** (a) Fake producer payload + provisional consumer parser gives a fast demo but high risk of schema drift and false coverage; **reject**. (b) Build consumer-owned schema and ask PatchIt to conform later shifts producer ownership and can break releases; **reject**. (c) Direct PatchIt database/API queries bypass a signed JSON handoff; **prohibited**. (d) Wait for real producer but prepare an unsigned field and test checklist now; **recommended**.
- **Blocked JR IDs:** JR-007 signing; JR-008 build; JR-009 authentic normal-path producer/consumer test; JR-010 real negative/fail-closed test. Later importer and metrics phases also depend on this but are OUTSIDE Session 01.
- **Owner approval and timestamp:** PENDING, no version, denominator, methodology or real producer sample signed.
- **GitHub issue, commit or PR:** `work/gaugeit-phase-01`, JR-007 checkpoint, SESSION-01-READINESS.md.

### 2026-11-06 | DEC-2026-02 research addendum (not owner approval)
- Official JSON Schema https://json-schema.org/specification confirms Draft 2020-12 as current published dialect when checked 2026-11-06; format annotations alone are not an exhaustive UTC validation control: https://json-schema.org/draft/2020-12/json-schema-validation . OWASP API1 broken object-level authorization and API4 resource-consumption risks motivate future tenant/size checks: https://api-security.owasp.org/editions/2023/en/0x11-t10/ .
- Choice remains **PENDING**: neither standards publication nor an illustrative field table constitutes a PatchIt producer contract, signed method, privacy/tenant policy, authentic fixture or working validation tests.
