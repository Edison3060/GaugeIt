# GaugeIt - Build Plan (Slice Roadmap, first pass)

> **2026-11-02 STATUS:** Slice 0 scaffolding only; Slices 1–10 pending. Before import/analytics, approve period/denominator definitions, duplicate detection, data freshness, the producer-owned posture metrics schema and non-attestation compliance messaging. Read [roadmap](../../Suite%20-%20Modernization%20Roadmap.md).

> **Purpose:** The slice-by-slice roadmap for building GaugeIt. The slices are first-pass and are refined as the open items in `Suite - To Be Scoped.md` are scoped and signed off.
> **Status legend:** done / in progress / pending / deferred. All slices are pending, because no application code exists yet.
> **Related:** [`GaugeIt - Product Spec.md`](./GaugeIt%20-%20Product%20Spec.md) (the bible), [`GaugeIt - Process Log.md`](./GaugeIt%20-%20Process%20Log.md) (per-slice decisions).

---

## At-a-glance

| # | Slice | Status | Depends on |
|---|-------|--------|------------|
| 0 | Repo scaffolding | done | - |
| 1 | Spring Boot skeleton + Flyway baseline | pending | 0 |
| 2 | React + Vite skeleton + theme tokens | pending | 0 |
| 3 | Auth (Spring Security) | pending | 1, 2 |
| 4 | Posture metrics ingestion | pending | 3 |
| 5 | Posture and trend analytics | pending | 4 |
| 6 | Compliance mapping (SOC 2, ISO 27001, PCI DSS) | pending | 4 |
| 7 | Asset risk heatmap | pending | 4 |
| 8 | Board-ready report generator | pending | 5, 6 |
| 9 | Dashboard polish and charting library | pending | 5, 6, 7 |
| 10 | Deploy + server hardening | pending | 9 |

**Likely deferred (honesty, not commitment):** live ingestion scheduling, live network sync with PatchIt, backward status updates to PatchIt, real-time dashboard updates.

The slice numbers mirror PLogIt's structure where it makes sense. GaugeIt is shorter than JudgeIt and PatchIt because it has no export contract to design and no operational lifecycle to build. The actual scope of each slice is decided when that slice is started, because the open items in `Suite - To Be Scoped.md` shape the data model and the API contracts.

Note that GaugeIt comes last in the build order. It depends on the upstream apps existing to produce data, so it naturally ships after PatchIt.

---

## Slice 0: Repo scaffolding (done)

**Scope:** The repo skeleton, with no application code.

**Files:**
- `.gitignore`, `.gitattributes`, `.editorconfig`
- `.env.example` (documented placeholders, no real secrets)
- `docker-compose.yml` (dev, profile trick so a bare `docker compose up` only starts Postgres)
- `docker-compose.prod.yml` (prod, loopback ports, optional Caddy)
- `Caddyfile` (reverse proxy and auto-TLS template)
- `.github/workflows/ci.yml` (Semgrep and Trivy blocking, file-existence guards, SHA-pinned actions)
- `README.md` (product-facing)
- Empty `backend/` and `frontend/` dirs (`.gitkeep`)

**Done:** The scaffolding is in place. CI is green from day one (the backend and frontend jobs skip cleanly until their code exists, and the scanners run immediately).

---

## Slice 1: Spring Boot skeleton + Flyway baseline (pending)

**Scope:** Spring Boot boots, connects to Postgres, Flyway runs migrations, and `/api/health` works.

**What gets built:**
- `pom.xml` (Spring Boot 3.5.16, JPA, Security, Flyway, Validation, Lombok)
- `application.yml` and dev and prod profiles
- The main application class at `io.muzoo.ssc.gaugeit`
- A `HealthController` (`/api/health`)
- A temporary `SecurityConfig` (only `/api/health` public)
- An empty Flyway migration directory (the schema arrives when the posture snapshot data model is scoped)
- A multi-stage `Dockerfile` (non-root runtime user)
- A context-load test

