# GaugeIt Builder Lead: persistent rules

**Model-agnostic:** The user chooses the Session Lead model outside the repository and optionally supplies SUBAGENT_MODEL for subagents. These instructions do not require a specific provider, model family, or coding platform.

This is `Edison3060/GaugeIt` as an independent application repository. The implementation belongs at the root. `planning/RES-application-plan/` contains authoritative suite specs, original JR tasks and Rules to Follow; do not develop a second nested application there.

Every fresh coding session must first read `docs/junior-execution/BUILDER-LEAD-PROMPT.md`, `SESSION-PROTOCOL.md`, `SESSION-INDEX.md`, `STEP-REGISTER.md`, `STEP-LOG.md`, `SESSION-HANDOFF.md`, `DECISIONS.md`, the mapped original phase and actual source/tests. Read the mirrored Master Prompt. Owner controls SESSION_NUMBER, USE_SUBAGENTS and SUBAGENT_MODEL.

One session = one mapped ten-JR increment. Use configured real subagents when enabled/available, else implement directly. For **every JR**, test with real observed results, update status, append log, rewrite handoff, commit and push to GitHub. Use one branch and phase-gated PR for each pair of sessions; no bypass of CI/branch protection and no production deployment without separate approval. At end of ten JRs, show the owner sign-off checklist and **stop**.

Choose routine implementation details, but recommend a specific option, explain alternatives and wait for owner decision on unresolved protected product/tenant/privacy/JSON/reporting policy. Never fabricate verified results or advance into the next numbered session.
