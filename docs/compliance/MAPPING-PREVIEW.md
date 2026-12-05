# Synthetic advisory mapping lifecycle

This Phase 08A backend preview is available only to in-process callers when
the `synthetic-compliance` profile and `gaugeit.synthetic.compliance.enabled=true`
are both active. Proposal and review stay in-process. The opt-in
[framework report](FRAMEWORK-REPORT.md) exposes a read-only summary.
There is no export or PatchIt callback.
The existing tenant preview and its legacy table are independent.

## Operations

| Operation | Authorized fixture-tenant role | Required input | Result |
|---|---|---|---|
| Propose | CISO | Snapshot ID and exact framework reference key | A new candidate or the existing record for the same snapshot and control |
| Read | CISO or REVIEWER | Mapping UUID | Existing tenant-scoped advisory record |
| Review | REVIEWER | Mapping UUID, exact confirmed reference key and rationale code | The candidate becomes reviewed once |
| Request validation | REVIEWER | Mapping UUID | `REVIEW_REQUIRED` for a candidate, `DIRECT_CONTROL_TEST_REQUIRED` after review |

All operations use an authenticated server principal and current database
membership in fixture tenant `00000000-0000-4000-8000-000000000001`. The proposer
must differ from the reviewer, including after a role change. Curated reference
metadata and the snapshot's composite tenant key are enforced by foreign keys.
The mutation locks the active membership while it writes and the review updates
only a candidate matching the confirmed key. Concurrent or repeated review
cannot overwrite the original actor, time or rationale. A repeated proposal
returns the existing mapping and preserves the original review.

## Advisory record

| Field | Type and meaning |
|---|---|
| Mapping ID | Server-generated UUID |
| Framework reference | Exact framework ID, edition and control ID, plus a publisher pointer |
| Source | Required immutable snapshot ID, schema, producer revision and SHA-256 of the original bytes |
| Reporting period | Required UTC instants. Start is inclusive and end is exclusive. Source cutoff is a separate instant at or after the end |
| Population | Original net distinct eligible assets, affected assets and excluded assets, all integer counts. The denominator is eligible assets. Excluded assets are outside that denominator |
| Evidence category | `SYNTHETIC_AGGREGATE_POSTURE`. The aggregate can inform the mapping review |
| State, creation time | `CANDIDATE` or `REVIEWED`, with a server-assigned creation instant |
| Review | Null for a candidate. A review includes server-derived actor, server timestamp and `AGGREGATE_SIGNAL_RELEVANT` rationale |
| Limitation | `MAPPING_ONLY_NO_CONTROL_TEST` for every record |

GaugeIt accepts only its local v0 `PatchIt-mock` snapshot with a positive
affected-asset count and a complete period as evidence for this preview.
The fixed rationale records relevance of the aggregate signal. A record
does not carry a compliance assertion, a certification field, a claim of
control effectiveness, free-text evidence, or raw ticket or asset details.
The validation decision requires a separate authorized direct-evidence
process. This phase increment cannot save a validated state.

Malformed or unknown reference, unavailable or foreign snapshot, absent or
foreign mapping, missing rationale, wrong confirmed reference, revoked
membership, wrong role, self-review and repeated review fail closed.
Errors carry fixed reason codes or access statuses. Disabling either preview
gate prevents use and keeps review and snapshot history intact. Migrations
are forward-only. Any cleanup of stored evidence requires a separate decision.

## Evidence and ownership

GaugeIt owns catalog, state and review audit fields. An accountable compliance
owner must approve editions, licensing, role assignment and validation policy.
Privacy and security owners must approve retention and access before wider use.
PatchIt owns signed aggregate handoffs and their reporting methods. Phase 07's
draft `4e603619` is unsigned and lacks direct control evidence, so it cannot
establish applicability, provenance or validation for this workflow.

## Known fixture observation

| Value | Expected and observed in PostgreSQL integration |
|---|---|
| Fixture | `patchit-provisional-valid.json`, `PatchIt-mock`, schema `gaugeit.patchit.provisional.0`, revision `synthetic-fixture-1` |
| Original bytes SHA-256 | `8532e7725c657ca9259e847f8f46e599c70cb61b32a5a8213eb801deed4998ae` |
| UTC report interval | `[2026-01-01T00:00:00Z, 2026-04-01T00:00:00Z)` |
| Source cutoff | `2026-04-02T00:00:00Z` |
| Distinct assets | 3 affected of 10 eligible, with 2 excluded outside the denominator |
| Reviewed reference | `ISO-27001 / 2022 / A.8.8` |
| Review | Separate logged-in reviewer, server UTC time, `AGGREGATE_SIGNAL_RELEVANT` |
| Idempotence | One mapping row after repeating the proposal, with the initial review preserved |
