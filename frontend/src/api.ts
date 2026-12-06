export type SessionView = {
  username: string;
  tenantId: string;
  role: 'CISO' | 'REVIEWER' | 'BOARD_VIEWER';
  source: 'SERVER_SESSION';
};

export class ApiProblem extends Error {
  constructor(public readonly kind: 'forbidden' | 'offline') {
    super(kind === 'forbidden' ? 'Access is not permitted.' : 'Service unavailable. Please retry.');
  }
}

const options: RequestInit = { credentials: 'same-origin', cache: 'no-store' };

function isSession(input: unknown): input is SessionView {
  if (!input || typeof input !== 'object') return false;
  const value = input as Record<string, unknown>;
  return typeof value.username === 'string'
    && typeof value.tenantId === 'string'
    && /^[a-f0-9]{8}-[a-f0-9-]{27,}$/.test(value.tenantId)
    && ['CISO', 'REVIEWER', 'BOARD_VIEWER'].includes(String(value.role))
    && value.source === 'SERVER_SESSION';
}

export async function readSession(): Promise<SessionView | null> {
  let response: Response;
  try {
    response = await fetch('/api/v1/auth/session', options);
  } catch {
    throw new ApiProblem('offline');
  }
  if (response.status === 401) return null;
  if (response.status === 403) throw new ApiProblem('forbidden');
  if (!response.ok) throw new ApiProblem('offline');
  try {
    const json: unknown = await response.json();
    if (!isSession(json)) throw new ApiProblem('forbidden');
    return json;
  } catch (error) {
    if (error instanceof ApiProblem) throw error;
    throw new ApiProblem('offline');
  }
}

async function csrfToken(): Promise<{ headerName: string; token: string }> {
  let response: Response;
  try {
    response = await fetch('/api/v1/auth/csrf', options);
  } catch {
    throw new ApiProblem('offline');
  }
  if (!response.ok) throw new ApiProblem('offline');
  let data: unknown;
  try { data = await response.json(); } catch { throw new ApiProblem('offline'); }
  if (!data || typeof data !== 'object') throw new ApiProblem('offline');
  const v = data as Record<string, unknown>;
  if (v.headerName !== 'X-CSRF-TOKEN' || typeof v.token !== 'string' || v.token.length < 16) {
    throw new ApiProblem('offline');
  }
  return { headerName: v.headerName, token: v.token };
}

