# JR-032 | Typed provisional snapshot domain contract

**As of 2026-11-08T09:55:17.617Z.** Owner: GaugeIt backend. Reviewer: Builder Lead technical self-review. **IN REVIEW**, not signed by PatchIt, security, product or reporting policy owner. No authentic PatchIt fixture.

## Immutable `PostureSnapshot` record
- `tenantId: UUID` required, local synthetic tenant only; tenant authorization not implemented (Phase03). `snapshotId: String` nonempty <=128, unique only with tenant ID.
- `sourceNamespace: String` <=128, `producerRevision: String` <=128, `sourceSchemaVersion: String` strictly `gaugeit.patchit.provisional.0` <=96, `payloadSha256: String` exactly 64 lowercase hex chars. Synthetic-only; hash is declared provenance metadata and must be matched to actual file bytes by future verified importer, not assumed true here.
- `reportingStartUtc, reportingEndUtc: Instant` required; [start,end) nonempty. `sourceCutoffUtc: Instant` required, distinct from `ingestedAt: Instant` set by database. Report timezone `reportingTimezone: String` must equal `UTC` in provisional v0, stored explicitly in Flyway V2; no guessed producer local time zone or offsets. Java `Instant` represents UTC instants independent of server time zone.
- `metrics: MetricValue` required: `eligibleAssets, affectedAssets, excludedAssets: long` nonnegative; `affected <= eligible`. `populationMethodId` strictly `distinct-eligible-assets-v0` until producer signs method. Counts = distinct assets, excluded outside denominator. Derived percent is not stored: if eligible 0 return absent/N/A; else precise decimal computed in process using DECIMAL128, never infer 0 risk from 0 denominator. No API output before authorization/privacy policy.
- `synthetic: boolean` always true at SQL boundary; absent real producer approval all imported data remains blocked. No raw operational JSON, ticket/asset identifiers, certifications, mutable aggregate state or public import endpoint.

## PostgreSQL and repository
- Keep Flyway V1 historical checksum unchanged. V2 adds `reporting_timezone VARCHAR(32) NOT NULL DEFAULT 'UTC'` and CHECK exactly 'UTC' to existing synthetic records, reversible development choice; newer migration cannot run older app without validation. Existing immutability trigger protects updates/deletes. Repository `insert` uses one parametrized INSERT, tenant-scoped `findById` and bounded `findPage(tenant,limit,offset)` with stable ordering, no unscoped reads. No bypass of RLS/auth assumptions; method not wired into HTTP.
- Synthetic valid fixture: tenant UUID 00000000-0000-4000-8000-000000000001, snapshot synthetic-q1; 2026-01-01T00:00:00Z to 2026-04-01T00:00:00Z, source cutoff 2026-04-02T00:00:00Z, eligible 10, affected 3, excluded 2 -> 30% unsuppressed reference only; true report could be withheld by provisional privacy guard.
- Invalid: count <0, affected > eligible, missing source/cutoff, empty IDs, wrong version, uppercase/bad SHA256, reversed or equal interval, non-UTC timezone, unknown population method. Percent fields are not accepted as input; Java decimal disallows NaN/Infinity. SQL retains checks even if Java callers bypass validation; immutable writes are disallowed.

## Gates
- Local `javac` available, Maven/Docker/PostgreSQL unavailable (exit 127); planned real CI via Java21+Postgres16 GitHub Actions, not a test already run. No signed contract, real producer output, human policy approval or production release. INT-004 reconciliation later Phase04/08/12; schema remains replaceable.
