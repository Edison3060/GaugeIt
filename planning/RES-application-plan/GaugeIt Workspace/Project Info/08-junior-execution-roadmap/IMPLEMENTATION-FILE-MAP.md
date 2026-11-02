# GaugeIt ownership and proposed source file map

These are **proposed future paths** relative to `GaugeIt Workspace/GaugeIt`. The present committed app directory has only README, Compose and Caddy. A roadmap file is not proof any listed Java/React module exists. Expand `...` to `backend/src/main/java/io/muzoo/ssc/gaugeit`.

| Proposed path | Sole owner / responsibility | Phase |
|---|---|---|
| `backend/pom.xml`, `.../GaugeItApplication.java` | Boot/bootstrap/health | 02 |
| `backend/src/main/resources/db/migration` | Tenant, immutable snapshots, reviewed controls, report schema | 02 |
| `.../security/TenantGuard.java`, `.../web/AuthController.java` | Auth, tenant, CSRF, roles | 03 |
| `.../ingest/PatchItMetricsParser.java`, `.../service/SnapshotImportService.java` | Versioned producer parse, source snapshot journal and idempotency | 04 |
| `.../service/PeriodValidator.java` | Reporting period, cutoff and overlap policy | 04 |
| `.../service/DenominatorService.java` | Count populations and zero-denominator semantics | 05 |
| `.../service/MetricCalculationService.java` | MTTR method and safe calculations | 05 |
| `.../service/DataQualityService.java`, `.../service/FreshnessService.java` | Missing/partial/stale warnings | 05–06 |
| `.../service/TrendService.java`, `.../service/TrendComparisonService.java` | Window comparison and series | 06 |
| `.../service/AssetRiskService.java` | Aggregate asset exposure, no rescore of finding | 07 |
| `.../service/MappingService.java`, `.../service/ControlEvidenceService.java` | Reviewed candidate control mappings with caveats | 08 |
| `frontend/src/pages/Dashboard.tsx`, `AssetRisk.tsx`, `Controls.tsx` | Accessible risk and control views | 07–09 |
| `frontend/src/components/TrendChart.tsx`, `RiskHeatmap.tsx` | Charts + accessible tables, never authoritative formulas | 06–09 |
| `.../service/ReportNarrativeService.java`, `.../report/ExecutiveReportTemplate.java` | Reviewable board narrative and report | 10 |
| `.../web/ReportController.java`, `.../service/ReportApprovalService.java` | Report version, approved export, access and audit | 10 |
| `contracts/posture-metrics.schema.json` | **PatchIt-owned upstream contract**, copied as frozen consumer fixture | 04, 12 |

**Flow:** user-selected offline file → authorization/size/schema validator → PatchItMetricsParser → immutable snapshot journal/PeriodValidator → reviewed aggregation/query services → client read-only charts/control views → approved report export. No cross-database read, no client-local compliance judgment, no unknown-version fallback.
