# JR-091 risk counts and severity inventory

2026-11-23. Reviewed GaugeIt `9f0e1ac1` and PatchIt `9b492fb2`. `PostureSnapshot` and `PatchItMetricsParser` accept v0 synthetic distinct-asset counts. The valid fixture has three affected of ten eligible assets. `MetricCalculationService` projects separate remediation and SLA measures. Neither counts distinct ticket life-cycle states nor measures CVSS distributions. The phase source tree has no `PostureMetricsService` or `SeveritySummary`.

GaugeIt owns server-side posture reporting. PatchIt and GaugeIt reporting owners must sign the counting unit, ticket state versus events, finding identity, exclusions, cutoff, CVSS version and nomenclature and real fixture. Security and privacy owners must approve tenant access and disclosure. PatchIt main contains planning and no exporter. Keep business exposure and compliance independent of CVSS.
