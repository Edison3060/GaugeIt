# GaugeIt Session 15 handoff

**READY WITH PROVISIONAL INTEGRATION.** The ten assigned checkpoints passed local
verification on `work/gaugeit-phase-08`. The branch stacks on unaccepted Phase 07
at `3cd8baaae634fa1e7e73815c2e583549a88699af`. [Draft PR #7](https://github.com/Edison3060/GaugeIt/pull/7)
targets Phase 07 and remains unmerged. Technical head `a33ee59c7edd96b023479b1317fdae6bf1fb3f86`.

| JR | Status | Pushed checkpoint |
|---|---|---|
| JR-141 | DONE | [a145771e](https://github.com/Edison3060/GaugeIt/commit/a145771e65f86ee7963f19d7b5cd0140c570eff7) |
| JR-142 | IN REVIEW | [017f879c](https://github.com/Edison3060/GaugeIt/commit/017f879c69fbb5bf9e8ecae3621b8788be7c5f93) |
| JR-143 | IN REVIEW | [17e805a4](https://github.com/Edison3060/GaugeIt/commit/17e805a41ca592624f7205c19adc5a0d14748411) |
| JR-144 | IN REVIEW | [4cf941f2](https://github.com/Edison3060/GaugeIt/commit/4cf941f25a3ae36a828dd5216c3b7f87d1588fe1) |
| JR-145 | IN REVIEW | [8849939d](https://github.com/Edison3060/GaugeIt/commit/8849939d903cbd177a8e8113526450b8b0b5f56d) |
| JR-146 | DONE | [58ea7de7](https://github.com/Edison3060/GaugeIt/commit/58ea7de71cf9e7dc80eef97dc33396b2c1c512f9) |
| JR-147 | IN REVIEW | [a2100fbd](https://github.com/Edison3060/GaugeIt/commit/a2100fbdb695acd7d1fd3b18dce05d1222ab1534) |
| JR-148 | IN REVIEW | [bd5b734a](https://github.com/Edison3060/GaugeIt/commit/bd5b734af1cd51abca462b34de11048ca9ce650a) |
| JR-149 | IN REVIEW | [c4c96f2a](https://github.com/Edison3060/GaugeIt/commit/c4c96f2a271ae8dc0da7829b1136e88aacce412b) |
| JR-150 | IN REVIEW | [a33ee59c](https://github.com/Edison3060/GaugeIt/commit/a33ee59c7edd96b023479b1317fdae6bf1fb3f86) |

## Verified behavior

The registry pins three exact framework, edition and control keys and returns
publisher references with no edition fallback. A default-off, in-process
synthetic service persists a candidate and then an independent review against
an immutable same-tenant snapshot. It records server actor and UTC timestamp,
the confirmed framework tuple and a structured rationale. State remains
advisory. Candidate validation requires review. Reviewed validation requires
a separate direct control test. Neither gate can write a validated state in
this increment. There is no new HTTP route or reporting UI.

The known Q1 fixture readback has **3 affected of 10 eligible distinct assets**,
with two excluded outside the denominator, and a source cutoff of
`2026-04-02T00:00:00Z`. Review kept the original source digest and the
`ISO-27001 / 2022 / A.8.8` reference. The exact unsigned PatchIt Phase 07
draft `4e603619` was rejected with `INVALID_FIELDS`, as intended.
See [catalog](../compliance/FRAMEWORK-CATALOG.md), [lifecycle](../compliance/MAPPING-PREVIEW.md)
and [INT-023](INTEGRATION-ASSUMPTIONS.md#int-023--synthetic-mapping-evidence-provisional).

## Verification

- Local Zulu Java 21.0.9, Maven 3.9.11 and fresh loopback PostgreSQL 16.16
  ran `mvn -B -f backend/pom.xml verify` with the Mockito agent and passed
  124/124. Flyway applied V1–V8. The JR-148 focused set passed 14/14 and the
  JR-149 known fixture passed 1/1. Node 24.22.3 passed frontend typecheck,
  bundle and 30/30 DOM tests, and 42/42 reference tests.
- Technical-head GitHub evidence
  [Java/PostgreSQL, readiness, fail-closed startup and isolated Compose](https://github.com/Edison3060/GaugeIt/actions/runs/45741606709),
  [frontend](https://github.com/Edison3060/GaugeIt/actions/runs/45741606711),
  [reference](https://github.com/Edison3060/GaugeIt/actions/runs/45741606738).
  Earlier [backend run](https://github.com/Edison3060/GaugeIt/actions/runs/45741100976)
  failed because an existing replay check expected the latest version to stay
  V6 after adding V7. JR-148 preserved the zero-migration assertion and checks
  that replay retains the actual prior version.
- Verified GitHub ancestry and all 18 changed blobs against the reviewed local
  tree. Only assigned register rows changed, and the prior append-only log is
  an exact byte prefix.

## Continuation and open approvals

The next bounded session is Session 16, JR-151–JR-160, on this same branch.
Re-read the live controller and start at JR-151, the survey of evidence
sufficiency and exceptions. Scope review evidence before adding any reporting
widgets. Keep advisory mapping separate from a statement on control operation.

Phase 07 and Phase 08 acceptance, signed producer bytes, cutoff and population
approval, framework applicability and rights, direct evidence qualification,
production role, access, retention and privacy policy, and independent review
remain open. Branch protection and ruleset lookups returned GitHub 403.
The drafts remain unmerged and no deployment was performed.
