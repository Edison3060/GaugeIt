import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {ProvisionalConsumer, validateProvisionalSnapshot} from './consumer.mjs';

const valid = readFileSync(new URL('./fixtures/valid.synthetic.json', import.meta.url), 'utf8');
const zero = readFileSync(new URL('./fixtures/zero.synthetic.json', import.meta.url), 'utf8');
const actor = {tenantId: 'tenant-a', roles: ['mock-importer', 'mock-leader']};
function change(modify, original=valid) {
  const payload = JSON.parse(original);
  modify(payload);
  return JSON.stringify(payload);
}
function expectFailure(code, work) {
  assert.throws(work, error => error.code === code);
}

test('known numerator/denominator, UTC cutoff, no compliance claim', () => {
  const service = new ProvisionalConsumer();
  assert.deepEqual(service.ingest(valid, actor), {outcome: 'imported', snapshotId: 'synthetic-q1'});
  const report = service.report('tenant-a', actor, '2026-04-03T00:00:00Z', 172800);
  assert.equal(report.population.affectedPercent, 30);
  assert.equal(report.population.eligibleAssets, 10);
  assert.equal(report.population.excludedAssets, 2);
  assert.equal(report.sourceAgeSeconds, 86400);
  assert.equal(report.sourceCutoffUtc, '2026-04-02T00:00:00Z');
  assert.equal(report.freshness, 'WITHIN_PROVISIONAL_THRESHOLD');
  assert.equal(report.complianceAssertion, null);
  assert.equal(report.riskConclusion, null);
  assert.equal(report.compatibility, 'PROVISIONAL_SYNTHETIC_ONLY');
});

test('source cutoff, not import time, drives stale warning', () => {
  const service = new ProvisionalConsumer();
  service.ingest(valid, actor);
  const report = service.report('tenant-a', actor, '2026-06-01T00:00:00Z', 86400);
  assert.equal(report.freshness, 'STALE');
  assert.equal(report.status, 'PREVIEW_ONLY');
});

test('freshness remains unclassified unless a policy supplied', () => {
  const service = new ProvisionalConsumer(); service.ingest(valid, actor);
  assert.equal(service.report('tenant-a', actor, '2026-04-03T00:00:00Z').freshness, 'UNCLASSIFIED');
});

test('zero denominator is N/A, never 0% or all-clear', () => {
  const service = new ProvisionalConsumer();
  const b = {tenantId:'tenant-b', roles:['mock-importer', 'mock-leader']};
  service.ingest(zero, b);
  const report = service.report('tenant-b', b, '2026-04-03T00:00:00Z');
  assert.equal(report.population.affectedPercent, null);
  assert.equal(report.riskConclusion, null);
});

test('idempotent exact and reordered snapshot, no double count', () => {
  const service = new ProvisionalConsumer(); service.ingest(valid, actor);
  assert.equal(service.ingest(valid, actor).outcome, 'duplicate');
  const object = JSON.parse(valid);
  assert.equal(service.ingest(JSON.stringify(Object.fromEntries(Object.entries(object).reverse())), actor).outcome, 'duplicate');
  assert.equal(service.report('tenant-a', actor, '2026-04-03T00:00:00Z').population.affectedAssets, 3);
});

test('same snapshot ID changed contents conflicts without mutation', () => {
  const service = new ProvisionalConsumer(); service.ingest(valid, actor);
  expectFailure('SNAPSHOT_CONFLICT', () => service.ingest(change(x => {x.population.affectedAssets=5;}), actor));
  assert.equal(service.report('tenant-a', actor, '2026-04-03T00:00:00Z').population.affectedPercent, 30);
});

test('period overlap is rejected, zero mutation', () => {
  const service = new ProvisionalConsumer(); service.ingest(valid, actor);
  expectFailure('OVERLAPPING_WINDOW', () => service.ingest(change(x => {x.snapshotId='second';}), actor));
  assert.equal(service.report('tenant-a', actor, '2026-04-03T00:00:00Z').population.affectedPercent, 30);
});

test('unseen tenant returns empty unavailable report', () => {
  const service = new ProvisionalConsumer();
  const report = service.report('tenant-b', {tenantId:'tenant-b', roles:['mock-leader']}, '2026-04-03T00:00:00Z');
  assert.deepEqual(report, {status: 'NO_APPROVED_SOURCE', compatibility:'PROVISIONAL_SYNTHETIC_ONLY', data:null});
});

test('cross-tenant import and view are denied, without mutation', () => {
  const service = new ProvisionalConsumer();
  expectFailure('TENANT_DENIED', () => service.ingest(valid, {tenantId:'tenant-b',roles:['mock-importer']}));
  expectFailure('TENANT_DENIED', () => service.report('tenant-a', {tenantId:'tenant-b',roles:['mock-leader']}, '2026-04-03T00:00:00Z'));
  assert.equal(service.report('tenant-a', {tenantId:'tenant-a',roles:['mock-leader']}, '2026-04-03T00:00:00Z').data, null);
});

test('unauthenticated and unpermitted mock roles are denied', () => {
  const service = new ProvisionalConsumer();
  expectFailure('UNAUTHENTICATED', () => service.ingest(valid, null));
  expectFailure('ROLE_DENIED', () => service.ingest(valid, {tenantId:'tenant-a',roles:['mock-leader']}));
  expectFailure('ROLE_DENIED', () => service.report('tenant-a', {tenantId:'tenant-a',roles:['mock-importer']}, '2026-04-03T00:00:00Z'));
});

