# Phase 12 continuity and acceptance

## What a new maintainer reads

Read the [live session controller](https://github.com/Edison3060/GaugeIt/blob/control/session-state/docs/junior-execution/SESSION-CONTROL.md), then the [current handoff](SESSION-HANDOFF.md), [step register](STEP-REGISTER.md) and [append-only log](STEP-LOG.md) on the Phase 12 branch. The original roadmap and planning handoff are historical specifications. Use [draft PR #11](https://github.com/Edison3060/GaugeIt/pull/11) to verify the candidate head, the Phase 11 base, CI and independent review.

| Field | Required evidence |
|---|---|
| Step ID and status | One exact `JR-NNN` row per step. `DONE` means that row's original acceptance evidence. `IN REVIEW` means local work exists with named external proof still open. `BLOCKED` means an explicit unmet requirement. A controller state cannot override any row. |
| Revisions | Full Git SHAs for source, evidence checkpoint and candidate. The phase branch and stacked PR carry ancestry. |
| Upstream version and evidence | Producer, exact schema version, source revision and original bytes digest. Use a signed evidence reference from approved storage when available. Record missing signature or contract approval explicitly. |
| Metric provenance | Tenant binding and versioned cohort, half-open start/end and cutoff in UTC, labeled numerator/denominator and exclusions. Duration is in seconds. Unknown measurements remain absent; a measured zero remains numeric. |
| Policy and review | Independent reviewer and UTC timestamp on the exact candidate or report artifact. Record unresolved privacy, source equivalence, mapping, retention and release approvals as open. |
| Access and rollback | Approved storage reference plus owner roles for authorized evidence access. Record the tested prior revision, target and rollback result if verified. Use an explicit unavailable state where evidence is missing. |
| Continuation | Next unfulfilled gate, owner and evidence needed. The final numbered session has no successor. |

Never promote a status using stale SHAs, unsigned exports, synthetic review, absent access approval or a planning-template assertion. Missing privacy evidence or an unreviewed mapping blocks release acceptance.
