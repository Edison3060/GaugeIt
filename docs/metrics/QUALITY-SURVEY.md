# JR-096 quality and comparability inventory

2026-11-23. GaugeIt Phase 05 baseline `9f0e1ac1` provides tenant preview with source cutoff and a nullable affected rate. The React import view renders the cutoff and an unavailable rate. Node synthetic reference classifies freshness by cutoff and returns unavailable when there is no eligible source. Its 20-case focused suite passed under Node 24.22.3. A series comparator, expected coverage and a producer quality contract are absent. PatchIt main `9b492fb2` still contains planning and no exporter.

GaugeIt owns the presentation and comparison gates. PatchIt and GaugeIt reporting owners must approve the coverage manifest, expected windows, source/version identity, methodology, denominator and clock policy. Security/privacy owners must establish whether cohort size and missing-source detail can be disclosed. Treat known zero, absent evidence, partial scope and stale cutoff as distinct.
