# GaugeIt: Product Specification (v1, first pass)

> **2026-11-02 REBASELINE — first-pass spec, no GaugeIt application code.** The [suite research](../../Suite%20-%20Research%20Refresh%202026-11-02.md), [handoff contract](../../Suite%20-%20Handoff%20Contracts%20and%20Evidence.md) and [roadmap](../../Suite%20-%20Modernization%20Roadmap.md) govern status and data-contract scoping. Posture-metrics JSON is not defined; dashboards, heatmaps and compliance mappings are not implemented. Tech stack remains candidate, not locked.

> **Status:** First-pass scoping. Not locked. This document carries the product direction derived from `Suite - Master Spec.md` (sections 9 and 12). It is the starting point for review. Everything in it is open to change until the user signs off, slice by slice, during the build.
> **What this is:** The product spec for GaugeIt, the understanding layer of the suite. It holds who GaugeIt is for, what it does, what it refuses to do, and the high-level feature shape.
> **Last updated:** 2026-07-26.

---

## 1. Product summary

GaugeIt is the understanding layer of a four-app cybersecurity suite. It sits last in a one-way pipeline:

```
PLogIt (capture)  ->  JudgeIt (judge)  ->  PatchIt (fix)  ->  GaugeIt (understand)
```

Executives do not want to see raw markdown logs or individual patching tickets. They need a 10,000-foot view that translates technical vulnerabilities into business risk, compliance posture, and trends over time.

GaugeIt ingests the aggregated posture metrics from PatchIt and renders them as risk heatmaps, compliance mappings, and board-ready reports. It is the end of the line. It does not export a JSON file to a downstream app, because there is no downstream app.

The job of GaugeIt is understanding, not touching operational data and not scoring, fixing, or capturing anything. The aggregated metrics come in from PatchIt. The board-ready view goes out to humans.

### Design principles (inherited from the suite)

1. **Understand, do not touch operational data.** GaugeIt only reads aggregated metrics. It does not query individual tickets.
2. **The view is trended, not instantaneous.** Leadership's question is never what did we find. It is whether we are getting safer, and where the biggest risk is. That question needs aggregated, trended, compliance-framed data.
3. **The technical weeds are stripped out.** They already live in PatchIt and JudgeIt. The board view carries business impact and mitigation return on investment.
4. **The end of the line.** GaugeIt produces reports and dashboards for humans. It does not export a JSON file to a downstream app.

---

## 2. Locked decisions (from the suite master spec)

These come straight from `Suite - Master Spec.md` and are not reopened here.

| # | Decision | Choice |
|---|---|---|
| S1 | Primary entity | The **risk posture** snapshot, derived from imported aggregated metrics. |
| S2 | Primary verb | **Understand.** Translate aggregated metrics into heatmaps, compliance mappings, and board-ready reports. |
| S3 | Place in the pipeline | Last. Ingests from PatchIt. Nothing follows it. |
| S4 | What it produces | Reports and dashboards for humans. No JSON export to a downstream app, because there is no downstream app. |
| S5 | What it refuses | Touching operational data (it only reads aggregated metrics). Scoring, fixing, or capturing anything. |
| S6 | Architecture | Shared-nothing. Own database. Connects to PatchIt only through the JSON handoff file. |

---

## 3. Tech stack (baseline, not locked)

The baseline is that GaugeIt matches PLogIt for consistency across the suite. This makes it easy for one developer to move across the four codebases. Any divergence is a deliberate later decision, recorded in `Suite - To Be Scoped.md` section 6.

GaugeIt is the one app where a divergence is most likely, because its frontend is visualization-heavy (risk heatmaps, trend charts, compliance matrices). A charting library on the frontend is a candidate divergence. That decision is made at GaugeIt's scoping, not now.

