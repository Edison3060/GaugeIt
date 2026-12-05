# JR-082 Provisional asset population contract

GaugeIt owns the calculation. PatchIt owns the scope and count definitions. The signed producer contract and a genuine export are pending.

| Field | Type | Interpretation |
|---|---|---|
| Method and revision | Enum with stable versioned ID | `distinct-eligible-assets-v0` uses the supplied net eligible count. `fixture-covered-assets-v1` uses gross eligible assets in its named scope and subtracts exclusions once. |
| Scope ID | Nullable opaque identifier | Required for the explicit fixture method. V0 cannot supply a coverage scope. The scope describes the covered reporting inventory and does not imply total tenant coverage. |
| Eligible, affected and excluded assets | Nonnegative integer counts in distinct assets | V1 eligibility is gross within scope. Exclusions are a subset of that eligibility and affected assets are a subset of the net denominator. V0 exclusions are outside its eligible count. |
| Counted ticket population | Separate methodology input | It is never taken from asset counts. V0 does not supply it. See remediation methodology contract in this phase. |
| Result | Versioned definition, scope, nullable denominator, nullable decimal percentage, status | `AVAILABLE`, `ZERO_DENOMINATOR` or `MISSING_DENOMINATOR`. Missing count remains unavailable even if affected is zero. Impossible or negative known counts are rejected. |
| Tenant and source time | Trusted local UUID and source UTC interval/cutoff | The calculation is scoped to one fixture or already-authorized snapshot. V0 import retains its existing tenant enforcement, period validation and immutable provenance. |

The existing persisted Q1 fixture represents 3 of 10 net eligible and 2 separately excluded. A separate offline fixture models 10 gross eligible, 2 excluded and 2 affected, yielding 2 of 8 or 25%. The explicit fixture method applies only to synthetic evidence and does not change the v0 payload or SQL contract.

A production decision needs a signed source sample, immutable definition revision, stable scope meaning, counted populations, distinctness and exclusions, reporting timezone/cutoff and privacy approval.
