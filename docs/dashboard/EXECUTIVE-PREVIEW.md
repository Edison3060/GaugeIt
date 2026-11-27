# Executive dashboard synthetic preview

The dashboard leads with the source cutoff in UTC and a visible age warning.
The selected window is start-inclusive and end-exclusive. Source age comes
from the server clock and can be stale even when an import is recent. An empty
or invalid window displays its reason. Historical figures retain their cutoff
and a synthetic preview label.

| Field | Meaning and absence |
|---|---|
| Affected, eligible, excluded | Distinct assets under the snapshot population method. Excluded assets are outside the eligible denominator. |
| Affected percentage | Server value, null for zero eligible assets. A zero count with a positive denominator applies only to that population. |
| SLA breaches and evaluated | Distinct tickets at cutoff. The percentage is null when no tickets were evaluated. All ticket fields are unavailable in v0. |
| Verified remediation | Count of independently verified resolutions in the window. An MTTR comparison requires adjacent windows with matching method, cohort and policy. |
| Severity and exposure cohorts | Unavailable without compatible evidence for the same window, source and population. The separately authorized Asset risk preview uses a different aggregate. |

GaugeIt owns the view and calculation. PatchIt owns the producer fields.
GaugeIt CISO, reviewer and board preview access uses the existing server
session and active tenant membership under the default-off synthetic gate.
Production role/disclosure, data scope, cadence and accessibility acceptance
remain open. No executive export or control assurance is implied.

The synthetic Q1 trend fixture yields 3 of 10 eligible distinct assets with
2 excluded, at 2026-04-02T00:00:00Z. It records 2 breached of 8 evaluated
tickets and 3 verified resolutions. The producer's draft Phase 08 contract
(`c441d591`) permits an in-window cutoff and has different severity and
denominator fields. Signed producer evidence and semantic reconciliation are
required before enabling real data.

## Dashboard filters

GET `/api/v1/tenants/{tenantId}/dashboard` requires exactly four single-value
selectors. The session supplies the tenant. The server rechecks active
membership and binds that tenant in its synthetic-only source query.

| Selector | Accepted values |
|---|---|
| year | UTC calendar year 1 through 9998 |
| quarter | 1 through 4 |
| source | PatchIt-mock |
| metric | AFFECTED_ASSETS, SLA_BREACHES, VERIFIED_RESOLUTIONS |

The selection returns one quarter with its fixed boundaries, observation or
gap, and freshness for that quarter. It echoes its tenant and selectors.
The selected metric value is a nonnegative integer count or null. The server
selects that value from its approved projection of the same observation.
Unknown, duplicate or missing selectors and arbitrary offsets return 400
for an authorized session. The selector itself is the page key, and no
request can enlarge the response or scan outside the bounded calendar
query. The query retains chronology checks across the selected year.

The client validates the echoed selection, quarter boundaries, freshness
and selected metric against the observation. Pending and rejected selections
clear prior results, and abandoned responses are discarded. A missing
observation or metric stays unavailable. The annual landing summary is the
latest observed quarter in the current UTC year and is labeled as such.

## Rollback and verification

Disabling `gaugeit.synthetic.preview.enabled` closes the server dashboard
and trend preview while preserving imported data. No migration, production
release or role expansion is part of this dashboard. The local regression
checks cover an invalid range, wrong tenant, stale source evidence, revoked
membership and late responses after changing the selection.

## Selected-quarter visualization

Use React and native HTML `meter`, `figure`, `table`, and `time` for this
single-observation view. There is no additional chart dependency. A valid
ratio uses a labeled zero-to-population scale. The mark is supplemental,
with exact counts and units available in the same figure as a visible table
with scoped row headers. A ticket count without a defined denominator has
no ratio scale. A zero denominator has no meter or percentage. A missing
observation or metric supplies no chart. The table includes the full UTC
reporting window, its inclusivity rules and the exact source cutoff. It has
no pointer or hover dependency.

The selected count comes from the validated dashboard response. The eligible
distinct-asset or evaluated-ticket denominator comes from the same validated
observation. The UI draws the ratio implied by those two counts and displays
the server's percentage in the dashboard summary. The native chart encodes
no severity bands. A zero count with a positive denominator is an observed
zero in the measured population. All labels, scale endpoints and table
values remain visible at narrow widths and with color overridden.

See [WAI Complex Images](https://www.w3.org/WAI/tutorials/images/complex/)
and [WCAG 2.2](https://www.w3.org/TR/WCAG22/) (reviewed 2026-11-27), including
Use of Color, Non-text Contrast, Reflow and Keyboard. Local browser and
automated accessibility results are development evidence. Independent
assistive-technology and accessibility approval remains open.

## Dashboard and import states

The dashboard derives presentation from validated `TrendBucket.status`,
`TrendFreshness.status`, nullable selected count and the observed denominator.
The import page uses the verified import response counts and warning codes.

| Case | Meaning | Presentation and next action |
|---|---|---|
| No snapshot covers this period | The quarter is missing, or every quarter in the annual preview is missing. | Explain the scope of the gap and offer another period or an authorized import review. |
| Source window cannot be verified | The server reports alignment, overlap, cutoff or candidate-limit issues. | Show the reason with no observations for that result. Ask the reviewer to inspect the evidence. |
| Metric unavailable | A valid observation has no fields for the selected metric, for example ticket counts in v0. | Keep the other observed facts and suggest selecting a supported metric. |
| Observed zero | A supported count is zero with a positive denominator, or a verified-resolution count is zero. | Show the exact measured zero and its scope. Keep cutoff and provenance. |
| Zero denominator | The observation has zero eligible assets or zero evaluated tickets. | Show exact counts, explicitly withhold the rate and the meter, and direct the reader to the population method. |
| Stale source | The source cutoff exceeds its age threshold even when imported recently. | Lead with the warning and exact cutoff. Treat the numbers as historical. |
| Rejected export | Import response verifies one invalid upload and zero accepted snapshots. | Explain that the file was rejected, keep allowlisted reasons and request a corrected export. Dashboard evidence continues to reflect accepted snapshots. |
| Permission or API failure | 401/403, or a failed, incomplete or invalid dashboard response. | Clear the prior result. Show access guidance or retry only the same validated read. |

A gap does not establish whether some other window, source or tenant has an
import. A retry does not change the active tenant or accepted snapshots.
The exact unsigned PatchIt Phase 09 `patchit-posture/0` test fixture is a
rejection input. An approved signed producer example remains pending.
