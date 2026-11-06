# Session 02 Phase 01B: Trust, privacy and interpretive guardrails

**Scope:** JR-011–JR-020 only. These are provisional reference behaviors, not production authorization, signed policy, authenticated exports, certified controls or actual PatchIt interoperability. Surveys and decisions are logged in the dated execution ledger.

## JR-011 inventory (2026-11-06)
- Source: `GaugeIt - Planning Questions.md`, `GaugeIt - Product Spec.md`, `Suite - Master Spec.md`, `Suite - To Be Scoped.md`, `Suite - Handoff Contracts and Evidence.md`, original Phase 01 JR-011–JR-020.
- Inspected repository phase branch `2a8b8d75c581014b3b6b659a9bb9b44e30a345c3` (68 tracked tree entries including directories). Root app has deployment scaffold but **no Spring/React application, real auth, server side tenant policies, retention rules, control review register or genuine PatchIt metrics**. Session 01 in-process reference does not authorize real users.
- Owners: GaugeIt owner for population/privacy/reporting decisions, PatchIt producer for JSON schema and source evidence, tenant/security owner for identity/privacy/retention, compliance reviewer for framework/version/control evidence and permissible report language.
- Approval dependencies: permitted view/export roles; client tenant mapping; identifier classification; aggregation/minimum group and complementary-cell rules; retention and deletion schedule; precise population and period; compliance framework version and evidence validation; real producer fixture. All **PENDING**.
- Main branch divergence: phase branch ahead 23 and behind 4 as inspected 2026-11-06. `INTEGRATION-ASSUMPTIONS.md` existed on main but not on this phase branch; mirrored and expanded here without treating main changes as merged.

## JR-012 provisional privacy contract (NOT OWNER APPROVED)
- **Data source:** only `gaugeit.patchit.provisional.0` synthetic in-memory report. `PatchIt-mock`, `synthetic:true`, UTC window and cutoff, `distinct-eligible-assets-v0`, distinct asset counts; no real producer payload.
- **Policy:** fail closed without policy. A **synthetic demonstration only** policy `preview-privacy-v0` uses minimum 5 observations per total cohort **and** per affected/unaffected complementary cell, to illustrate small-cell privacy protection. **5 is not an approved minimum**. Zero-denominator results are suppressed, not reported as 0%/all-clear. No asset names, IDs, address, client identifiers, raw findings or raw evidence in preview. No detailed export even for mock roles.
- **Freshness:** require explicit demonstration threshold; stale, future cutoff and unclassified states are withheld, not presented as current. Report UTC reporting window, source cutoff, age and synthetic method on accepted demo-only view.
- **Authorization:** caller-controlled actor roles in in-process reference are a mock, not server authentication. Real reports/exports remain disabled pending server-authenticated tenant isolation, CSRF, audit, secure redaction and approved retention/deletion.
- **Types:** synthetic report result `{status, compatibility, data:null|aggregate, sourceCutoffUtc?, reportingWindow?, sourceAgeSeconds?}`; counts are nonnegative safe integers, percent a non-rounded number when denominator > 0, absent/suppressed aggregate is `null`. Unauthorized fields and unknown policies reject.
- **Privacy negative tests:** tiny and complementary cohort, identifiers, cross-tenant actors, missing/forged actors, stale/future cutoff, unsupported export, oversized input. Actual HTTP/export security tests remain outstanding.

## JR-016/017 interpretive review contract (NOT COMPLIANCE APPROVED)
- Model candidate -> reviewed -> validated states; candidate links a synthetic snapshot and synthetic evidence references, with framework ID and version. Reviewed requires a mock compliance reviewer and limitations. Validated requires **real control-test evidence and authorized review in a future production service**, so the reference *always rejects* validation/attestation requests. A reviewed mapping is not validation or compliance. Never output certified/compliant or positive risk claims.
- Do not assert real SOC 2/ISO/PCI mapping accuracy from synthetic examples. Framework/version owners and report language require explicit human sign-off. Reject absent framework version, unsafe evidence refs, unauthorized promotion and untested control claims.

## Phase 01 gate
Full 20 JR acceptance requires genuine PatchIt contract/bytes, approved populations/denominators/tenant/privacy/freshness/retention, real app authentication and control review evidence, running API/browser/DB/CI tests, plus branch reconciliation. Synthetic V8/Node demonstrations are **not** substitute proof. No accepted merge.
