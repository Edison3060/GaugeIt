# Advisory evidence sufficiency

A mapped aggregate is a signal of potential exposure. The mapping review
records whether the signal is relevant to one exact framework, edition and
control. Both candidate and reviewed mappings display **Direct control-test
evidence unavailable**. Exception status is unavailable. PatchIt risk
acceptance is scoped to remediation and does not establish a control exception.

| Field | Allowed value and ownership |
|---|---|
| Mapping review | Required GaugeIt state `CANDIDATE` or `REVIEWED` |
| Signal | GaugeIt classification `SYNTHETIC_AGGREGATE_POSTURE` |
| Direct evidence | GaugeIt status `UNAVAILABLE` |
| Exceptions | GaugeIt status `UNAVAILABLE` |
| Source | Immutable tenant-scoped source with SHA-256, producer and UTC reporting bounds, cutoff and original population method |
| Population | Original non-negative distinct asset counts. Affected and eligible are positive for mapping. Affected is at most eligible. Excluded is outside the denominator |
| Review time | Null for a candidate. Required UTC server timestamp for a reviewed mapping |

A candidate cannot proceed to validation. Review does not grant validation.
A future qualification policy must bind direct evidence to the exact control
edition, tenant, scope and period. It must record the test method, result,
source provenance and independent reviewer authority. A future exception
policy must record authority, scope, rationale, disposition and expiry.
Approval of both policies remains pending. This preview accepts no evidence
uploads, performs no lifecycle mutation and makes no assertion about control
operation or certification.

The PatchIt Phase 08 draft `8914caf7` has a `patchit-posture/0` adapter
and fixture with aggregate measurements. Its cutoff can be inside the window.
The GaugeIt preview uses its own stricter synthetic v0 input with a complete
period. Retain signed producer acceptance and production applicability as
open gates. The expected local fixture has 3 affected of 10 eligible
distinct assets, 2 excluded, and cutoff 2026-04-02T00:00:00Z.
