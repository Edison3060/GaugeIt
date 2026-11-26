import { ApiProblem } from './api';

type ReviewState = 'CANDIDATE' | 'REVIEWED';

type MappingSource = {
  snapshotId: string;
  sourceNamespace: 'PatchIt-mock';
  schemaVersion: 'gaugeit.patchit.provisional.0';
  producerRevision: string;
  digest: string;
  startUtc: string;
  endUtc: string;
  cutoffUtc: string;
  reportingTimezone: 'UTC';
  populationMethodId: 'distinct-eligible-assets-v0';
  affectedAssets: number;
  eligibleAssets: number;
  excludedAssets: number;
};

type Evidence = {
  signal: 'SYNTHETIC_AGGREGATE_POSTURE';
  directEvidence: 'UNAVAILABLE';
  exceptions: 'UNAVAILABLE';
  validationRequirement: 'REVIEW_REQUIRED' | 'DIRECT_CONTROL_TEST_REQUIRED';
};

export type Mapping = {
  reviewState: ReviewState;
  reviewedAtUtc: string | null;
  evidence: Evidence;
  source: MappingSource;
};

export type ControlReport = {
  key: { frameworkId: string; edition: string; controlId: string };
  mappings: Mapping[];
};

const rowLimit = 32;

function hasFields(value: unknown, ...fields: string[]): value is Record<string, unknown> {
  return value !== null && typeof value === 'object' && !Array.isArray(value)
    && Object.keys(value).length === fields.length
    && fields.every(field => Object.hasOwn(value, field));
}

function isReference(value: unknown, max: number): value is string {
  return typeof value === 'string' && value.length <= max && /^[A-Z0-9][A-Z0-9.-]*$/.test(value);
}

function isSourceId(value: unknown): value is string {
  return typeof value === 'string' && /^[A-Za-z0-9_-]{1,64}$/.test(value);
}

function isUtcInstant(value: unknown): value is string {
  if (typeof value !== 'string'
    || !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{1,9})?Z$/.test(value)) return false;
  const timestamp = new Date(value);
  return Number.isFinite(timestamp.getTime())
    && timestamp.toISOString().slice(0, 19) === value.slice(0, 19);
}

function isCount(value: unknown): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= 0;
}

function isSource(value: unknown): value is MappingSource {
  if (!hasFields(value, 'snapshotId', 'sourceNamespace', 'schemaVersion', 'producerRevision', 'digest',
    'startUtc', 'endUtc', 'cutoffUtc', 'reportingTimezone', 'populationMethodId',
    'affectedAssets', 'eligibleAssets', 'excludedAssets')) return false;
  const { startUtc, endUtc, cutoffUtc, affectedAssets, eligibleAssets, excludedAssets } = value;
  return isSourceId(value.snapshotId) && isSourceId(value.producerRevision)
    && value.sourceNamespace === 'PatchIt-mock' && value.schemaVersion === 'gaugeit.patchit.provisional.0'
    && typeof value.digest === 'string' && /^[a-f0-9]{64}$/.test(value.digest)
    && value.reportingTimezone === 'UTC' && value.populationMethodId === 'distinct-eligible-assets-v0'
    && isUtcInstant(startUtc) && isUtcInstant(endUtc) && isUtcInstant(cutoffUtc)
    && Date.parse(startUtc) < Date.parse(endUtc) && Date.parse(endUtc) <= Date.parse(cutoffUtc)
    && isCount(affectedAssets) && isCount(eligibleAssets) && isCount(excludedAssets)
    && affectedAssets > 0 && affectedAssets <= eligibleAssets;
}

function isMapping(value: unknown): value is Mapping {
  if (!hasFields(value, 'reviewState', 'reviewedAtUtc', 'evidence', 'source') || !isSource(value.source)) return false;
  const { reviewState, reviewedAtUtc, evidence } = value;
  if (!hasFields(evidence, 'signal', 'directEvidence', 'exceptions', 'validationRequirement')
    || evidence.signal !== 'SYNTHETIC_AGGREGATE_POSTURE'
    || evidence.directEvidence !== 'UNAVAILABLE' || evidence.exceptions !== 'UNAVAILABLE') return false;
  return reviewState === 'CANDIDATE' && reviewedAtUtc === null && evidence.validationRequirement === 'REVIEW_REQUIRED'
    || reviewState === 'REVIEWED' && isUtcInstant(reviewedAtUtc)
      && evidence.validationRequirement === 'DIRECT_CONTROL_TEST_REQUIRED';
}

function isControl(value: unknown): value is ControlReport {
  if (!hasFields(value, 'key', 'mappings') || !hasFields(value.key, 'frameworkId', 'edition', 'controlId')) return false;
  const { frameworkId, edition, controlId } = value.key;
  if (!isReference(frameworkId, 32) || !isReference(edition, 32) || !isReference(controlId, 24)
    || !Array.isArray(value.mappings) || value.mappings.length > rowLimit || !value.mappings.every(isMapping)) return false;
  return new Set(value.mappings.map(mapping => mapping.source.snapshotId)).size === value.mappings.length;
}

export function parseFrameworkReport(value: unknown): ControlReport[] | null {
  if (!hasFields(value, 'dataStatus', 'controls') || value.dataStatus !== 'SYNTHETIC_ADVISORY'
    || !Array.isArray(value.controls) || !value.controls.length || value.controls.length > rowLimit
    || !value.controls.every(isControl)) return null;
  const rows = value.controls.reduce((count, control) => count + Math.max(1, control.mappings.length), 0);
  const tuples = value.controls.map(({ key }) => [key.frameworkId, key.edition, key.controlId].join('/'));
  return rows <= rowLimit && new Set(tuples).size === tuples.length ? value.controls : null;
}

export async function readFrameworkReport(tenantId: string, signal: AbortSignal): Promise<ControlReport[]> {
  const response = await fetch(`/api/v1/tenants/${encodeURIComponent(tenantId)}/framework-report`, {
    credentials: 'same-origin', cache: 'no-store', signal,
  });
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  const controls = response.ok ? parseFrameworkReport(await response.json()) : null;
  if (!controls) throw new ApiProblem('offline');
  return controls;
}
