# GaugeIt compliance mapping review register (synthetic demonstration ONLY)

**Status:** No real compliance mapping, reviewer approval, framework edition, control test evidence or certification is recorded here. This document tracks a test-only review lifecycle for JR-016–JR-020, not an external control review.

| Mapping | Source / framework | Status | Evidence | Mock reviewer | Limitations / result |
|---|---|---|---|---|---|
| `EX-1` | `synthetic-q1` / `Example-Framework draft-v0`; cutoff 2026-04-02T00:00:00Z | candidate → mock-reviewed | `SYN-ref1` (illustrative unverified ref, **not** actual test evidence) | `reviewer-1`, 2026-04-03T00:00:00Z, **fictional role** | `MAPPING_ONLY_NO_CONTROL_TEST`; reviewed mapping only; validation **DENIED**, certification **NOT ASSESSED** |

**Required real review sign-off (PENDING):** Named accountable compliance owner and verified reviewer identity; approved framework edition and exact control-to-evidence crosswalk; actual tenant-scoped control operation/test artifacts with integrity, dates, and coverage; supported claim wording; approval version and revocation procedure. Never copy synthetic example into a customer dashboard.

**Data handling:** No raw vulnerability, asset name, hostname, ticket, customer contact or evidence files. Only synthetic reference handles. Source record and review state are immutable in the test harness; no durable persistence or authenticated audit trail. Reconcile under INT-002 and DEC-2026-05 in later compliance phase.

**Expected demo:** `node session-02-reference/compliance-demo.mjs`: first item `CANDIDATE_MAPPING_ONLY`, second `REVIEWED_MAPPING_ONLY`, both `complianceAssertion:null`, `certification:NOT_ASSESSED`, `riskConclusion:null`. Actual browser/API/control evidence not available.
