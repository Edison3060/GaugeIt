# JR-086 MTTR and SLA inventory

2026-11-23. Builder Lead reviewed GaugeIt backend and V1–V4 on the Phase 05 stack inherited from `5a28368c`. Backend reporting owns projections. PatchIt owns clock, population and exporter definitions.

The v0 parser, immutable snapshot rows and HTTP review carry only asset population facts. The reference fixtures and suite handoff describe desired remediation measures, with no authoritative duration sum, resolved-ticket cohort, SLA-assessed cohort, verified-resolution clock, reopened-ticket treatment or calendar in the currently accepted synthetic payload. The planned service and method registry do not exist yet. PatchIt main tree `9b492fb2` contains only planning for these exports.

Producer and reporting owners must choose and verify clock start, final stop, reopened handling, calendar/pause policy, window membership, cutoff, SLA assessed and breached counts, accepted-risk exclusions, units, and a version change policy. Security and privacy owners must approve disclosure and production tenant handling separately. Asset counts cannot fill any missing ticket measure.
