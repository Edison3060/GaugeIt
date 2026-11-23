# JR-081 Population and denominator inventory

2026-11-23. GaugeIt backend owns the projection. PatchIt owns the upstream definition and export. Builder Lead reviewed Phase 04 at `5a28368c454b3ec5921d16a33fe5e0be4e9f3271`.

- The current Java v0 parser, `MetricValue`, SQL V1–V4, repository and import review carry asset counts and an immutable UTC interval/cutoff. The v0 field `eligibleAssets` already excludes `excludedAssets`. The synthetic Q1 fixture establishes 3/10 = 30% with 2 separately excluded.
- Source scope boundaries, pre-exclusion eligibility, counted ticket populations and denominator revision are not supplied by v0. A v0 exclusion count cannot establish the source inventory size or coverage.
- The Phase 05 paths `MetricDefinition` and `DenominatorService` do not exist at the baseline. The Node reference and Java projection already return an unavailable percentage at zero eligible assets.
- PatchIt main tree `9b492fb2783cdfd3ee37968b3c7a585e2b6c5624` contains planning, without an exporter or genuine sample. The suite handoff and GaugeIt product specification give proposed fields and assign producer ownership.

Preserve the v0 interpretation. PatchIt and GaugeIt reporting owners must sign a version, scope, distinctness, exclusions, denominator revision, ticket populations, window and cutoff. Security and privacy owners must approve tenant access, cohort disclosure and retention before customer use. Phase 04 acceptance remains open.
