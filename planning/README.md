# GaugeIt — Offline Builder Lead reading guide

This local repository's root **is** the application implementation folder. The RES blueprint's `GaugeIt Workspace/GaugeIt/` maps to the root here. Never create a nested app tree under `planning/`.

**Source:** `Edison3060/RES-application-plan` SHA `596f8a1ad0997f2cdacfcc859107f3b642e2e545`, mirrored unchanged into `planning/RES-application-plan/`. The archived `GaugeIt Workspace/GaugeIt/README.md` is historical and describes scaffold files that may not actually exist; check current root source and 2026 research before assuming implementation.

**Read order:** shared 2026 research, suite master spec, handoff contract report, scoping decisions, `GaugeIt Workspace/Rules to Follow/`, Product Spec, Build Plan, HANDOFF, and all files in `GaugeIt Workspace/Project Info/08-junior-execution-roadmap/`. Resolve metric population, denominators, data freshness, framework review policy and schema version decisions before building dependencies.

**Process:** GLM 5.3 Lead (fixed) coordinates subagents, code review, testing, tracker and local Git commits. All coding/refactoring/test creation delegated to fixed DeepSeek V4.1 1017 subagents. Each JR step has a local checkpoint with honest tests/status; pending schema or privacy choices remain BLOCKED, not guessed. During offline development, no Git push/fetch/pull, network use, deployment, production access, or code modifications to other apps.

**Reference links:** Original suite-wide README links to workspaces of the other three apps not copied here; refer to the canonical RES repository. This app's roadmap and suite docs are mirrored at their original relative structure.
