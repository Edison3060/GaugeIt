# Provisional period validation

Applies only to GaugeIt's internal `gaugeit.patchit.provisional.0` adapter and the `PatchIt-mock` namespace. Tenant is the server-provisioned GaugeIt UUID and the source JSON must match its provisioned alias. Counts are integer asset counts under `distinct-eligible-assets-v0`; excluded assets are outside the denominator and zero eligible yields no percentage.

| Field | Type and owner | Rule |
|---|---|---|
| Reporting start and end | Required source UTC instants, whole seconds | Half-open [start, end), with start before end. Adjacent windows are disjoint. |
| Source cutoff | Required source UTC instant, whole seconds | At least the period end for a complete window. Cutoff regression across periods is invalid in either import order. Equal cutoffs are allowed. |
| Producer report generation time | Nullable, producer-owned | Unavailable in v0. Do not substitute cutoff, period end or ingest time. |
| Ingestion time | Required on read, database-owned instant | Audit time only. Never sort periods by ingestion time for chronology. |

Under the tenant transaction lock, reject same-source overlap as `OVERLAPPING_WINDOW`, incomplete cutoff as `INCOMPLETE_CUTOFF`, and a cutoff inversion between complete periods as `CUTOFF_REGRESSION`. A rejected new identity writes neither a snapshot nor an attempt. Replay or changed bytes under an existing identity still follows the immutable journal outcomes. Chronology is a bounded internal repository query in increasing period-start order, tenant and source scoped, omitting earlier partial rows. No cross-period total or trend is inferred.

Known synthetic examples are Q1 [January 1, April 1), cutoff April 2, 3/10 and 2 excluded, and Q2 [April 1, July 1), cutoff July 2, 6/20 and 4 excluded (2026 UTC). Producer evidence and policy approval remain pending.
