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
