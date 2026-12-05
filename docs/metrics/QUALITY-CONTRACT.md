# JR-097 series quality fixture

`gaugeit.quality.fixture.1` is a bounded, read-only synthetic JSON input. GaugeIt owns the review. A trusted local caller supplies the tenant UUID and a review plan with series ID, source ID, reporting windows and coverage partitions, method and population revision, explicit UTC review time, maximum latest cutoff age in seconds and minimum eligible distinct assets. Windows have increasing, adjacent boundaries and use UTC whole seconds and half-open intervals. These thresholds are fixture policy.

| Field | Type and interpretation |
|---|---|
| schemaVersion, synthetic, tenantId, seriesId | Fixed version, literal true and exact tenant/series match to local inputs |
| observations | Array keyed by exact, unique expected window. Missing expected windows become explicit review points. Unplanned and repeated windows are errors. |
| Each observation | start and end UTC, source cutoff at or after end, source ID, nullable method and population IDs, nullable eligible and affected distinct assets, nullable covered partition IDs |
| Coverage | Null or empty yields missing coverage. A proper subset yields partial coverage. Unknown or repeated partition IDs reject the file. |
| Measures | Nonnegative integers within JavaScript safe range, affected at most eligible if both known. Unknown eligible size and values below the threshold suppress the displayed count. Unknown affected count also suppresses it. |
| Review points | Window, nullable cutoff and source age, expected and nullable covered partition count, nullable affected/eligible distinct assets, reason codes and caveat text. Only the latest expected point is classified stale against the caller's review clock. Future cutoff is unavailable. |
| Comparison | Available when at least two planned points all have usable evidence, same trusted source and method/population revisions, and nondecreasing cutoffs. An inverted cutoff makes the affected pair unavailable. No ratio or health score is synthesized. |

Review time 2026-07-05T00:00:00Z and latest cutoff 2026-07-01T00:00:00Z give 345600 seconds. With a 172800-second threshold and one covered partition out of two, the latest measure is null with STALE and PARTIAL_COVERAGE caveats. The earlier valid historical point remains usable on its own. An asserted raw zero for zero known coverage stays unavailable. A complete, compatible, sufficiently sized observation may return a measured zero.

PatchIt and GaugeIt reporting owners must sign actual input, cutoff/freshness rules, coverage scope and denominators. Security and privacy owners must approve how to expose coverage and cohort sizes. This review needs no database mutation, operational API or compliance claim.