**Pattern to name:** Repository (DIP), once entities exist.

**Depends on scoping:** none for this slice. The skeleton proves the pipeline works before any data model is decided.

---

## Slice 2: React + Vite skeleton + theme tokens (pending)

**Scope:** The frontend boots, the theme system is in place, and it is wired to nothing yet.

**What gets built:**
- `package.json` (React 18, Vite 6, TypeScript, Tailwind 3.4, ESLint 9 flat config, TanStack Query, react-router-dom)
- The Vite, TypeScript, Tailwind, PostCSS, and ESLint config files
- `index.html`
- A theme system via CSS variables (light and dark, matching the suite's visual consistency with PLogIt)
- An `AppShell` layout with a theme toggle
- A Login placeholder page
- An API client wrapper (apiFetch with `credentials: include`)
- A Vite proxy that puts `/api` on the same origin as the SPA in development
- A multi-stage `Dockerfile` (build on Node, serve on Nginx as a non-root user)
- An `nginx.conf` for the in-container SPA static server

**Depends on scoping:** none for this slice. The charting library decision (a candidate divergence from the PLogIt stack) is made at scoping, not now.

---

## Slice 3: Auth (Spring Security) (pending)

**Scope:** Real auth end-to-end. Register, login, logout, `/api/auth/me`. Session cookies (httpOnly, Secure, SameSite), BCrypt, CSRF token wired for the SPA.

**Depends on scoping:** the user and role model for GaugeIt. Leadership is the primary audience, but a compliance officer and an executive may have different views. The role split is an open item.

---

## Slice 4: Posture metrics ingestion (pending)

**Scope:** An ingestion endpoint that accepts a `posture-metrics.json` from PatchIt and stores the aggregated snapshot.

**Depends on scoping:** the `posture-metrics.json` schema (section 2.3 of `Suite - To Be Scoped.md`), and whether GaugeIt persists its own state or is purely a read layer.

---

## Slice 5: Posture and trend analytics (pending)

**Scope:** Visualizations of mean-time-to-remediate and risk posture over time, for example comparing one quarter to the next.

**Depends on scoping:** the chart types and the trend model.

---

## Slice 6: Compliance mapping (pending)

**Scope:** Map open vulnerabilities to regulatory frameworks (SOC 2, ISO 27001, PCI DSS), and flag when a current finding violates a framework.

**Depends on scoping:** the framework mapping model.

---

## Slice 7: Asset risk heatmap (pending)

**Scope:** Group vulnerabilities by target to expose whether one legacy server or IP range is the root cause of the most critical issues.

**Depends on scoping:** the heatmap shape and the grouping rules.

---

## Slice 8: Board-ready report generator (pending)

**Scope:** High-level executive summaries focused on business impact and mitigation return on investment.

**Depends on scoping:** the report format and sections.

---

## Slice 9: Dashboard polish and charting library (pending)

**Scope:** The visualization-heavy frontend takes shape. The charting library decision (a candidate divergence from the PLogIt stack) lands here.

**Depends on scoping:** the charting library.

---

## Slice 10: Deploy + server hardening (pending)

**Scope:** Deploy GaugeIt to a server with SSL and a domain. The deploy is environment-specific and is done by whoever hosts the project. This slice covers the documentation and the production Compose verification, not the actual server provisioning.

**Depends on:** Slice 9.

---

*End of first-pass Build Plan. The slices are a starting point, not a commitment. Each slice is scoped in detail when it is started.*


## 2026 readiness gates and first work package
1. Wait for actual PatchIt exported snapshot fixture; the draft conceptual schema does not suffice.
2. Approve data freshness, reporting periods, double-counting controls, denominators and snapshot persistence.
3. Specify evidence-based compliance mappings with reviewed/unreviewed state; never claim audit certification from dashboard alone.
4. Test accessible charts, tenant isolation, schema validation, provenance and stale data. No app code exists currently.
