# JR-061 producer schema parsing survey

Date (UTC): 2026-11-11T19:27:12.808Z. Owner: GaugeIt consumer; upstream contract owner: PatchIt. Reviewer: Builder Lead (self-review only). Survey status: DONE, not a producer integration acceptance.

## Verified inventory
- Branch `work/gaugeit-phase-04` begins at Phase03 `483a323bacf3843425888b3eb363d0d3e8a87412`. No `backend/.../ingest/PatchItMetricsParser.java` existed at branch creation.
- `session-01-reference/provisional.schema.json`, `fixtures/valid.synthetic.json` and `consumer.mjs` define **synthetic-only** `gaugeit.patchit.provisional.0`. Illustrative Q1 UTC 2026-01-01 inclusive–2026-04-01 exclusive; cutoff 2026-04-02; 3 of 10 distinct eligible affected, 2 excluded, 30% unrounded, no risk/certification.
- Existing Java `PostureSnapshot` and `MetricValue`, PostgreSQL V1–V3 and `SnapshotRepository` store only synthetic data. V1 requires SHA256 lowercase hex but does not verify against source bytes. `tenantId` fixture `tenant-a` is NOT the GaugeIt-local UUID and has no verified cross-application mapping. No real import endpoint exists.
- Controller Phase03 41/41 backend, 8/8 React, 42/42 synthetic CI historically green; these are not tests of an importer.

## Dependencies and release approvals
- Producer-owned signed Schema Draft 2020-12 and authentic PatchIt export bytes/sample, hash and version; actual tenant crosswalk; source namespace, method and denominator semantics; UTC cutoff/window convention; privacy/retention, role/CSRF/upload and human security approval. Phase03 unaccepted; drafts PR #1/#2 unmerged.
- Safe chosen direction: a private Java **provisional-only offline parser** of exact synthetic fixture shape; bounded bytes; strict keys/types/UTC/metrics; digest from original bytes; local tenant mapping supplied by trusted caller, not trusted from JSON. No HTTP upload or public reporting. Real producer acceptance remains IN REVIEW.

## Verification
- Inspection of Phase03 tree and cited exact files in GitHub. Expected parser path absent; actual absent. No runtime command applicable to a survey; no test passed claimed. Rollback: remove documentation-only survey from development branch.
