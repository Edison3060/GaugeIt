# Result

An executive security posture and compliance governance web application for CISOs and security leadership. It ingests closed-period monthly posture snapshots from **Resolve**, tracks exposed assets, open findings by severity, verified remediation throughput, and SLA breaches, maps evidence to **NIST CSF 2.0** and **ISO 27001** controls, and exports board-ready HTML executive briefs.

Result is stage 4 of the **RES Suite**, a four-application security operations suite:

```mermaid
flowchart LR
    A["1. Research (Pentest Logging)\ncapture activity\n+ evidence pack"] -->|"JSON export"| B["2. Rescore (Audit & Triage)\nCVSS v4.0, findings,\nPDF reports"]
    B -->|"rescore-remediation/1"| C["3. Resolve (Remediation)\nassets, tickets, SLAs,\nretest verification"]
    C -->|"resolve-posture-export/0"| D["4. Result (Executive Posture)\nKPIs, compliance controls,\nboard briefs"]
```

- **Live suite**: [Research](https://research.weilong.dev) | [Rescore](https://rescore.weilong.dev) | [Resolve](https://resolve.weilong.dev) | [Result](https://result.weilong.dev)

Result never alters raw remediation data: every KPI, percentage, and control mapping is derived deterministically from immutable, SHA-256-verified snapshots with explicit eligible denominators and documented scope limitations.

<p align="center">
  <img src=".github/assets/login.png" width="900" alt="Result sign-in page with email authentication and light/dark theme toggle" />
</p>

## What it does

### 1. Executive security posture dashboard

CISOs upload `resolve-posture-export/0` JSON snapshots exported from **Resolve**. Result validates the schema, cutoff timestamps, and counts, detects duplicate or conflicting snapshot IDs, and updates the executive dashboard with exposed asset ratio, open ticket counts, verified closures, risk-accepted exceptions, SLA breaches, and a severity breakdown (`CRITICAL`, `HIGH`, `MEDIUM`, `LOW`, `INFO`).

<p align="center">
  <img src=".github/assets/dashboard.png" width="900" alt="Result Executive Security Posture dashboard showing exposed assets (12/48), open tickets, verified resolved count, SLA breaches, and open findings by severity" />
</p>

### 2. Governance and compliance framework mappings

Leadership maps ingested posture snapshots to compliance controls (such as **NIST CSF 2.0 `ID.RA-01`** and **ISO 27001:2022 `A.8.8`**) with explicit scope/limitation statements and human review sign-off (`REVIEWED`). Every mapping stays bound to its immutable snapshot digest for auditability.

<p align="center">
  <img src=".github/assets/controls.png" width="900" alt="Result Compliance Governance section showing NIST-CSF 2.0 and ISO-27001 2022 control mappings with review badges and snapshot digests" />
</p>

### 3. Board-ready executive brief

With one click, Result generates a self-contained **Executive Security Posture Brief** HTML deliverable summarizing the reporting period, snapshot provenance, exposed asset rate, open ticket volume, verified closures, SLA breaches, risk acceptances, and reviewed control mappings, ready to share or print to PDF.

<p align="center">
  <img src=".github/assets/executive-brief.png" width="900" alt="Result Board-Ready Executive Security Posture Brief HTML report showing KPI tiles and snapshot provenance" />
</p>

## Architecture

Result separates its React and Vite SPA (`frontend/`) from its Spring Boot REST API (`backend/`) backed by PostgreSQL 16 and Flyway migrations, served under a single origin.

```mermaid
flowchart TD
    Browser["Browser\nReact SPA (Vite + Tailwind)"] -->|"same-origin HTTPS"| Proxy
    Proxy["Caddy (optional TLS profile) or host proxy\nautomatic HTTPS, SPA + /api routes"] --> Frontend["Frontend container\n(nginx, non-root)"]
    Proxy --> Backend["Backend (Spring Boot)\nSpring Security (session + CSRF)\nAnalyticsBudgetFilter, JDBC, Flyway"]
    Backend --> DB[("PostgreSQL 16")]
```

## Tech stack

| Area | Technology |
|---|---|
| Backend | Spring Boot 4.1.2, Java 21, Maven, Spring JDBC |
| Persistence | PostgreSQL 16, Flyway migrations |
| Security | Spring Security, `HttpOnly`/`Secure`/`SameSite=Lax` session cookies, CSRF header token, BCrypt, `AnalyticsBudgetFilter` rate and budget controls |
| Ingestion and reporting | Strict `resolve-posture-export/0` parser, deterministic denominator/MTTR math, standalone HTML Executive Brief generator |
| Frontend | React 19.3, Vite 8.3, TypeScript 5.9, Tailwind CSS 3.4 |
| Containers and TLS | Multi-stage non-root Docker images (digest-pinned), optional Caddy HTTPS profile |
| CI/CD | GitHub Actions with PostgreSQL tests, Vitest, Semgrep SAST, Trivy (FS + container image scans), SSH CD |

## Security

- **Multi-tenant CISO isolation**: Every snapshot import, dashboard query, control mapping, and executive brief export is enforced against the authenticated user's `tenant_id` and role via `TenantGuard`.
- **Rate and budget protection**: `AnalyticsBudgetFilter` throttles excessive analytics/API traffic (`429 Too Many Requests`) and caps request sizes to prevent resource exhaustion.
- **CSRF and browser defenses**: Synchronizer CSRF tokens (`X-CSRF-Token`) are required on all state-changing requests. Nginx serves strict CSP, `X-Frame-Options: DENY`, and `server_tokens off`.
- **Immutable import journal**: Every ingested Resolve snapshot records its SHA-256 digest and rejects conflicting payloads for the same `snapshotId` with `409 Conflict`.

## Running it locally

Docker and Docker Compose are the only prerequisites:

```bash
# 1. Configure environment variables
cp .env.example .env
# Edit .env and set POSTGRES_PASSWORD

# 2. Start PostgreSQL and the backend API
docker compose up --build
```

- Backend API: `http://127.0.0.1:8080`
- PostgreSQL: `127.0.0.1:15432`
- Frontend dev server: run `npm install && npm run dev` in `frontend/` (`http://localhost:5173`)

## Production HTTPS

Enable the opt-in Caddy `tls` profile in `.env` on your deployment host:

```dotenv
APP_ENABLE_TLS=true
APP_DOMAIN=result.example.com
ACME_EMAIL=admin@example.com
```

```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml --profile app --profile tls up -d --build
```

If an external host proxy handles TLS, keep `APP_ENABLE_TLS=false` and forward `/api/*` unchanged to the loopback backend port and all other routes to the frontend nginx container.

## Continuous integration

Every push runs Semgrep SAST, checksum-verified Trivy frontend dependency scans, ESLint/TypeScript/Vitest/Vite build, backend Maven verification with fail-closed and Compose validation, Trivy container image scans (on `main`), and SSH host-key pinned deployment on `main`.

## Project layout

| Path | Description |
|---|---|
| `backend/` | Spring Boot API, Resolve posture importer, executive dashboard/control/brief controllers, Flyway migrations, tests |
| `frontend/` | React 19 + Vite 8 + TypeScript + Tailwind CSS SPA |
| `docker-compose.yml` / `docker-compose.prod.yml` | Development and production Compose stacks |
| `Caddyfile` | Optional production HTTPS proxy and security headers |
| `.env.example` | Documented environment template |
| `.github/workflows/ci-cd.yml` | CI/CD pipeline (tests, Semgrep, Trivy, container scans, SSH CD) |
