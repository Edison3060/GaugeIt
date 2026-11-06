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
