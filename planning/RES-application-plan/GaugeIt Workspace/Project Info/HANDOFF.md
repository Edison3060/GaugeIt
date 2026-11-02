# GaugeIt - Handoff Document

> **2026-11-02 REBASELINE:** GaugeIt is scaffolding only; **no implemented backend, frontend or tested app features**. Slice 0 only. Posture-metrics JSON and real snapshots do not exist; control mapping is not certification. Read [2026 suite research](../../Suite%20-%20Research%20Refresh%202026-11-02.md) and [modernization roadmap](../../Suite%20-%20Modernization%20Roadmap.md). Old details below are historical, not current version/status claims.

> **Purpose:** Self-contained context for a fresh session. Read this with `Master Prompt.md` (constitution) and `GaugeIt - Product Spec.md` (the bible) to continue without memory loss.
> **Project type:** Personal project, part of a four-app cybersecurity suite.
> **Last updated:** 2026-07-26.

---

## 1. What GaugeIt is

GaugeIt is the understanding layer of a four-app cybersecurity suite. Leadership ingests the aggregated posture metrics handed over by the blue team in PatchIt and renders them as risk heatmaps, compliance mappings, and board-ready reports. GaugeIt is the end of the line. It does not export a JSON file to a downstream app, because there is no downstream app.

The suite is a one-way pipeline: PLogIt (capture) to JudgeIt (judge) to PatchIt (fix) to GaugeIt (understand). Each app is standalone, owns its own database, and connects to the next app only through a single JSON file.

## 2. Project layout (important, read this)

```
GaugeIt Workspace/                          <- all paths below are relative to here
  GaugeIt/                                  <- the actual project
    backend/              <- Spring Boot (built Slice 1 onward, package io.muzoo.ssc.gaugeit)
    frontend/             <- React + Vite (built Slice 2 onward, visualization-heavy)
    .github/workflows/    <- CI pipeline
    Caddyfile             <- reverse proxy and TLS template (deployer adapts or replaces)
    docker-compose.yml    <- dev
    docker-compose.prod.yml <- prod override
    README.md
  Rules to Follow/
    Master Prompt.md      <- constitution (read first)
    My Style.md           <- writing style (applies to all prose)
  Project Info/
    HANDOFF.md            <- this file
    GaugeIt - Product Spec.md    <- the bible
    GaugeIt - Build Plan.md      <- slice roadmap (Slice 0 done, rest pending)
    GaugeIt - Process Log.md     <- per-slice decisions (empty, fills over time)
    GaugeIt - Knowledge Base.md  <- consolidated learnings + standing rules
    GaugeIt - Planning Questions.md <- decision provenance (empty, fills over time)
```

`GaugeIt/` is the project. Everything else in the workspace is planning and reference.

The suite-level documents live one level up, alongside the other workspaces:

```
Cybersecurity/                             <- the suite root
  Suite - Master Spec.md                   <- the locked foundational vision
  Suite - To Be Scoped.md                  <- the open design work for all three apps
  PlogIt Workspace/   JudgeIt Workspace/   PatchIt Workspace/   GaugeIt Workspace/
  Rules to Follow/                         <- shared copies of the constitution and style
```

## 3. What works right now

The repository holds only the scaffolding layer. There is no application code. What exists:

1. The dev and prod Docker Compose stacks. Postgres runs immediately, and backend and frontend are under the `app` profile, so a bare `docker compose up` only starts the database.
2. The CI pipeline (build and test jobs that skip cleanly until code exists, plus Semgrep and Trivy as blocking gates).
3. The environment template (`.env.example`), the Caddy reverse proxy template, the editor and git config files.
4. A product-facing README that is honest about the project status.
5. The planning documents in `Project Info/`: a first-pass Product Spec, a first-pass Build Plan, and empty templates for the Process Log, Knowledge Base, Planning Questions, and this handoff.

## 4. What is not built yet

Everything in the Build Plan from Slice 1 onward. The Spring Boot backend, the React frontend, the auth layer, the posture metrics ingestion, the posture and trend analytics, the compliance mapping, the asset risk heatmap, the board-ready report generator, and the dashboard polish are all pending.

The open design work that needs to happen before some of these slices can be scoped is documented in `Suite - To Be Scoped.md` at the suite root. GaugeIt is also the last app in the build order, because it depends on the upstream apps existing to produce data.

## 5. Standing rules (never bend)

These are durable constraints. They are recorded in detail in `GaugeIt - Knowledge Base.md` section 0. The short version:

- No comments in source code (.java, .tsx, .ts, .jsx, .css). Config files keep comments.
- Honesty about status. Never claim incomplete work as done.
- Package root: `io.muzoo.ssc.gaugeit`.
- Three test gates before sign-off: `mvn test`, ESLint and build, HTTP-level test script for auth or state-changing endpoints.
- Verify compiled CSS after Tailwind changes. Verify in browser before cleaning artifacts.
- All GitHub Actions pinned to full commit SHAs. Trivy installed as a CLI binary, not via the compromised action.

## 6. First message to send in a new session

Paste this:

> I am working on GaugeIt, the understanding layer of a four-app cybersecurity suite. Read `HANDOFF.md`, `Master Prompt.md`, and `GaugeIt - Product Spec.md` in the workspace's Project Info and Rules to Follow folders. Also read `Suite - Master Spec.md` and `Suite - To Be Scoped.md` at the suite root for the locked vision and the open design work. The project lives in `GaugeIt/`. Only the scaffolding (Slice 0) is in place. No application code exists yet. Confirm you understand the standing rules (no comments in source, three test gates before sign-off, verify compiled CSS after Tailwind changes, verify in browser before cleaning, package root io.muzoo.ssc.gaugeit), then tell me what you want to work on.

---

*End of handoff. Context is clean for a new session.*
