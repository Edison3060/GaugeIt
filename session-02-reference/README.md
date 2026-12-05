# Session 02 synthetic-only trust and compliance review reference

This folder is not the GaugeIt production application. No actual PatchIt metrics, signed privacy roles or control attestations are used. The source JSON and snapshot mock remain isolated in `session-01-reference/`. These modules are replaceable, and no network or live PatchIt database/API is accessed.

## Run checks

```sh
node --test session-01-reference/test.mjs session-02-reference/test.mjs
node session-02-reference/demo.mjs
```

A limited phase branch GitHub Actions workflow checks only these reference scripts. It is not the production Spring/React/Postgres/tenant/privacy CI acceptance gate. If Actions does not run, report it as unverified, not green.

## Trust, completeness and privacy

`governance.mjs` requires the `preview-privacy-v0` **test-only** policy, an explicit freshness threshold and an in-process mock leader actor/tenant. It withholds stale, unclassified or future source cutoffs, and suppresses counts where eligible, affected **or complement** are below the *illustrative* threshold 5. The original 3/10 fixture therefore emits `COHORT_SUPPRESSED`, while modified 6/12 has 50% after correct cutoff. The threshold is not an approved anonymization rule, and client data must never be passed to this reference.

No approved retention, identity proof, sensitive asset details, authenticated report endpoint or detailed export exist. Raw names and emails are not forwarded in the returned white-listed shape. Numerator/denominator provenance, tenant population rules, period, freshness release threshold and policy version require real producer/owner sign-off.

## Compliance interpretation

`compliance.mjs`, when added at JR-018, will model candidate and mock-reviewed mapping states, and fail-closed for any validated or certified claim unless actual verified control tests exist. Even reviewed mappings are not certification.

## Open release gate

Phase 01 cannot be merged as accepted merely because synthetic V8/Node tests pass. Need real PatchIt payload, signed contract, server-backed identity/tenant control, signed privacy/retention policy, control-review evidence and actual CI/application regression, then branch reconciliation.
