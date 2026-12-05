# JR-062: provisional offline PatchIt-shaped import parser contract (UNSIGNED)

**Review:** GaugeIt Builder Lead technical self-review only. This document is NOT a signed PatchIt producer contract, NOT accepted release policy and does NOT replace Draft 2020-12 schema validation with a genuine signed producer sample. Source is `session-01-reference/provisional.schema.json` and `fixtures/valid.synthetic.json`, not a real exporter.

## Input and ownership
A private Java method `parse(byte[] originalJsonBytes, UUID authenticatedLocalTenant, String provisionedExpectedSourceTenant)` accepts at most 8192 nonempty UTF-8 JSON bytes. Caller-supplied local tenant UUID must be trusted/server-side; `tenantId` from JSON is an opaque source tenant alias and **must equal** a separately provisioned expected alias. It never creates a tenant, authorizes a principal, or enables HTTP upload.

Exact non-null root fields, no extras or repeated keys: `schemaVersion` literal `gaugeit.patchit.provisional.0`, `sourceApp` literal `PatchIt-mock`, `synthetic` true, `snapshotId` and `tenantId` pattern `[A-Za-z0-9_-]{1,64}`, `periodStartUtc`, `periodEndUtc`, `sourceCutoffUtc` literal strict RFC3339 UTC second precision `YYYY-MM-DDTHH:MM:SSZ`, `population`, `provenance`. Nested population has exactly `methodId` literal `distinct-eligible-assets-v0`, integral `eligibleAssets`, `affectedAssets`, `excludedAssets` each range [0, 9007199254740991], affected<=eligible. Exclusions are **outside** eligible. Provenance has only `producerRevision` matching ID pattern.

Window is [periodStartUtc,periodEndUtc), strictly start<end. Source cutoff >= start; never use ingest timestamp for freshness. UTC values must round-trip canonical textual representation and reject malformed dates, offsets, fractions. Parse preserves all counts as long, no floating point rounding; 3/10=30% and 2 excluded in Q1 synthetic fixture; zero denominator -> absent affected percentage (N/A), not zero risk. Future reportAt/overlap policy JR-071+ pending.

## Output / digest
Return a validated immutable `PostureSnapshot` in GaugeIt-local UUID scope, reporting timezone UTC, source namespace PatchIt-mock, producer revision, original-byte lowercase SHA-256, raw input length and original opaque tenant alias. Store no customer JSON. Digest is provenance integrity only, **not a cryptographic producer signature**. Server-bound method results and UUID are not public API fields. No data changes until a later service transaction persists them.

## Negative and operational cases
Reject UNKNOWN_VERSION, INVALID_JSON, INVALID_FIELDS, INVALID_ID, TENANT_MISMATCH, INVALID_UTC, INVALID_WINDOW, INVALID_CUTOFF, INVALID_COUNTS, UNKNOWN_METHOD, INVALID_PROVENANCE and INVALID_SIZE as generic safe exceptions without echoing source bytes. Unknown schema/method, malformed or missing denominator, forged tenant, duplicate JSON keys and raw bytes >8192 must not mutate storage. Reject non-synthetic real data; real PatchIt format remains unimplemented.

## Missing approval and traceability
Owner/producer MUST provide signed Draft2020-12 source schema, genuine exported sample + digest, tenant crosswalk, units/populations/methods, source freshness, privacy and tenant/auth upload rules. JR-062 is IN REVIEW; accepted schema/review/signature absent. Chosen replaceable parser rather than inventing production fields or direct PatchIt DB/API access. Source/read https://docs.spring.io/spring-boot/4.0/reference/features/json.html and https://javadoc.io/static/tools.jackson.core/jackson-core/3.2.2/tools.jackson.core/tools/jackson/core/StreamReadFeature.html checked 2026-11-12; Boot4 Jackson3 API, strict duplicate-key checking; later Actions Maven/PG16 will verify actual integration.
