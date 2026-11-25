# Asset risk heatmap preview

The preview shows a fixed synthetic reporting period. Group labels are the
predefined Edge and Internal categories. The numbers describe open ticket–asset
assignments at the cutoff, grouped by source severity. These counts measure
concentration. Business impact and exploitation probability require separate
evidence. The denominator is the count of distinct eligible assets in each group.

| Field | Type and meaning |
|---|---|
| status | OBSERVED, NO_EVIDENCE, or WITHHELD |
| period | UTC start inclusive, end exclusive, and complete source cutoff, or null |
| groups | Fixed group codes with positive eligible-asset counts and six nonnegative severity counts |
| methodId | Fixed count method fixture-open-critical-assignment-count-v1 |
| populationMethod | Fixed denominator fixture-complete-distinct-assets-v1 |

An observed response includes canonical UTC provenance and a SHA-256 fingerprint
of the fixed synthetic source. Other states carry no provenance or groups.
Missing or invalid evidence yields an unavailable state. If any nonempty group
has fewer than three eligible assets, withhold the whole period to avoid releasing
a complement through totals or rank. The threshold applies only to this synthetic
preview and requires separate disclosure review before production.

The heatmap uses the table itself as the text equivalent, with a caption, row and
column headers, visible counts, focusable cells, and a textual legend. Period and
method are displayed alongside the table. Unknown severity has its own column,
and zero is an observed count. Server validation owns group counts and the
disclosure decision.

The inspected PatchIt draft at bca37b14 carries organization-wide counts only.
Signed group evidence, approved disclosure policy, and independent accessibility
and privacy review remain pending. No asset identity or ticket-level fields are
part of the preview contract.

Sources checked 2026-11-25

- [W3C Use of Color](https://www.w3.org/WAI/WCAG22/Understanding/use-of-color.html)
- [W3C Tables Tutorial](https://www.w3.org/WAI/tutorials/tables/)
- [PatchIt draft schema](https://github.com/Edison3060/PatchIt/blob/bca37b14fbdc45420c74c7453430eb0f9bf8fb32/contracts/patchit-posture-v0.schema.json)

## Aggregate HTTP boundary

A read-only GET at /api/v1/tenants/{tenantId}/asset-risk uses the authenticated
tenant and a fresh CISO membership check. Only the synthetic fixture tenant is
eligible and a dedicated opt-in defaults to false. The endpoint consumes only
the bundled versioned fixture. It accepts no query selectors or uploads. The
response is served with no-store and has a fixed-size allowlist projection.
Withholding clears every cell, group label and period metadata. The endpoint has
no detail routes, drilldown capability, or connection to producer systems.
Snapshots and existing reporting tables are untouched.

The UI exposes the aggregate as a CISO view. Anonymous or unauthorized
requests, revoked membership, unsupported selectors and unavailable evidence
have explicit outcomes. Asset and ticket disclosure requires a separately
approved tenant policy, with review of repeated-query and differential
disclosure. See [OWASP access control guidance](https://devguide.owasp.org/en/04-design/02-web-app-checklist/07-access-controls/),
accessed 2026-11-25.

## Known synthetic output

Window 2026-01-01 00:00 UTC through 2026-04-01 00:00 UTC, end exclusive.
Source cutoff 2026-04-02 00:00 UTC. Fixture SHA-256
`9f15f0ada8a207a047c18e8b3a7741152ceb2e12e9dacc65bdf780e66b609394`.

| Group | Eligible assets | Critical | High | Medium | Low | Informational | Unknown severity |
|---|---:|---:|---:|---:|---:|---:|---:|
| Edge | 3 | 3 | 1 | 1 | 0 | 0 | 1 |
| Internal | 3 | 1 | 2 | 0 | 0 | 0 | 0 |
