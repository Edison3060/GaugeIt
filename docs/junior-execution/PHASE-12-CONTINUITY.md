# Phase 12 continuity and acceptance

## What a new maintainer reads

Read the [live session controller](https://github.com/Edison3060/GaugeIt/blob/control/session-state/docs/junior-execution/SESSION-CONTROL.md), then the [current handoff](SESSION-HANDOFF.md), [step register](STEP-REGISTER.md) and [append-only log](STEP-LOG.md) on the Phase 12 branch. The original roadmap and planning handoff are historical specifications. Use [draft PR #11](https://github.com/Edison3060/GaugeIt/pull/11) to verify the candidate head, the Phase 11 base, CI and independent review.

| Field | Required evidence |
|---|---|
| Step ID and status | One exact `JR-NNN` row per step. `DONE` means that row's original acceptance evidence. `IN REVIEW` means local work exists with named external proof still open. `BLOCKED` means an explicit unmet requirement. A controller state cannot override any row. |
| Revisions | Full Git SHAs for source, evidence checkpoint and candidate. The phase branch and stacked PR carry ancestry. |
| Upstream version and evidence | Producer, exact schema version, source revision and original bytes digest. Use a signed evidence reference from approved storage when available. Record missing signature or contract approval explicitly. |
| Metric provenance | Tenant binding and versioned cohort, half-open start/end and cutoff in UTC, labeled numerator/denominator and exclusions. Duration is in seconds. Unknown measurements remain absent; a measured zero remains numeric. |
| Policy and review | Independent reviewer and UTC timestamp on the exact candidate or report artifact. Record unresolved privacy, source equivalence, mapping, retention and release approvals as open. |
| Access and rollback | Approved storage reference plus owner roles for authorized evidence access. Record the tested prior revision, target and rollback result if verified. Use an explicit unavailable state where evidence is missing. |
| Continuation | Next unfulfilled gate, owner and evidence needed. The final numbered session has no successor. |

Never promote a status using stale SHAs, unsigned exports, synthetic review, absent access approval or a planning-template assertion. Missing privacy evidence or an unreviewed mapping blocks release acceptance.

## Reproduce the known-value route

Use a disposable local PostgreSQL 16 database, Java 21, Maven, Node 24 and the repository at the selected revision. Do not reuse production credentials. Run these from the repository root with the local backend connection variables configured for that disposable database.

```bash
mvn -B -ntp -f backend/pom.xml verify
(cd frontend && npm ci --no-audit --no-fund && npm run lint && npm run typecheck && npm test && npm run build)
node --test session-01-reference/test.mjs session-02-reference/test.mjs
python3 backend/scripts/test-private-release-evidence.py -v
bash backend/scripts/with-synthetic-postgres.sh python3 backend/scripts/verify-synthetic-http.py report-truth
bash backend/scripts/with-synthetic-postgres.sh python3 backend/scripts/verify-synthetic-http.py report-refusals
bash backend/scripts/with-synthetic-postgres.sh bash backend/scripts/verify-synthetic-recovery.sh positive
bash backend/scripts/with-synthetic-postgres.sh bash backend/scripts/verify-synthetic-recovery.sh refusals
```

In the report truth fixture, compare Q1 and Q2. Q1 has 3/10 affected assets and 2/8 SLA breaches, with cutoff 2026-04-02T00:00:00Z. Q2 has 0/12 affected assets and 0/5 SLA breaches, with cutoff 2026-07-02T00:00:00Z. Mean remediation changes from 1,800 to 1,350 seconds. The reviewed download retains both source hashes and its own exact bytes. In the browser, sign in as the provisioned synthetic reviewer, open Trends and select 2026 quarterly data. At 320 px, Q1 shows 5 open, 3 verified resolved and 2 SLA breached. Q2 shows 4 open, 6 verified resolved and 0 SLA breached. Compare the tables and print the reviewed HTML through Chromium. Keep this check synthetic. The distinct Session 02 reference demonstration uses 6/12 eligible assets for its own fixture.

## Open acceptance work

1. Repository maintainers need the five hosted jobs to execute and provide the PR and exact candidate evidence described in the [private release checklist](../operations/PRIVATE-RELEASE-EVIDENCE.md). Resolve JR-214 and inherited stacked phase acceptance in order.
2. PatchIt and GaugeIt owners need signed original export bytes and approval of tenant binding, source version, cutoff, eligible populations and matching methods. PatchIt Phase 12 at `326dd2a14aa3ecdb3075d7635e1985fff5a4e19e` retains the unsigned `patchit-posture-export/0` fixture. See [INT-031 and INT-032](INTEGRATION-ASSUMPTIONS.md).
3. Security, privacy, compliance and accessibility reviewers need exact source and report evidence. Candidate advisory mappings lack independent control-testing evidence.
4. Operations and the owner need an approved private target and evidence of TLS, readiness, restore/rollback and change authorization. The synthetic restore procedure cannot authorize traffic changes. Keep previous approved service state in place if release verification is incomplete.

Read the live controller before any new work. Completing these acceptance gates is separate from the final numbered roadmap assessment.

## Final numbered assessment, 2026-12-01

The 240-step register has 48 DONE, 190 IN REVIEW and 2 BLOCKED. JR-214 retains its prior Phase 11 status. JR-234 requires approved private candidate TLS, verified live output and rollback evidence. JR-231 and JR-236 completed their surveys. See the [current handoff](SESSION-HANDOFF.md) for all ten final dispositions and commit references.

The final technical revision is `5c58fd01db1f52d68586fd5338bd0df5adbccaa7`. Draft PR #11 ran against test merge revision `1eb97036ed93632915a61e62f2cae19d21b1766d`, with Phase 11 still the base. All four workflows and five jobs passed: [backend and live Compose](https://github.com/Edison3060/GaugeIt/actions/runs/46588843471), [frontend lint, tests and build](https://github.com/Edison3060/GaugeIt/actions/runs/46588843536), [reference and evidence-checker tests](https://github.com/Edison3060/GaugeIt/actions/runs/46588843544) and [source and runtime image scanning](https://github.com/Edison3060/GaugeIt/actions/runs/46588843451). These are the Phase 12 technical results. Release acceptance still requires signed PatchIt evidence, independent review and an approved private environment. Await those gates before pursuing phase acceptance or a launch.
