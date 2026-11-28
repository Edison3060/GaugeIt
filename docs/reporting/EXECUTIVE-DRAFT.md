# Executive report draft preview

GET `/api/v1/tenants/{tenantId}/executive-report-draft` reads the local
synthetic posture source. It requires the default-off synthetic preview
property and live CISO or REVIEWER membership for the path tenant. Supply
exactly one `year` (UTC calendar year 1–9998) and one `quarter` (1–4).
Unknown, duplicate, or malformed parameters give HTTP 400. The tenant
comes from the authenticated session. Responses use the existing read
budget and no-store policy.

| Section | Fields and meaning |
|---|---|
| Reporting interval | Tenant UUID, integer year and quarter, UTC start inclusive and end exclusive. |
| Draft provenance | DRAFT state, template revision 1, and null reviewer. The template revision identifies the layout and rules. This request creates no saved report revision or review decision. |
| Source | Nullable for an unavailable window. An observed snapshot supplies its ID, synthetic source namespace, schema version, producer revision, raw-byte SHA-256, UTC period, cutoff and database import time. |
| Coverage | Nullable for an unavailable window. Distinct affected, eligible and excluded asset counts, method ID and server percentage. Exclusions are outside the denominator. |
| Ticket methodology | Nullable when the schema does not provide ticket fields. Includes evaluation method, breach and evaluated-ticket counts, percentage, and verified resolutions during the selected window. |
| Exceptions | Aggregate exclusions appear in coverage. Risk acceptance and control exceptions stay unverified. |
| Limitations and recommendations | Required messages cover synthetic evidence and human review. Additional codes distinguish missing windows, absent metrics, zero denominators, stale cutoffs and inconsistent timestamps. |

Percentage fields are null when their denominator is zero. An observed
zero with a positive denominator remains a bounded measurement. The
preview always requires human review. The guard and read-only design
apply on the server. The existing board report page remains gated.
Disabling `gaugeit.synthetic.preview.enabled` closes the endpoint.
