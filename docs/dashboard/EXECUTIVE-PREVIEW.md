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
