# GaugeIt senior guardrails and data interpretation debug policy

**Ownership:** GaugeIt owns imported snapshot history, visualizations, reviewed framework mapping and board reports. PatchIt owns posture-metrics.json and its population calculations. GaugeIt does not own underlying tickets/findings or receive live DB access. Separate tenant DB and one-way offline JSON are fixed suite design constraints.

**No unsupported inference:** CVSS severity is not business risk; EPSS likelihood is not impact; a mapped vulnerability is not full ISO 27001/SOC 2/PCI DSS control validation. Neither a heatmap nor a generated executive report confers compliance certification.

| Symptom | First owner | Required handling |
|---|---|---|
| Twice-imported snapshot doubles counts | SnapshotImportService | Tenant/source+snapshotId dedupe and content conflict test |
| Quarterly trend has overlapping months | PeriodValidator/TrendService | Approved overlap policy and original window provenance |
| Empty denominator shown as zero risk | DenominatorService/DataQualityService | N/A plus excluded-population warning |
| New upload appears fresh but data old | FreshnessService | Source cutoff, not importAt, controls staleness |
| MTTR from different method compared | MetricCalculationService/TrendComparisonService | Block comparison or clearly annotate methodology mismatch |
| Heatmap shows sensitive host name | AssetRiskService/TenantGuard | Tenant access, permitted aliases, tiny cohort privacy |
| Dashboard claims ISO certified | MappingService/ReportNarrativeService | Replace with reviewed evidence status and limitations |
| PDF lacks metric denominator | ExecutiveReportTemplate | Required method and source provenance in output |
| Chart inaccessible on mobile | Chart/Table components | Keyboard and accessible value table, explicit axes |
| Scan passes but import insecure | ImportController and HTTP fixtures | Real BOLA/CSRF/upload/replay tests |

**Decision rules:** Never silently synthesize missing snapshots, invent a risk score weight, alter imported source totals, upgrade proposed mappings to validated, or convert a document proposal to a live-verified claim. Approve metric population and framework revisions before release; preserve historical mappings and snapshot hashes. Check authorized backup restore, CI pinning, Maven and frontend gates, browser accessibility and actual TLS health.

**Escalation packet:** `[BLOCKED JR-___] metric/window/mapping; source schema and version; tenant synthetic fixture; expected and actual count; suspected owner; impact on business claim; smallest safe fix; owner decision; rollback; next independent task`.
