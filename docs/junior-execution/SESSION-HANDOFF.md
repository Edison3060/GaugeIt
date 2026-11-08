# GaugeIt: Session 04 in-progress handoff

2026-11-08T09:55:17.617Z UTC. Claimed Session04 JR-031–040 on `work/gaugeit-phase-02` by gpt6-direct-s04-20261108T094944785Z. JR-031 DONE survey commit `0490c12ce6ff0757b58ec131fefbb784874fd05a`; JR-032 IN REVIEW specification checkpoint (this commit); JR-033 next; JR-034–040 NOT STARTED. Controller remains 04 IN_PROGRESS.

Read docs/backend/SNAPSHOT-MODEL-SURVEY.md and SNAPSHOT-DOMAIN-CONTRACT.md; adopt DEC-2026-08/INT-004. Build Java immutable snapshot/metrics record with V2 UTC column and tenant-scoped repository, no business API until auth. Previous Java21/Postgres16 CI run 42339224150 Maven 14/14 PASS on prior branch only; current JR-032 has 0 Maven tests, local Maven/Docker/psql absent. Inherited Docker Compose exposes port 5432 publicly and needs fixing before stack test. No PatchIt signed schema, real producer export, privacy/auth/retention review, or certification. Phase01 remains unmerged; no phase merge or deployment.
