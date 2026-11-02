# GaugeIt reference execution/test recipes

Illustrative test fixtures only. No runnable GaugeIt backend or frontend exists yet.

## Build gate once source is added

```sh
cd backend && mvn test
cd ../frontend && npm ci && npm run lint && npm run build && npm run test -- --run
```

Use actual scripts in the selected toolchain and record exit codes.

## Posture JSON ingestion

```text
Given real PatchIt-produced signed snapshot: schemaVersion, snapshotId, tenant, periodStart/End UTC, cutoff, denominator, MTTR methodology and totals.
Validate schema and declared units. Store snapshot immutably with source hash.
Reimport identical tenant+snapshotId: report duplicate, no second contribution.
Change content with same ID: conflict, never overwrite original.
Import overlapping period: reject or quarantine according to approved window policy.
Old source cutoff with new import timestamp: display stale source age.
```

## Denominator and window fixture

```text
Seed period A: 10 eligible assets, 2 excluded, 3 open critical, 1 resolved, 1 reopened; freeze approved method.
Validate display numerator/denominator and hand-computed rates; zero denominator is N/A.
Seed period B with changed asset population: show comparability caveat, not unsupported improvement.
MTTR uses only approved cohort and source method, not a chart-library average.
```

## Framework mapping test

```text
Map source vulnerability to one candidate control with framework and edition.
Without reviewer approval: UI says candidate/unverified, not compliant or certified.
With approved review: record reviewer, date and evidence type but preserve limitation if full control evidence absent.
Try unknown control ID and cross-tenant mapping: reject without state changes.
```

## Chart accessibility

```text
Every chart renders time window, axis, value unit, method, source cutoff and alternative accessible table.
Keyboard/screenreader access exact values; colors are not the only state cue.
Missing, stale, zero population and overlap cases show visible warning, not an all-clear green state.
```
