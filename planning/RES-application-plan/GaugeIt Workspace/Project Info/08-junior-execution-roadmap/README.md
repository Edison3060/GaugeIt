# GaugeIt — 240-Step Junior Builder Execution Roadmap

GaugeIt is the **fourth, currently unbuilt** RES application. This is its complete **ordered implementation work manual** (JR-001–JR-240, 12 phases). Each phase has four defined ownership tracks with five separate tasks: inspect, specify, implement, verify correct case, verify negative/failure case. Every JR gives exact Where, Do exactly, Pass/evidence and Mistake to avoid; every phase has an exit gate.

**Read first:** [suite master specification](../../../Suite%20-%20Master%20Spec.md), [2026-11-02 research](../../../Suite%20-%20Research%20Refresh%202026-11-02.md), [handoff/evidence study](../../../Suite%20-%20Handoff%20Contracts%20and%20Evidence.md), [open decisions](../../../Suite%20-%20To%20Be%20Scoped.md), [GaugeIt Product Spec](../GaugeIt%20-%20Product%20Spec.md), [historic Build Plan](../GaugeIt%20-%20Build%20Plan.md), then this manual. A proposed metric or tech stack is not a signed decision.

**Job:** Import periodic offline PatchIt-owned `posture-metrics.json` into a separate GaugeIt database; show transparent time-series posture, stable-denominator metrics, data freshness, asset risk concentration, reviewed control mappings and board-ready reports. GaugeIt **does not** contact PatchIt's DB/API live, rescore findings, set patch tickets or grant security certifications. A framework hint is not proof of compliance.

## Ordered phases

| Phase | JR range | Guide | Phase exit requirement |
|---|---|---|---|
| 01 | JR-001–JR-020 | [Product boundaries and reporting governance](01-PRODUCT-BOUNDARIES-AND-REPORTING-GOVERNANCE.md) | Approve meaningful metrics, tenant model, snapshot provenance and compliance language before any chart design |
| 02 | JR-021–JR-040 | [Backend scaffold and snapshot persistence](02-BACKEND-SCAFFOLD-AND-SNAPSHOT-PERSISTENCE.md) | Create an isolated supported backend/database with repeatable migrations and health |
| 03 | JR-041–JR-060 | [Authentication, frontend shell and tenant data](03-AUTHENTICATION-FRONTEND-SHELL-AND-TENANT-DATA.md) | Only permitted leadership users may see tenant-scoped metrics and reports |
| 04 | JR-061–JR-080 | [PatchIt snapshot import and versioning](04-PATCHIT-SNAPSHOT-IMPORT-AND-VERSIONING.md) | Consume real PatchIt-owned aggregates, detect duplicates/overlaps and never fabricate freshness |
| 05 | JR-081–JR-100 | [Metric semantics, denominators and quality](05-METRIC-SEMANTICS-DENOMINATORS-AND-QUALITY.md) | Build explainable deterministic aggregates from imported measures without division or selection bias |
| 06 | JR-101–JR-120 | [Time-series posture and trends](06-TIME-SERIES-POSTURE-AND-TRENDS.md) | Build period-correct comparable trends with no invented interpolation |
| 07 | JR-121–JR-140 | [Asset risk clustering and heatmaps](07-ASSET-RISK-CLUSTERING-AND-HEATMAPS.md) | Show exposure concentration without reidentifying restricted assets or inventing risk scores |
| 08 | JR-141–JR-160 | [Compliance framework mapping and review](08-COMPLIANCE-FRAMEWORK-MAPPING-AND-REVIEW.md) | Use evidence-backed mapping as advisory context, never automatic compliance attestation |
| 09 | JR-161–JR-180 | [Executive dashboard composition and accessibility](09-EXECUTIVE-DASHBOARD-COMPOSITION-AND-ACCESSIBILITY.md) | Produce a truthful accessible leadership view across source freshness, risk trends and methodology |
| 10 | JR-181–JR-200 | [Board-ready reports and human review](10-BOARD-READY-REPORTS-AND-HUMAN-REVIEW.md) | Generate traceable executive narrative from period metrics without unsupported claims |
| 11 | JR-201–JR-220 | [Security, CI, recovery and performance](11-SECURITY-CI-RECOVERY-AND-PERFORMANCE.md) | Exercise runtime failures, authorization and restore before promoting dashboards |
| 12 | JR-221–JR-240 | [Producer/consumer validation and private launch](12-PRODUCER-CONSUMER-VALIDATION-AND-PRIVATE-LAUNCH.md) | Prove PatchIt producer bytes and truthful report behavior, not a static mockup |

## Execution rules

1. At each task, locate real files and signed consumer/producer contract; mark BLOCKED where policy, reporting denominator, framework evidence or JSON field remains undecided.
2. Create smallest approved Java/React/SQL unit (proposed Spring Boot + Java, React/Vite, PostgreSQL; exact versions locked in Phase 02). Only use `io.muzoo.ssc.gaugeit` if approved; no source code comments per standing workspace rules.
3. Test with synthetic **known expected counts and windows**, including missing/stale/overlap data, tenant isolation, import idempotency, authentic PatchIt fixture, and browser/assistive technology checks.
4. Record Git SHA, commands, API and chart values, expected/actual result, audit, rollback and reviewer in [PROGRESS-TRACKER.md](PROGRESS-TRACKER.md).
5. At phase gates rerun earlier tests; at release distinguish documented, implemented, tested, CI passed, merged, deployed and live verified.

Supporting docs: [file ownership map](IMPLEMENTATION-FILE-MAP.md), [reference recipes](REFERENCE-RECIPES.md), [debug guardrails](SENIOR-GUARDRAILS-AND-DEBUG-DECISIONS.md), [tracker](PROGRESS-TRACKER.md).

**Current execution status:** 240 tasks NOT STARTED. Writing this roadmap does not create the backend, frontend, dashboards, mapping evidence or functional imports.
