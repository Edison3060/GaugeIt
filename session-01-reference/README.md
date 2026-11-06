# GaugeIt Session 01 provisional PatchIt contract reference

**Synthetic-only reference harness.** This is NOT the GaugeIt production Java backend, real PatchIt export, authenticated server, approved producer schema, signed metrics, or certification evidence.

Use `node --test session-01-reference/test.mjs` and `node session-01-reference/demo.mjs` (Node >=22, zero dependencies).

## Explicitly delegated assumptions
- The hypothetical PatchIt export has `schemaVersion: gaugeit.patchit.provisional.0`, `sourceApp: PatchIt-mock`, `synthetic: true`, immutable `snapshotId`, `tenantId`, UTC start/end/cutoff, `population` and `provenance`.
- The synthetic method `distinct-eligible-assets-v0` counts distinct affected eligible assets / distinct eligible assets. Three of ten = **30%** (excluded two assets are *not* inside the ten); zero eligible assets = N/A, not zero risk.
- In-memory store enforces same-ID idempotency, changed-content conflict, overlapping-period rejection and source cutoff age. A freshness threshold is supplied explicitly for demonstration and is never an implicit product policy.
- The mock actor enforces in-process role and tenant checks for tests only, **not real authentication**. Never expose an HTTP route using caller-supplied mock actor data. Live PatchIt DB/API access, rescoring and ticket mutations are forbidden.
- Any real PatchIt version is deliberately rejected. No compatibility claim is possible until actual producer bytes, producer-owned versioned schema, population/denominator/method rules and signed privacy/tenant policy exist.

## Limits and later integration
The reference is intentionally **not deployed**, not a React UI, not PostgreSQL persistence, not Spring Security, not a production import endpoint, not real CSV or PDF reporting. The future Java backend needs real authentication, tenant isolation, CSRF, size/scan/audit/retention and immutable persistence. The provisional schema file expresses structural validation; UTC time and semantic cross-field checks must also run in code. The input-byte limit in the harness is 8192 bytes, not a product upload policy.

A complete producer/consumer contract review, real data-quality/negative fixture tests, and browser/API/CI validations remain necessary for release. In Session 01 these are **IN REVIEW** rather than falsely DONE; no other application repository is modified.

Official references checked 2026-11-06: https://json-schema.org/draft/2020-12/ and https://api-security.owasp.org/editions/2023/en/0x11-t10/.

**Numerical review:** The synthetic reference does not round affected percentages to two decimal places, because that can show 0% despite a nonzero affected population. Future-dated source cutoff is labelled `FUTURE_CUTOFF`, not fresh. Display rounding/clock skew policy require future approval.
