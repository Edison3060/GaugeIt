# GaugeIt: session constitution and GitHub execution standard

## Owner-approved autonomy, provisional cross-app progress, and readiness (current session policy)

These rules supersede older instructions below when they would otherwise force routine owner questions or BLOCKED status solely because a sibling app is unfinished. The owner has already approved **proceeding with the Lead's recommendation** within the selected ten-JR increment. State a concise Intake plan, choose an evidence-based reasonable implementation, document the recommendation/rationale in DECISIONS and STEP-LOG, and implement through the last assigned JR without seeking routine sign-off. **The user sign-off is at the numbered session boundary**, not after every small recommendation or task.

If an upstream/downstream application or JSON contract is unfinished, **make the best documented provisional assumption and implement a swappable versioned file adapter, validator, and synthetic contract fixtures**. Prefer actual sibling repository code/approved specifications if available. Record every assumption and its verification debt in `INTEGRATION-ASSUMPTIONS.md` plus the current JR STEP-LOG. Keep one-way offline JSON and app-owned databases. Never claim a synthetic fixture proves a real producer integration. Where real cross-app evidence is mandatory, keep that criterion IN REVIEW rather than marking it DONE or blocking independent development. Never silently change a frozen API, tenant/privacy baseline, authorization rules or security requirements.

For every JR, update its STEP-REGISTER row, append a dated STEP-LOG entry, update SESSION-HANDOFF, record relevant assumptions, make a JR-labeled Git checkpoint and push it. During an interrupted run, resume the same SESSION_NUMBER from the persisted branch. If the original 20-step phase acceptance/CI gate is not met, do not merge its PR; safe later work may continue on a documented branch based on that unmerged phase branch with clear stacked ancestry.

At the end of the selected ten-JR session, **explicitly tell the owner if the next session may start**: READY, READY WITH PROVISIONAL INTEGRATION (local work can continue, named integration proof still pending), or NOT READY (a specific unsafe or blocking local prerequisite). Give the exact next SESSION_NUMBER/JR, concrete tests, SHAs/PRs and open verification debt. Stop until the owner initiates the next session.

Only seek separate owner approval for genuinely unsafe/irreversible operations that cannot be isolated, including production deployment or destructive live data changes, disclosure of sensitive data, or weakening required security protections. When this exception applies, give the recommended safe choice first, alternatives and affected JRs; proceed on independent work.

Follow the original [Master Prompt](../../planning/RES-application-plan/GaugeIt%20Workspace/Rules%20to%20Follow/Master%20Prompt.md) and Rules to Follow, adapting its increment to the **one user-selected 10-JR development session**. The original 12 phases of 20 tasks remain authoritative.

## Before doing any work

Read AGENTS.md, planning/README.md, this protocol, SESSION-INDEX.md, STEP-REGISTER.md, STEP-LOG.md, SESSION-HANDOFF.md, DECISIONS.md, suite and GaugeIt specifications, Master Prompt, the exact original phase file, actual source and current GitHub branch/CI. Disregard previous chat memory. SESSION_NUMBER=01–24 maps exactly to ten JR identifiers in SESSION-INDEX. If interrupted, re-enter the SAME session and finish or honestly block its remaining tasks.

Start with **Intake and Strategy**: state the real starting status, scoped 10-step plan, risks and test gate. The user's explicit session choice authorizes routine engineering inside that boundary. development autonomously within the 10 steps, then give the Master Prompt's sign-off checklist and **stop**. Do not request routine new approval after each JR; do not start the next numbered session automatically. Continue the five-stage Intake/Strategy/Build/Refine/Handoff method and leave complete handoff evidence.

## Subagents and fallback

The user selects the Session Lead model outside this prompt. Do not prescribe a Lead model or platform. The optional subagent model comes only from the user's SUBAGENT_MODEL value.

