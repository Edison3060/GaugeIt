# Provisional synthetic import review

The endpoint `POST /api/v1/tenants/{tenantId}/imports` is available only in the isolated `synthetic-import` Spring profile with explicit enablement and a single server-configured local tenant UUID and source alias. The caller needs an active CISO tenant membership and normal session CSRF protection. The JSON body contains one offline fixture file and is capped at 8192 original bytes using a bounded stream read. The API does not accept forged tenant routing, real producer schema, or raw evidence. There is no file storage, batch import, or public chronology endpoint.

| Outcome | HTTP | Accepted / skipped / invalid | Detail |
|---|---:|---:|---|
| Imported | 200 | 1 / 0 / 0 | Immutable persisted provenance, UTC period/cutoff and ingest time, asset counts and exclusions |
| Duplicate | 200 | 0 / 1 / 0 | Bounded warning. No metric fields. |
| Conflict | 409 | 0 / 0 / 1 | Bounded warning. No metric fields. |
| Invalid | 400 or 413 | 0 / 0 / 1 | Bounded warning for size, parsing, missing values or coverage. No metric fields. |

Accepted details carry original-byte SHA-256, v0 schema, source, producer revision and population method. Eligible, affected and excluded are integer assets; zero eligible has no derived percentage. The producer report timestamp is nullable and stays null until producer evidence exists. Display the source cutoff and an explicit unassessed freshness state without a green status or invented age threshold. Counts from invalid, conflict and duplicate attempts are absent. There is no portfolio or compliance interpretation. The review is a point-in-time response; accepted snapshot data and the valid-attempt journal are immutable. Invalid attempts do not persist.

The Q1 example is 3 affected of 10 eligible, 2 excluded, [2026-01-01, 2026-04-01) with 2026-04-02 cutoff. Authentic producer bytes, final upload permissions, equivalent independent browser/HTTPS evidence, approved thresholds, retention and privacy remain subject to review.
