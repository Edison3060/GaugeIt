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

## Group methodology (JR-127)

| Input field | Type and meaning |
|---|---|
| openAssignments | Object containing total, critical, high, medium, low, info and unknown. Each is a required nonnegative integer at most 2147483647 per asset. Severity buckets partition the total. The unit is a ticket–asset assignment open at cutoff. An open ticket affecting multiple assets can contribute more than one assignment. |
| businessExposure | CUSTOMER_FACING, INTERNAL_ONLY or null for unavailable. This is a source business classification. |
| assetCriticality | HIGH, STANDARD or null for unavailable. This is a separate source classification. |
| maxOpenFindingEpss | Nullable decimal string between 0 and 1, at most six fractional digits. If supplied, the asset must have an open assignment. The producer would own the finding selection and maximum for that asset. |
| epssAsOfDateUtc | Snapshot-level UTC date or null. Required if any row supplies EPSS and absent otherwise. The date cannot be after the cutoff date. |

The group method ID is `fixture-open-critical-assignment-count-v1`. For each nonempty group report the eligible count, count of distinct assets with open assignments, severity totals, business-exposure counts and criticality counts with unavailable counts. EPSS is a separate optional group maximum of reported asset maxima, along with its date and number of assets with reported values. It is unavailable when no member supplies evidence. FIRST defines EPSS for exploitation of a CVE in the next 30 days. A group maximum describes a reported input and carries no estimate of group exploitability. Reference checked 2026-11-25. https://www.first.org/epss/faq

Rank groups by descending positive critical assignment counts. Equal counts share a competition rank. Group enum order resolves display order for ties. No rank is assigned to a zero count. No weighting, overall score, coverage percentage or risk/compliance claim is produced. The read model retains the UTC window, cutoff, revision, digest, counting unit, method and denominators, with group enums as the only group identifiers. The local reviewer must already have access to the selected tenant. This synthetic model makes no production disclosure decision.

### Group output example (JR-129)

| Fixture | Source cutoff (UTC) | Group | Eligible assets | Assets with open assignments | Open assignments | Critical assignments | Critical rank |
|---|---|---|---:|---:|---:|---:|---:|
| Q1 | 2026-04-02 00:00:00 | EDGE | 2 | 2 | 6 | 3 | 1 |
| Q1 | 2026-04-02 00:00:00 | INTERNAL | 2 | 1 | 3 | 1 | 2 |
| Q2 | 2026-07-02 00:00:00 | INTERNAL | 2 | 2 | 6 | 5 | 1 |
| Q2 | 2026-07-02 00:00:00 | EDGE | 2 | 2 | 3 | 2 | 2 |

Both fixtures report four distinct eligible assets. The method is `fixture-open-critical-assignment-count-v1`. For Q1 EDGE, the exposure counts are one customer-facing and one unavailable. The criticality counts are one high and one unavailable. The EPSS maximum is 0.3700 from one reported asset on 2026-04-02. Q1 INTERNAL has no EPSS evidence. Q2 INTERNAL reports a maximum of 0.4400 from two assets on 2026-07-02. Tests compare the read model with these values and verify its JSON shape and absence of alias and stable-key fields.

Fixture SHA-256 Q1 `884b6146b9bc41dffb5eb595e355d2cc6250f509cca8dd98c63a63d9a9562927`, Q2 `94549a10ccccbf1c8968786110a0c07f5230634db4fddaefb68d6812d2f7ed28`.
