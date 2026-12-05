# Framework report preview

`GET /api/v1/tenants/{tenantId}/framework-report` reads the existing
synthetic advisory catalog and mapping data. It requires both
`synthetic-compliance` and `gaugeit.synthetic.compliance.enabled=true`, the
designated fixture tenant, and a current server session for an active CISO
or REVIEWER membership. The endpoint uses the existing tenant request budget
and no-store policy. No request parameters or mutation endpoints are exposed.

| Field | Contract |
|---|---|
| dataStatus | Required fixed value `SYNTHETIC_ADVISORY` |
| controls | Nonempty array of exact `key` and `mappings` records for the illustrative catalog, ordered by framework, edition and control |
| key | Required case-sensitive `frameworkId`, `edition`, `controlId`. Unknown editions and aliases are not inferred |
| mappings | Required array, empty when that catalog control has no advisory mapping. Each item is a distinct mapped source snapshot and preserves its own population and period |
| reviewState and reviewedAtUtc | Candidate with null review time, or reviewed with UTC server time |
| evidence | Typed signal, direct evidence, exceptions and validation requirement from the sufficiency assessment |
| source | Immutable snapshot ID, namespace, schema version, revision, digest, UTC start, end, cutoff, timezone, method and original distinct-asset counts |

The server reads at most 33 result rows to detect overflow and returns an
unavailable response above 32. It never returns a partial list that could
hide a gap. Each control is displayed under its exact framework and
edition, with a text badge and an explicit missing-evidence message.
Counts are per source. The UI does not sum overlapping populations or
produce control-coverage percentages. The UI rejects unexpected fields,
unsupported statuses, duplicated keys and invalid source facts.

The illustrative catalog is incomplete. An unmapped reference shows
**No advisory mapping available**. An observed source remains historical
and the cutoff is displayed with its UTC period. Results convey neither
equivalence between standards nor certification. Review actor identifiers
and mutation metadata are excluded from this read model. Disabling the
preview prevents new reads and retains the original records.

Local checks use the GaugeIt Q1 fixture. The unsigned PatchIt Phase 08
draft `8914caf7` was rejected with `INVALID_FIELDS`. Its producer-owned
cutoff and counts are absent from the report. See [evidence sufficiency](EVIDENCE-SUFFICIENCY.md).
