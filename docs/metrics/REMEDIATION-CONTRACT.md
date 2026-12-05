# JR-087 Provisional MTTR and SLA methodology contract

GaugeIt owns this offline read-only fixture projection. PatchIt owns the upstream clock, eligible cohorts and exporter. Signed method, genuine producer sample and final data policy remain pending.

| Field | Type | Provisional interpretation |
|---|---|---|
| Schema and source | Exact `gaugeit.remediation.fixture.1` and `synthetic: true` | Independent offline fixture boundary. Existing PatchIt mock v0 import remains asset-only. |
| Tenant and period | Trusted local tenant UUID, UTC start/end/cutoff | Match the fixture to the provisioned UUID. Window is half-open and nonempty. Cutoff must cover the window. |
| MTTR method and SLA method | Nullable method revision ID for each aggregate | Both must reference the same registered synthetic reporting revision when both are supplied. Unknown or mixed revisions suppress both metrics. A missing revision suppresses its own metric. |
| MTTR numerator and denominator | Nullable nonnegative integer elapsed seconds and resolved tickets | Method `fixture-remediation-v1` uses original ticket open to final verified resolution, including reopened time and pauses as UTC wall-clock elapsed seconds. Count each finally verified ticket once if its final resolution is in the window and known at cutoff. Mean is total seconds divided by resolved tickets using DECIMAL128. |
| SLA numerator and denominator | Nullable nonnegative integer breaches and assessed tickets | Independently count tickets with deadlines in the window that are assessed at cutoff. A breach means final verification missed that deadline or is still absent at cutoff. Any production exceptions and accepted-risk exclusions require producer policy approval. Rate is breaches divided by assessed tickets times 100. |
| Output | Method version, nullable decimal value and reason per metric | `AVAILABLE`, `MISSING_METHOD`, `MISSING_MEASURE`, `NO_RESOLVED_TICKETS`, `NO_SLA_ASSESSED_TICKETS`, `UNKNOWN_METHOD` or `MIXED_METHODS`. Invalid numeric relationships fail before projection. |

Synthetic input with durations 2 h, 4 h and 6 h has total 43,200 seconds and 3 resolved tickets. The mean is 14,400 seconds (4 hours). With 1 breach over 4 assessed tickets, the rate is 25%. A positive ticket count and explicit zero elapsed seconds may yield a zero MTTR. A zero resolved count cannot produce a mean or carry positive elapsed seconds. A breach count cannot exceed its assessed count. Missing values never imply a healthy zero.

The adapter handles one bounded one-way JSON document and has no writes, ticket events, external endpoint or cross-snapshot aggregation. Real activation depends on approved start/stop, reopen and pause handling, source timezone/cutoff, precomputed-aggregate reconciliation, tenant access and privacy.
