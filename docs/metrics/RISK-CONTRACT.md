# JR-092 risk counts and severity fixture

`gaugeit.risk.fixture.1` is a bounded one-way synthetic offline JSON object. GaugeIt owns its review result and PatchIt must approve any real export. All keys are explicit. The shape rejects unknown keys, duplicate keys and trailing data. A trusted local caller supplies the tenant UUID. Report period `[periodStartUtc, periodEndUtc)` and `sourceCutoffUtc` are canonical UTC whole seconds, with cutoff at or after period end.

| Field | Type and interpretation |
|---|---|
| schemaVersion, synthetic, tenantId | Fixed version, literal true and exact locally supplied UUID |
| periodStartUtc, periodEndUtc, sourceCutoffUtc | Non-null timestamps on the review output |
| severityMethod | Fixed fixture label CVSS:4.0/CVSS-B. Scores and vectors are outside this fixture. Label agreement with real scores remains upstream evidence. |
| tickets | Array of unique synthetic id, state OPEN or RESOLVED, and explicit boolean reopened, breached and accepted. State is at cutoff for the scoped fixture population. The three flags denote membership in distinct source-assessed cohorts for the window and can overlap. |
| findings | Array per ticket of unique id within the entire fixture and nullable severity. Allowed labels NONE, LOW, MEDIUM, HIGH and CRITICAL. Null is unscored, separate from NONE. |
| result | Distinct ticket totals and five ticket counts. Explicit finding total, scored total, excluded unscored total and all severity buckets. Provenance contains local tenant, UTC window, cutoff and exact fixture SHA-256. |

Use three tickets and four findings. One ticket links two findings. Reconcile 2 open plus 1 resolved to 3 tickets. Reopened, breached and accepted are each 1. Score 3 findings as 1 medium, 1 high and 1 critical. Show 1 unscored explicitly. The accepted cohort stays in state counts. No business exposure, risk grade, certification, percentages or producer claims follow from the fixture. Unknown labels, repeated IDs, incompatible method, wrong tenant and invalid times reject the review.

FIRST CVSS 4.0 section 6, checked 2026-11-23. https://www.first.org/cvss/v4.0/specification-document