| Layer | Choice |
|---|---|
| Backend | Spring Boot 3.5.16, Java 21, Maven |
| Persistence | Spring Data JPA, Hibernate with `ddl-auto: validate`, PostgreSQL 16, Flyway |
| Security | Spring Security, session cookies (httpOnly, Secure, SameSite), CSRF token, BCrypt |
| Frontend | React 18, Vite 6, TypeScript, Tailwind CSS 3.4. A charting library is a candidate divergence to be scoped. |
| CI/CD | GitHub Actions with Semgrep and Trivy, both blocking |
| Deploy | Self-hosted VPS with SSL and a domain (reverse proxy is the deployer's choice) |

**Package root:** `io.muzoo.ssc.gaugeit`. This keeps the `io.muzoo.ssc` prefix that PLogIt uses.

---

## 4. Core features (high-level, from the master spec)

These are the feature areas the suite master spec section 9 calls out. The detailed behavior of each is part of the scoping work that happens slice by slice.

### 4.1 Posture and trend analytics

Visualizations of mean-time-to-remediate and risk posture over time, for example comparing one quarter to the next. Leadership sees whether the program is getting better or worse. The chart types and the trend model are open and need scoping.

### 4.2 Compliance mapping

Map open vulnerabilities to regulatory frameworks, and flag when a current finding violates SOC 2, ISO 27001, or PCI DSS. This is the view the compliance officer lives in. The framework mapping model is open and needs scoping.

### 4.3 Asset risk heatmap

Group vulnerabilities by target to expose whether one legacy server or IP range is the root cause of the most critical issues. The heatmap shape and the grouping rules are open and need scoping.

### 4.4 Board-ready reporting

Generate high-level executive summaries focused on business impact and mitigation return on investment. The technical weeds are stripped out, because they already live in PatchIt and JudgeIt. The report format and sections are open and need scoping.

---

## 5. The handoff contract

GaugeIt owns one handoff contract. It is detailed in `Suite - To Be Scoped.md`.

### 5.1 Ingests from PatchIt: `posture-metrics.json`

- **Producer:** PatchIt (not built).
- **Consumer:** GaugeIt.
- **Status:** not designed. The aggregation shape GaugeIt needs to render heatmaps and trend charts is open. It contains counts of tickets closed, mean-time-to-remediate, assets still vulnerable, SLA breach counts, and severity breakdowns over a period. This schema is designed when PatchIt is scoped, because PatchIt is the producer.

### 5.2 What GaugeIt produces

GaugeIt is the end of the line. It produces reports and dashboards for humans. It does not export a JSON file to a downstream app, because there is no downstream app.

---

## 6. Why GaugeIt is a real product, not a reskin

Leadership's question is never what did we find. It is whether we are getting safer, and where the biggest risk is. That question needs aggregated, trended, compliance-framed data, which is a different shape from anything the upstream apps produce.

The primary entity changes from the remediation ticket (operational, asset-bound, lifecycle-shaped) to the risk posture snapshot (aggregated, trended, business-framed). The user changes from the engineer (fixing in the trenches) to the executive (understanding from the top). The output changes from operational metrics (rolled up from tickets) to board-ready reports and dashboards (translated into business risk and compliance posture).

That is why GaugeIt is a separate app and not a feature inside PatchIt. If GaugeIt's leadership view lived inside PatchIt, the clean fix-do-not-strategize principle would collapse.

---

## 7. What GaugeIt deliberately does not do

- **It does not touch operational data.** It only reads aggregated metrics.
- **It does not score, fix, or capture anything.** Those belong to JudgeIt, PatchIt, and PLogIt respectively.

These boundaries are the product. If GaugeIt started reaching into operational data or scoring findings, the clean separation would collapse and the suite would turn back into a monolith.

---

## 8. Open scoping items

Everything that is not yet decided lives in `Suite - To Be Scoped.md`. For GaugeIt specifically, the open items are:

- The posture snapshot data model (whether GaugeIt persists its own state or is purely a read layer over imported metrics).
- The compliance framework mapping model (how an open vulnerability maps to SOC 2, ISO 27001, or PCI DSS).
- The trend model (how posture snapshots accumulate over time for quarter-over-quarter comparison).
- The API contract (ingestion endpoint for `posture-metrics.json`, the heatmap and trend read endpoints, the compliance mapping endpoints, the board-ready report endpoint).
- The charting library decision (a candidate divergence from the PLogIt stack, because of the visualization-heavy frontend).
- The board-ready report format and sections.
- The UUID golden thread convention (how the asset and finding IDs are preserved so trends can be traced back).

Each of these is scoped and signed off during the build, slice by slice, and the decision moves into this spec as a locked item.

---

## 9. Deferred or out of scope (v1)

- Automated ingestion scheduling. Ingestion is a manual file import for v1.
- Live network sync with PatchIt. The file handoff is the baseline.
- Backward status updates to PatchIt. The flow is strictly one-way.
- Real-time dashboard updates. The posture refreshes on each import, not live.

---

*End of first-pass Product Spec. This is the starting point for review, not a locked document. Each section is refined and locked during the build.*


## 2026-11-02 research-derived requirements (proposed; not locked)
- Make snapshot ingestion idempotent; record UTC reporting window, ingest timestamp, source cutoff, denominator, exclusions and source provenance. Reject accidental overlap/double-counting.
- Differentiate CVSS severity from true asset exposure, exploitation likelihood and business impact. Display data freshness and the method used for MTTR and trend calculations.
- Compliance framework mapping must be reviewed and traceable; a vulnerability-to-control hint is **not** evidence of full compliance or certification. Mark controls as candidate/reviewed/validated and note missing control evidence.
- Dashboard data is periodic, not live; no direct read of PatchIt databases or tickets. Charts must show axes, units, accessible summaries and tenant isolation.
- Choose charting and React/Vite versions at the implementation gate and test real input data plus empty/stale snapshots.
