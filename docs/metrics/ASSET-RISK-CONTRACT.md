# Synthetic offline asset risk contract

GaugeIt owns the read model. PatchIt owns the eventual offline export and must approve it before integration. The inspected PatchIt draft does not emit an asset breakdown. This version is limited to local synthetic verification. It has no HTTP route or database writer.

## Stable identity (JR-122)

| Field | Type and meaning |
|---|---|
| schemaVersion, synthetic | Literal `gaugeit.asset-risk.fixture.1` and true |
| tenantId | Exact UUID matching the server-side local review context. The file cannot authorize a tenant. |
| periodStartUtc, periodEndUtc, sourceCutoffUtc | Required UTC whole seconds. Reporting window is start inclusive and end exclusive. The source cutoff must be at or after the end. |
| producerRevision | Required synthetic revision token `rev-` plus 12 lowercase hexadecimal digits. |
| populationMethod, eligibleAssetCount | `fixture-complete-distinct-assets-v1` and count of distinct eligible assets, including zero-open assets. Every eligible asset appears once. Zero constitutes an empty population. |
| assets | Rows contain opaque `asset-` keys, one selected period-local alias, and one group enum. Key and alias suffixes have twelve lowercase hexadecimal digits. Group is EDGE or INTERNAL. |
| Provenance | The immutable review object retains the declared revision and exact parsed-byte SHA-256. |

The same stable key in an authorized tenant reconciles across adjacent periods. Within a period a declared alias resolves to its stable key. Comparing two aliases that resolve to different keys returns a mismatch even when their strings match. An alias absent from either period returns an explicit unknown result. Historical aliases, hostnames and IP addresses cannot establish identity. Reject duplicate keys, ambiguous aliases, unsupported versions, wrong tenants, bad dates and population mismatches. Stable-key matches assume producer keys are non-recycled. Track production namespace and issuance approval separately. Asset keys and aliases are internal only.

### Identity example (JR-124)

| Window (UTC, end exclusive) | Cutoff (UTC) | Eligible assets | Selected alias |
|---|---|---:|---|
| 2026-01-01 to 2026-04-01 | 2026-04-02 00:00:00 | 4 | alias-000000000001 |
| 2026-04-01 to 2026-07-01 | 2026-07-02 00:00:00 | 4 | alias-000000000005 |

Both aliases resolve to the same synthetic stable key. The immutable review model returns SAME_ASSET and retains the fixture revision and SHA-256. This table uses synthetic aliases and is local test evidence.