export async function signIn(username: string, password: string): Promise<SessionView> {
  const csrf = await csrfToken();
  let response: Response;
  try {
    response = await fetch('/api/v1/auth/login', {
      method: 'POST', credentials: 'same-origin', cache: 'no-store',
      headers: { [csrf.headerName]: csrf.token, 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify({ username, password })
    });
  } catch {
    throw new ApiProblem('offline');
  }
  if (response.status === 403) throw new ApiProblem('forbidden');
  if (response.status === 401) throw new Error('Invalid username or password.');
  if (!response.ok) throw new ApiProblem('offline');
  const identity = await readSession();
  if (!identity) throw new Error('Invalid username or password.');
  return identity;
}

export async function signUp(payload: {
  email: string;
  password: string;
  displayName?: string;
  organizationName?: string;
}): Promise<SessionView> {
  const csrf = await csrfToken();
  let response: Response;
  try {
    response = await fetch('/api/v1/auth/register', {
      method: 'POST', credentials: 'same-origin', cache: 'no-store',
      headers: { [csrf.headerName]: csrf.token, 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify(payload)
    });
  } catch {
    throw new ApiProblem('offline');
  }
  if (!response.ok) {
    let msg = 'Registration failed.';
    try {
      const err = (await response.json()) as { error?: string };
      if (err.error) msg = err.error;
    } catch {
      // ignore non-json
    }
    throw new Error(msg);
  }
  const identity = await readSession();
  if (!identity) throw new Error('Account created, but session could not be established.');
  return identity;
}

export async function signOut(): Promise<void> {
  const csrf = await csrfToken();
  let response: Response;
  try {
    response = await fetch('/api/v1/auth/logout', {
      method: 'POST', credentials: 'same-origin', cache: 'no-store',
      headers: { [csrf.headerName]: csrf.token }
    });
  } catch {
    throw new ApiProblem('offline');
  }
  if (!response.ok && !response.redirected && response.status !== 302) {
    throw new ApiProblem(response.status === 403 ? 'forbidden' : 'offline');
  }
}

type SnapshotFacts = {
  snapshotId: string;
  sourceNamespace: string;
  sourceSchemaVersion: string;
  producerRevision: string;
  sourceDigest: string;
  reportingStartUtc: string;
  reportingEndUtc: string;
  sourceCutoffUtc: string;
  ingestedAt: string;
  populationMethodId: string;
  affectedAssets: number;
  eligibleAssets: number;
  excludedAssets: number;
  affectedPercent: number | null;
};

export type ExecutiveSnapshotSummary = {
  snapshotId: string;
  sourceNamespace: string;
  sourceSchemaVersion: string;
  synthetic: boolean;
  reportingStartUtc: string;
  reportingEndUtc: string;
  sourceCutoffUtc: string;
  ingestedAt: string;
  eligibleAssets: number;
  affectedAssets: number;
  excludedAssets: number;
  affectedPercent: number | null;
  ticketPopulation: number | null;
  ticketsOpen: number | null;
  ticketsVerifiedResolved: number | null;
  ticketsSlaEvaluated: number | null;
  ticketsSlaBreached: number | null;
  openCritical: number | null;
  openHigh: number | null;
  openMedium: number | null;
  openLow: number | null;
  openInfo: number | null;
  riskAccepted: number | null;
  reopenedInPeriod: number | null;
  meanResolutionSeconds: number | null;
};

export type ExecutiveDashboardData = {
  tenantId: string;
  organizationName: string;
  snapshots: ExecutiveSnapshotSummary[];
};

export type ControlMappingItem = {
  mappingId: string;
  snapshotId: string;
  frameworkId: string;
  frameworkVersion: string;
  controlId: string;
  reviewState: 'CANDIDATE' | 'REVIEWED';
  reviewerRef: string | null;
  reviewedAt: string | null;
  limitations: string;
};

export async function loadExecutiveDashboard(tenantId: string): Promise<ExecutiveDashboardData> {
  const response = await fetch(`/api/v1/tenants/${encodeURIComponent(tenantId)}/executive-dashboard`, options);
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  if (!response.ok) throw new ApiProblem('offline');
  return (await response.json()) as ExecutiveDashboardData;
}

export async function listControlMappings(tenantId: string): Promise<ControlMappingItem[]> {
  const response = await fetch(`/api/v1/tenants/${encodeURIComponent(tenantId)}/controls`, options);
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  if (!response.ok) throw new ApiProblem('offline');
  return (await response.json()) as ControlMappingItem[];
}

export async function createControlMapping(
  tenantId: string,
  payload: {
    snapshotId: string;
    frameworkId: string;
    frameworkVersion: string;
    controlId: string;
    limitations: string;
    reviewed: boolean;
  },
): Promise<ControlMappingItem> {
  const csrf = await csrfToken();
  const response = await fetch(`/api/v1/tenants/${encodeURIComponent(tenantId)}/controls`, {
    ...options,
    method: 'POST',
    headers: { [csrf.headerName]: csrf.token, 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify(payload),
  });
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  if (!response.ok) throw new Error('Unable to save control mapping.');
  return (await response.json()) as ControlMappingItem;
}

export function executiveBriefUrl(tenantId: string): string {
  return `/api/v1/tenants/${encodeURIComponent(tenantId)}/executive-brief`;
}

const warningMessages = {
  SYNTHETIC_ONLY: 'Synthetic fixture. These figures are for import review only.',
  REPORT_TIME_UNAVAILABLE: 'The source did not provide a report generation time.',
  FRESHNESS_UNASSESSED: 'Source freshness has not been assessed.',
  ZERO_DENOMINATOR: 'The affected percentage is unavailable because no assets were eligible.',
  DUPLICATE: 'This file was already imported.',
  CONFLICT: 'A different file already uses this snapshot ID.',
  INVALID_SIZE: 'Choose a non-empty JSON file of up to 256 KiB.',
  INVALID_JSON: 'The file is not valid single-document JSON.',
  INVALID_FIELDS: 'Required source values are missing or the file contains unsupported fields.',
  INVALID_COUNTS: 'The source asset counts are invalid.',
  INCOMPLETE_CUTOFF: 'The source cutoff does not cover the complete reporting period.',
  OVERLAPPING_WINDOW: 'The reporting period overlaps an existing snapshot.',
  CUTOFF_REGRESSION: 'The source cutoff is out of order with an existing reporting period.',
} as const;

export type ImportReview = {
  accepted: number;
  skipped: number;
  invalid: number;
  warnings: string[];
  snapshot: SnapshotFacts | null;
};

function isObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

function isAssetCount(value: unknown): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= 0;
}

function isSnapshotFacts(value: unknown): value is SnapshotFacts {
  if (!isObject(value)) return false;
  const fields = ['snapshotId', 'sourceNamespace', 'sourceSchemaVersion', 'producerRevision',
    'sourceDigest', 'reportingStartUtc', 'reportingEndUtc', 'sourceCutoffUtc', 'ingestedAt',
    'populationMethodId'];
  return fields.every(field => typeof value[field] === 'string' && value[field].length > 0)
    && (value.sourceNamespace === 'PatchIt-mock' || value.sourceNamespace === 'PatchIt')
    && value.reportingTimezone === 'UTC'
    && value.freshness === 'UNASSESSED' && value.producerReportAtUtc === null
    && isAssetCount(value.affectedAssets) && isAssetCount(value.eligibleAssets)
    && isAssetCount(value.excludedAssets) && value.affectedAssets <= value.eligibleAssets
    && (value.eligibleAssets === 0 ? value.affectedPercent === null
      : typeof value.affectedPercent === 'number' && Number.isFinite(value.affectedPercent)
        && value.affectedPercent >= 0 && value.affectedPercent <= 100);
}

export async function submitImport(tenantId: string, file: File): Promise<ImportReview> {
  const csrf = await csrfToken();
  const response = await fetch(`/api/v1/tenants/${encodeURIComponent(tenantId)}/imports`, {
    ...options, method: 'POST', headers: {
      [csrf.headerName]: csrf.token, 'Content-Type': 'application/json',
    }, body: file,
  });
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  if (![200, 400, 409, 413].includes(response.status)) throw new ApiProblem('offline');
  const result: unknown = await response.json();
  if (!isObject(result) || !Array.isArray(result.warnings) || result.warnings.length > 4) {
    throw new ApiProblem('offline');
  }
  const accepted = response.status === 200 && result.outcome === 'IMPORTED';
  const skipped = response.status === 200 && result.outcome === 'DUPLICATE';
  const invalid = (response.status === 400 || response.status === 413) && result.outcome === 'INVALID'
    || response.status === 409 && result.outcome === 'CONFLICT';
  if ((!accepted && !skipped && !invalid) || result.accepted !== Number(accepted)
    || result.skipped !== Number(skipped) || result.invalid !== Number(invalid)) {
    throw new ApiProblem('offline');
  }
  const snapshot = result.snapshot;
  if (accepted ? !isSnapshotFacts(snapshot) : snapshot !== null) throw new ApiProblem('offline');
  const warnings = result.warnings.map((code: unknown) =>
    typeof code === 'string' && Object.hasOwn(warningMessages, code)
      ? warningMessages[code as keyof typeof warningMessages] : 'The source file was rejected.');
  return { accepted: Number(accepted), skipped: Number(skipped), invalid: Number(invalid),
    warnings, snapshot: isSnapshotFacts(snapshot) ? snapshot : null };
}

export type TrendCadence = 'MONTHLY' | 'QUARTERLY';

export const trendGapLabels = {
  MISSING_WINDOW: 'Missing period',
  UNALIGNED_WINDOW: 'Source window does not match the calendar period',
  OVERLAPPING_WINDOWS: 'Overlapping source windows',
  INCOMPLETE_CUTOFF: 'Incomplete source cutoff',
  CUTOFF_REGRESSION: 'Source cutoff is out of order',
  CANDIDATE_LIMIT: 'Too many source windows to verify',
} as const;

type TrendTickets = {
  methodId: string;
  populationAtCutoff: number;
  openAtCutoff: number;
  verifiedResolvedInWindow: number;
  slaEvaluatedAtCutoff: number;
  slaBreachedAtCutoff: number;
  slaBreachPercent: number | null;
};

export const mttrMethods = {
  'synthetic-import-to-verified-v1': 'Import to independent verification',
  'synthetic-triage-to-verified-v1': 'Triage to independent verification',
} as const;

export const mttrCohortLabels = {
  'synthetic-all-verified-v1': 'All verified resolutions',
  'synthetic-standard-verified-v1': 'Standard-workflow verified resolutions',
} as const;


export const mttrComparisonLabels = {
  AVAILABLE: 'Comparable windows',
  ZERO_BASELINE: 'Percentage unavailable because the previous mean was zero',
  NO_PREVIOUS_WINDOW: 'No adjacent observed period',
  MISSING_BASELINE_MTTR: 'Previous period has no MTTR evidence',
  METHOD_CHANGED: 'Different duration methods',
  COHORT_CHANGED: 'Different resolution cohorts',
  POLICY_CHANGED: 'Different policy revisions',
  NO_RESOLVED_TICKETS: 'One or both cohorts have no verified resolutions',
} as const;

type TrendMttr = {
  methodId: keyof typeof mttrMethods;
  cohortId: keyof typeof mttrCohortLabels;
  policyRevision: 'synthetic-policy-v1' | 'synthetic-policy-v2';
  totalResolutionSeconds: number;
  resolvedTickets: number;
  meanSeconds: number | null;
};

type MttrComparison = {
  status: keyof typeof mttrComparisonLabels;
  absoluteChangeSeconds: number | null;
  percentChange: number | null;
};

type TrendObservation = Pick<SnapshotFacts,
  'snapshotId' | 'sourceSchemaVersion' | 'producerRevision' | 'sourceDigest' |
  'sourceCutoffUtc' | 'populationMethodId' | 'eligibleAssets' | 'affectedAssets' |
  'excludedAssets' | 'affectedPercent'> & { tickets: TrendTickets | null; mttr?: TrendMttr | null };

export type TrendBucket = { startUtc: string; endUtc: string } & (
  | { status: 'OBSERVED'; observation: TrendObservation; mttrComparison?: MttrComparison | null }
  | { status: keyof typeof trendGapLabels; observation: null; mttrComparison?: null }
);

export type TrendFreshness = {
  status: 'WITHIN_THRESHOLD' | 'STALE' | 'NO_OBSERVATION' | 'MISSING_IMPORT_TIME' | 'INVALID_TIME_ORDER';
  asOfUtc: string;
  sourceCutoffUtc: string | null;
  importedAtUtc: string | null;
  sourceAgeSeconds: number | null;
  importAgeSeconds: number | null;
  staleAfterSeconds: number;
};

export type TrendSeries = {
  year: number;
  cadence: TrendCadence;
  buckets: TrendBucket[];
  freshness: TrendFreshness | null;
};

function isPercent(value: unknown, denominator: number): boolean {
  return denominator === 0 ? value === null :
    typeof value === 'number' && Number.isFinite(value) && value >= 0 && value <= 100;
}

function isTrendTickets(value: unknown): value is TrendTickets {
  if (!isObject(value) || value.methodId !== 'synthetic-distinct-ticket-window-v1') return false;
  const { populationAtCutoff, openAtCutoff, verifiedResolvedInWindow, slaEvaluatedAtCutoff,
    slaBreachedAtCutoff, slaBreachPercent } = value;
  return isAssetCount(populationAtCutoff) && isAssetCount(openAtCutoff)
    && isAssetCount(verifiedResolvedInWindow) && isAssetCount(slaEvaluatedAtCutoff)
    && isAssetCount(slaBreachedAtCutoff) && openAtCutoff <= populationAtCutoff
    && verifiedResolvedInWindow <= populationAtCutoff && slaEvaluatedAtCutoff <= populationAtCutoff
    && slaBreachedAtCutoff <= slaEvaluatedAtCutoff && isPercent(slaBreachPercent, slaEvaluatedAtCutoff);
}

function isFiniteNumber(value: unknown): value is number {
  return typeof value === 'number' && Number.isFinite(value);
}

function isTrendMttr(value: unknown, verified: number): value is TrendMttr {
  if (!isObject(value)) return false;
  const { methodId, cohortId, policyRevision, totalResolutionSeconds, resolvedTickets, meanSeconds } = value;
  return typeof methodId === 'string' && Object.hasOwn(mttrMethods, methodId)
    && typeof cohortId === 'string' && Object.hasOwn(mttrCohortLabels, cohortId)
    && (policyRevision === 'synthetic-policy-v1' || policyRevision === 'synthetic-policy-v2')
    && isAssetCount(totalResolutionSeconds) && isAssetCount(resolvedTickets) && resolvedTickets <= verified
    && (cohortId !== 'synthetic-all-verified-v1' || resolvedTickets === verified)
    && (resolvedTickets === 0 ? totalResolutionSeconds === 0 && meanSeconds === null
      : isFiniteNumber(meanSeconds) && meanSeconds >= 0 && meanSeconds <= totalResolutionSeconds);
}

function isMttrComparison(value: unknown): value is MttrComparison {
  if (!isObject(value)) return false;
  const { status, absoluteChangeSeconds, percentChange } = value;
  if (typeof status !== 'string' || !Object.hasOwn(mttrComparisonLabels, status)) return false;
  if (status === 'AVAILABLE') return isFiniteNumber(absoluteChangeSeconds) && isFiniteNumber(percentChange);
  if (status === 'ZERO_BASELINE') return isFiniteNumber(absoluteChangeSeconds) && percentChange === null;
  return absoluteChangeSeconds === null && percentChange === null;
}

function isTrendObservation(value: unknown, endUtc: string): value is TrendObservation {
  if (!isObject(value)) return false;
  const { snapshotId, producerRevision, sourceDigest, sourceCutoffUtc, sourceSchemaVersion,
    eligibleAssets, affectedAssets, excludedAssets, affectedPercent, populationMethodId, tickets, mttr } = value;
  return typeof snapshotId === 'string' && snapshotId.length > 0 && snapshotId.length <= 128
    && typeof producerRevision === 'string' && producerRevision.length > 0 && producerRevision.length <= 128
    && typeof sourceDigest === 'string' && /^[a-f0-9]{64}$/.test(sourceDigest)
    && typeof sourceCutoffUtc === 'string' && sourceCutoffUtc.endsWith('Z')
    && Date.parse(sourceCutoffUtc) >= Date.parse(endUtc)
    && populationMethodId === 'distinct-eligible-assets-v0'
    && isAssetCount(eligibleAssets) && isAssetCount(affectedAssets) && isAssetCount(excludedAssets)
    && affectedAssets <= eligibleAssets && isPercent(affectedPercent, eligibleAssets)
    && (sourceSchemaVersion === 'gaugeit.patchit.provisional.0' && tickets === null && mttr == null
      || sourceSchemaVersion === 'gaugeit.patchit.provisional.1' && isTrendTickets(tickets) && mttr == null
      || sourceSchemaVersion === 'gaugeit.patchit.provisional.2' && isTrendTickets(tickets)
        && isTrendMttr(mttr, tickets.verifiedResolvedInWindow));
}

function calendarBoundary(year: number, monthIndex: number): string {
  const boundaryYear = String(year + Math.floor(monthIndex / 12)).padStart(4, '0');
  const month = String(monthIndex % 12 + 1).padStart(2, '0');
  return `${boundaryYear}-${month}-01T00:00:00Z`;
}

function isTrendBucket(value: unknown, startUtc: string, endUtc: string): value is TrendBucket {
  if (!isObject(value) || value.startUtc !== startUtc || value.endUtc !== endUtc) return false;
  if (value.status === 'OBSERVED') {
    return isTrendObservation(value.observation, endUtc)
      && (value.observation.mttr ? isMttrComparison(value.mttrComparison) : value.mttrComparison == null);
  }
  return typeof value.status === 'string' && Object.hasOwn(trendGapLabels, value.status)
    && value.observation === null && value.mttrComparison == null;
}

function isUtcInstant(value: unknown): value is string {
  return typeof value === 'string' && value.endsWith('Z') && Number.isFinite(Date.parse(value));
}

function isTrendFreshness(value: unknown, buckets: TrendBucket[]): value is TrendFreshness {
  if (!isObject(value)) return false;
  const { status, asOfUtc, sourceCutoffUtc, importedAtUtc, sourceAgeSeconds, importAgeSeconds, staleAfterSeconds } = value;
  const latest = buckets.filter(bucket => bucket.status === 'OBSERVED').at(-1);
  if (!isUtcInstant(asOfUtc) || !isAssetCount(staleAfterSeconds) || staleAfterSeconds === 0
    || sourceCutoffUtc !== (latest?.observation?.sourceCutoffUtc ?? null)) return false;
  const agesUnavailable = sourceAgeSeconds === null && importAgeSeconds === null;
  if (status === 'NO_OBSERVATION') return !latest && importedAtUtc === null && agesUnavailable;
  if (!latest) return false;
  if (status === 'MISSING_IMPORT_TIME') return importedAtUtc === null && agesUnavailable;
  if (!isUtcInstant(importedAtUtc)) return false;
  if (status === 'INVALID_TIME_ORDER') return agesUnavailable;
  return isUtcInstant(sourceCutoffUtc) && Date.parse(sourceCutoffUtc) <= Date.parse(importedAtUtc)
    && Date.parse(importedAtUtc) <= Date.parse(asOfUtc)
    && isAssetCount(sourceAgeSeconds) && isAssetCount(importAgeSeconds) && importAgeSeconds <= sourceAgeSeconds
    && (status === 'STALE' && sourceAgeSeconds >= staleAfterSeconds
      || status === 'WITHIN_THRESHOLD' && sourceAgeSeconds < staleAfterSeconds);
}

export async function readTrend(tenantId: string, year: number, cadence: TrendCadence,
    signal: AbortSignal): Promise<TrendSeries> {
  const query = new URLSearchParams({ year: String(year), cadence });
  const response = await fetch(`/api/v1/tenants/${encodeURIComponent(tenantId)}/trends?${query}`,
    { ...options, signal });
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  if (!response.ok) throw new ApiProblem('offline');
  const result: unknown = await response.json();
  const months = cadence === 'MONTHLY' ? 1 : 3;
  if (!isObject(result) || result.year !== year || result.cadence !== cadence
      || result.dataStatus !== 'SYNTHETIC_NOT_APPROVED'
      || !Array.isArray(result.buckets) || result.buckets.length !== 12 / months) {
    throw new ApiProblem('offline');
  }
  const buckets = result.buckets.filter((bucket, index): bucket is TrendBucket =>
    isTrendBucket(bucket, calendarBoundary(year, index * months), calendarBoundary(year, (index + 1) * months)));
  if (buckets.length !== result.buckets.length) throw new ApiProblem('offline');
  const freshness = result.freshness;
  if (freshness !== undefined && !isTrendFreshness(freshness, buckets)) throw new ApiProblem('offline');
  return { year, cadence, buckets, freshness: freshness ?? null };
}

export const dashboardMetricLabels = {
  AFFECTED_ASSETS: 'Affected distinct assets',
  SLA_BREACHES: 'SLA breached tickets',
  VERIFIED_RESOLUTIONS: 'Independently verified resolutions',
} as const;

export const dashboardSource = 'PatchIt-mock';
export type DashboardMetric = keyof typeof dashboardMetricLabels;
export type DashboardQuery = {
  year: number;
  quarter: number;
  source: typeof dashboardSource;
  metric: DashboardMetric;
};

export async function readDashboardQuarter(tenantId: string, selection: DashboardQuery, signal: AbortSignal) {
  const { year, quarter, source, metric } = selection;
  const query = new URLSearchParams({ year: String(year), quarter: String(quarter), source, metric });
  const response = await fetch(`/api/v1/tenants/${encodeURIComponent(tenantId)}/dashboard?${query}`,
    { ...options, signal });
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  if (!response.ok) throw new ApiProblem('offline');
  const data: unknown = await response.json();
  if (!isObject(data) || data.tenantId !== tenantId || data.year !== year || data.quarter !== quarter
    || data.source !== source || data.metric !== metric || data.dataStatus !== 'SYNTHETIC_NOT_APPROVED'
    || !isTrendBucket(data.period, calendarBoundary(year, (quarter - 1) * 3), calendarBoundary(year, quarter * 3))
    || !isTrendFreshness(data.freshness, [data.period])) throw new ApiProblem('offline');

  const observation = data.period.observation;
  const expectedCount = {
    AFFECTED_ASSETS: observation?.affectedAssets,
    SLA_BREACHES: observation?.tickets?.slaBreachedAtCutoff,
    VERIFIED_RESOLUTIONS: observation?.tickets?.verifiedResolvedInWindow,
  }[metric] ?? null;
  if (data.selectedCount !== expectedCount) throw new ApiProblem('offline');
  return { period: data.period, freshness: data.freshness, selectedCount: expectedCount };
}

export type ReportRevision = {
  revisionId: string;
  templateRevision: number;
  sha256: string;
  createdAt: string;
  reviewedAt: string | null;
};

export function reportArchivePath(tenantId: string) {
  return `/api/v1/tenants/${encodeURIComponent(tenantId)}/executive-report-revisions`;
}

function isReportRevision(value: unknown): value is ReportRevision {
  const instant = (v: unknown) => typeof v === 'string' && v.endsWith('Z') && Number.isFinite(Date.parse(v));
  return isObject(value)
    && typeof value.revisionId === 'string'
    && /^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/.test(value.revisionId)
    && typeof value.sha256 === 'string' && /^[a-f0-9]{64}$/.test(value.sha256)
    && typeof value.templateRevision === 'number' && Number.isInteger(value.templateRevision)
    && value.templateRevision > 0 && instant(value.createdAt)
    && (value.reviewedAt === null || instant(value.reviewedAt));
}

export async function readReportRevisions(tenantId: string, period: URLSearchParams, signal: AbortSignal) {
  const response = await fetch(`${reportArchivePath(tenantId)}?${period}`, { ...options, signal });
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  if (!response.ok) throw new ApiProblem('offline');
  const data: unknown = await response.json();
  if (!Array.isArray(data) || data.length > 100 || !data.every(isReportRevision)) {
    throw new ApiProblem('offline');
  }
  return data;
}

export async function writeReportRevision(tenantId: string, period: URLSearchParams, revision?: ReportRevision) {
  const csrf = await csrfToken();
  const url = revision
    ? `${reportArchivePath(tenantId)}/${revision.revisionId}/review?sha256=${revision.sha256}`
    : `${reportArchivePath(tenantId)}?${period}`;
  const response = await fetch(url, { ...options, method: 'POST', headers: { [csrf.headerName]: csrf.token } });
  if (response.status === 401 || response.status === 403) throw new ApiProblem('forbidden');
  if (response.status === 422) throw new Error('No report can be staged from the selected evidence.');
  if (response.status === 409) throw new Error('The archive could not accept this action. Reload the quarter.');
  if (!response.ok) throw new ApiProblem('offline');
}