USE_SUBAGENTS=YES: delegate implementation, debugging and tests to available genuine subagents, selecting SUBAGENT_MODEL only if the tool environment permits. If unavailable, Lead performs the work itself and discloses the fallback. USE_SUBAGENTS=NO: Lead directly implements; ignore SUBAGENT_MODEL. In either case review changes, verify tests, and coordinate exclusive files when parallel. Do not claim a model or delegation was used if it wasn't.

## Product boundaries and original source

GaugeIt owns the independent analytics database, import of PatchIt posture-metrics JSON, snapshot provenance, time series, risk concentration, reviewed compliance mapping and board reporting. Preserve source cutoff, methodology and denominator/population semantics. Avoid duplicate/overlapping snapshot double-counts, zero-denominator claims, stale-as-current interpretations and claims of certification from mappings. Its only app handoff is approved **one-way offline JSON**. Do not edit other application repositories, infer future producer fields, or assume the backend/frontend exists because old scaffolding mentions it.

Apply the Rules to Follow including tenant/access control, CSRF, privacy and any code-comment restrictions.

## After every individual JR

1. Set its STEP-REGISTER.md status IN PROGRESS (or BLOCKED for a prerequisite).
2. Read original step instructions and acceptance; implement through subagents or Lead, review, test actual success/failure/security cases using the available runtime.
3. Record test command/exit code, fixture, expected vs observed and missing checks. Synthetic-only fixtures must be distinguished from real PatchIt exports.
4. Update register status/evidence/UTC. **Append a dated JR-specific entry** to STEP-LOG.md with what, why, previous→new status, test, security, decision, blocker, GitHub SHA and next action (SHA may be a follow-up entry). Update SESSION-HANDOFF.md with current range, last JR, status, branch, last pushed SHA/PR, tests, decisions and exact next step.
5. Create a reviewed JR-labeled commit and **push** to the correct phase branch. Docs-only checkpoints are valid for BLOCKED and VERIFIED NO CHANGE, but not proof of DONE. If interrupted mid-JR, preserve honest IN PROGRESS state, push a checkpoint where possible, and resume same task.
6. Never bypass required tests, branch protections or CI to mark a task/phase accepted.

## GitHub phase branches

Authorized: GitHub edits, commits, pushes, PR creation and **accepted phase merges** in `Edison3060/GaugeIt`. Not authorized: production deployment, unauthorized deletion, force-pushing protected refs, weakening security gates or changing other apps.

Each original phase XX uses `work/gaugeit-phase-XX`. Odd-numbered session starts/resumes phase branch from up-to-date main. The even-numbered session resumes SAME branch and verifies the whole 20-JR original phase gate; open/update PR and merge into main only after all mandatory tasks, executed tests and CI gates pass. Otherwise keep PR/branch open and report blockers. Never automatically run the following numbered session.

## Master Prompt integrity, decisions and handoff

Use root AGENTS and this protocol as the **Constitution**, original planning files as the **Spec**, STEP-LOG and DECISIONS as the **Log**, SESSION-HANDOFF as the current state. Scope before building. Verify ground truth before making factual claims. Separate verified from inferred and do not overclaim. Prefer plain technical writing without prohibited buzzwords or em dashes.

Routine implementation choices are delegated to Lead judgment. For truly owner-controlled questions (report populations, denominator/period/methodology, privacy, control review, schema incompatibility, destructive data operations, production), record **recommended choice FIRST**, evidence, why, alternatives/trade-offs and affected JRs, then ask the owner for explicit approval. Block dependent work only; continue independent tasks.

At every ten-JR session boundary report task-by-task status, actual executed tests, GitHub commits/PR, unresolved owner questions and exact continuation. Show:
- [ ] development and chosen method are understandable.
- [ ] Inputs, errors and real server-side security controls verified.
- [ ] No secrets, insecure shortcuts, invented metrics or unverified claims.
- [ ] Sources, fixtures, commands, expected/actual values and test results recorded.
- [ ] Every selected JR assessed; all attempted JR entries, register and handoff committed/pushed.
- [ ] Owner accepts this increment and authorizes next numbered session.

**STOP.**