test('live integration, rescore and ticket changes reject unconditionally', () => {
  const service = new ProvisionalConsumer();
  expectFailure('LIVE_CONNECTOR_FORBIDDEN', () => service.livePatchItQuery());
  expectFailure('RESCORE_FORBIDDEN', () => service.rescoreFinding());
  expectFailure('OPERATIONAL_MUTATION_FORBIDDEN', () => service.writePatchTicket());
});

test('unknown version and any real source reject fail-closed', () => {
  expectFailure('UNKNOWN_VERSION', () => validateProvisionalSnapshot(change(x => {x.schemaVersion='1.0.0';})));
  expectFailure('NON_SYNTHETIC_SOURCE', () => validateProvisionalSnapshot(change(x => {x.synthetic=false;})));
  expectFailure('NON_SYNTHETIC_SOURCE', () => validateProvisionalSnapshot(change(x => {x.sourceApp='PatchIt';})));
});

test('unknown method and injected fields reject, no mutation', () => {
  expectFailure('UNKNOWN_METHOD', () => validateProvisionalSnapshot(change(x => {x.population.methodId='not-approved';})));
  expectFailure('UNKNOWN_METRIC', () => validateProvisionalSnapshot(change(x => {x.population.complianceCertified=true;})));
  expectFailure('UNKNOWN_FIELDS', () => validateProvisionalSnapshot(change(x => {x.databaseUrl='postgres://secret';})));
});

test('missing, null, invalid and non-UTC cutoffs reject', () => {
  expectFailure('UNKNOWN_FIELDS', () => validateProvisionalSnapshot(change(x => {delete x.sourceCutoffUtc;})));
  expectFailure('INVALID_UTC', () => validateProvisionalSnapshot(change(x => {x.sourceCutoffUtc=null;})));
  expectFailure('INVALID_UTC', () => validateProvisionalSnapshot(change(x => {x.sourceCutoffUtc='2026-04-02T00:00:00+07:00';})));
  expectFailure('INVALID_UTC', () => validateProvisionalSnapshot(change(x => {x.sourceCutoffUtc='2026-02-30T00:00:00Z';})));
  expectFailure('INVALID_CUTOFF', () => validateProvisionalSnapshot(change(x => {x.sourceCutoffUtc='2025-12-31T00:00:00Z';})));
});

test('invalid window, negative, fractional, overflowing and inconsistent counts reject', () => {
  expectFailure('INVALID_WINDOW', () => validateProvisionalSnapshot(change(x => {x.periodEndUtc=x.periodStartUtc;})));
  expectFailure('INVALID_COUNTS', () => validateProvisionalSnapshot(change(x => {x.population.affectedAssets=11;})));
  expectFailure('INVALID_COUNTS', () => validateProvisionalSnapshot(change(x => {x.population.eligibleAssets=-1;})));
  expectFailure('INVALID_COUNTS', () => validateProvisionalSnapshot(change(x => {x.population.excludedAssets=0.4;})));
  expectFailure('INVALID_COUNTS', () => validateProvisionalSnapshot(change(x => {x.population.affectedAssets=9007199254740992;})));
});

test('oversized or malformed JSON rejects', () => {
  expectFailure('INVALID_SIZE', () => validateProvisionalSnapshot(' '.repeat(8193)));
  expectFailure('INVALID_JSON', () => validateProvisionalSnapshot('not json'));
});

test('reject bad tenant identifier, provenance and freshness configuration', () => {
  expectFailure('INVALID_ID', () => validateProvisionalSnapshot(change(x => {x.tenantId='../attack';})));
  expectFailure('INVALID_PROVENANCE', () => validateProvisionalSnapshot(change(x => {x.provenance={sourceFile:'secret'};})));
  const service = new ProvisionalConsumer(); service.ingest(valid, actor);
  expectFailure('INVALID_FRESHNESS_POLICY', () => service.report('tenant-a', actor, '2026-04-03T00:00:00Z', -1));
});

test('schema draft and required fields match the accepted synthetic fixture', () => {
  const schema = JSON.parse(readFileSync(new URL('./provisional.schema.json', import.meta.url), 'utf8'));
  assert.equal(schema.$schema, 'https://json-schema.org/draft/2020-12/schema');
  assert.deepEqual(new Set(schema.required), new Set(Object.keys(JSON.parse(valid))));
  assert.deepEqual(new Set(schema.properties.population.required), new Set(Object.keys(JSON.parse(valid).population)));
});

test('future source cutoff is not misrepresented as fresh', () => {
  const service = new ProvisionalConsumer(); service.ingest(valid, actor);
  const report = service.report('tenant-a', actor, '2026-04-01T00:00:00Z', 172800);
  assert.equal(report.sourceAgeSeconds, null);
  assert.equal(report.freshness, 'FUTURE_CUTOFF');
});

test('very small nonzero numerator is not rounded to a false zero', () => {
  const service = new ProvisionalConsumer();
  const tiny = change(x => {x.snapshotId='tiny'; x.population.eligibleAssets=Number.MAX_SAFE_INTEGER; x.population.affectedAssets=1;});
  service.ingest(tiny, actor);
  const report = service.report('tenant-a', actor, '2026-04-03T00:00:00Z');
  assert.ok(report.population.affectedPercent > 0);
  assert.ok(report.population.affectedPercent < 0.01);
});
