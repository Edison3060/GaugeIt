export const PROVISIONAL_VERSION = 'gaugeit.patchit.provisional.0';
export const PROVISIONAL_METHOD = 'distinct-eligible-assets-v0';
const MAX_BYTES = 8192;
const FIELDS = ['schemaVersion', 'sourceApp', 'synthetic', 'snapshotId', 'tenantId', 'periodStartUtc', 'periodEndUtc', 'sourceCutoffUtc', 'population', 'provenance'];
const POPULATION_FIELDS = ['methodId', 'eligibleAssets', 'affectedAssets', 'excludedAssets'];
const ID = /^[A-Za-z0-9_-]{1,64}$/;
const UTC = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z$/;

export class ContractError extends Error {
  constructor(code) {
    super(code);
    this.name = 'ContractError';
    this.code = code;
  }
}

function required(condition, code) {
  if (!condition) throw new ContractError(code);
}
function object(value) {
  return value !== null && typeof value === 'object' && !Array.isArray(value);
}
function exactKeys(value, keys, code) {
  required(object(value), code);
  required(Object.keys(value).length === keys.length && keys.every(key => Object.hasOwn(value, key)), code);
}
function utc(value) {
  required(typeof value === 'string' && UTC.test(value), 'INVALID_UTC');
  const parsed = new Date(value);
  required(Number.isFinite(parsed.getTime()) && parsed.toISOString().slice(0, 19) + 'Z' === value, 'INVALID_UTC');
  return parsed.getTime();
}
function positiveIdentifier(value) {
  return typeof value === 'string' && ID.test(value);
}
function integer(value) {
  return Number.isSafeInteger(value) && value >= 0;
}
function canonical(value) {
  if (Array.isArray(value)) return '[' + value.map(canonical).join(',') + ']';
  if (object(value)) return '{' + Object.keys(value).sort().map(key => JSON.stringify(key) + ':' + canonical(value[key])).join(',') + '}';
  return JSON.stringify(value);
}
function authorized(actor, role, tenantId) {
  required(object(actor) && positiveIdentifier(actor.tenantId) && Array.isArray(actor.roles), 'UNAUTHENTICATED');
  required(actor.tenantId === tenantId, 'TENANT_DENIED');
  required(actor.roles.includes(role), 'ROLE_DENIED');
}

export function validateProvisionalSnapshot(raw) {
  required(typeof raw === 'string' && Buffer.byteLength(raw, 'utf8') <= MAX_BYTES, 'INVALID_SIZE');
  let input;
  try { input = JSON.parse(raw); } catch { throw new ContractError('INVALID_JSON'); }
  exactKeys(input, FIELDS, 'UNKNOWN_FIELDS');
  required(input.schemaVersion === PROVISIONAL_VERSION, 'UNKNOWN_VERSION');
  required(input.sourceApp === 'PatchIt-mock' && input.synthetic === true, 'NON_SYNTHETIC_SOURCE');
  required(positiveIdentifier(input.snapshotId) && positiveIdentifier(input.tenantId), 'INVALID_ID');
  const start = utc(input.periodStartUtc);
  const end = utc(input.periodEndUtc);
  const cutoff = utc(input.sourceCutoffUtc);
  required(start < end, 'INVALID_WINDOW');
  required(cutoff >= start, 'INVALID_CUTOFF');
  exactKeys(input.population, POPULATION_FIELDS, 'UNKNOWN_METRIC');
  required(input.population.methodId === PROVISIONAL_METHOD, 'UNKNOWN_METHOD');
  const {eligibleAssets, affectedAssets, excludedAssets} = input.population;
  required(integer(eligibleAssets) && integer(affectedAssets) && integer(excludedAssets), 'INVALID_COUNTS');
  required(affectedAssets <= eligibleAssets, 'INVALID_COUNTS');
  exactKeys(input.provenance, ['producerRevision'], 'INVALID_PROVENANCE');
  required(positiveIdentifier(input.provenance.producerRevision), 'INVALID_PROVENANCE');
  return {snapshot: input, start, end, cutoff, canonical: canonical(input)};
}

export class ProvisionalConsumer {
  #snapshots = new Map();
  #windows = new Map();

  ingest(raw, actor) {
    const candidate = validateProvisionalSnapshot(raw);
    const snapshot = candidate.snapshot;
    authorized(actor, 'mock-importer', snapshot.tenantId);
    const key = snapshot.tenantId + '/' + snapshot.snapshotId;
    const previous = this.#snapshots.get(key);
    if (previous) {
      required(previous.canonical === candidate.canonical, 'SNAPSHOT_CONFLICT');
      return {outcome: 'duplicate', snapshotId: snapshot.snapshotId};
    }
    const windows = this.#windows.get(snapshot.tenantId) || [];
    required(windows.every(w => !(candidate.start < w.end && w.start < candidate.end)), 'OVERLAPPING_WINDOW');
    const stored = structuredClone(candidate);
    this.#snapshots.set(key, stored);
    this.#windows.set(snapshot.tenantId, [...windows, {start: candidate.start, end: candidate.end, key}]);
    return {outcome: 'imported', snapshotId: snapshot.snapshotId};
  }

  report(tenantId, actor, nowUtc, freshnessThresholdSeconds = null) {
    authorized(actor, 'mock-leader', tenantId);
    const now = utc(nowUtc);
    required(freshnessThresholdSeconds === null || integer(freshnessThresholdSeconds), 'INVALID_FRESHNESS_POLICY');
    const windows = this.#windows.get(tenantId) || [];
    if (windows.length === 0) return {status: 'NO_APPROVED_SOURCE', compatibility: 'PROVISIONAL_SYNTHETIC_ONLY', data: null};
    const newest = [...windows].sort((a, b) => b.end - a.end)[0];
    const item = this.#snapshots.get(newest.key);
    const {snapshot, cutoff} = item;
    const {eligibleAssets, affectedAssets, excludedAssets, methodId} = snapshot.population;
    const ageSeconds = now < cutoff ? null : Math.floor((now - cutoff) / 1000);
    const freshness = ageSeconds === null ? 'FUTURE_CUTOFF' : freshnessThresholdSeconds === null ? 'UNCLASSIFIED' : ageSeconds > freshnessThresholdSeconds ? 'STALE' : 'WITHIN_PROVISIONAL_THRESHOLD';
    return {
      status: 'PREVIEW_ONLY',
      compatibility: 'PROVISIONAL_SYNTHETIC_ONLY',
      sourceCutoffUtc: snapshot.sourceCutoffUtc,
      reportingWindow: {startUtc: snapshot.periodStartUtc, endUtc: snapshot.periodEndUtc},
      population: {eligibleAssets, affectedAssets, excludedAssets, methodId, affectedPercent: eligibleAssets === 0 ? null : (affectedAssets / eligibleAssets) * 100, units: 'distinct assets', rounding: 'unrounded floating-point percent; display precision unapproved'},
      sourceAgeSeconds: ageSeconds,
      freshness,
      complianceAssertion: null,
      riskConclusion: null
    };
  }

  livePatchItQuery() { throw new ContractError('LIVE_CONNECTOR_FORBIDDEN'); }
  rescoreFinding() { throw new ContractError('RESCORE_FORBIDDEN'); }
  writePatchTicket() { throw new ContractError('OPERATIONAL_MUTATION_FORBIDDEN'); }
}
