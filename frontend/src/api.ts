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
  const body = new URLSearchParams({ username, password });
  let response: Response;
  try {
    response = await fetch('/login', {
      method: 'POST', credentials: 'same-origin', cache: 'no-store',
      headers: { [csrf.headerName]: csrf.token, 'Content-Type': 'application/x-www-form-urlencoded' },
      body
    });
  } catch {
    throw new ApiProblem('offline');
  }
  if (response.status === 403) throw new ApiProblem('forbidden');
  const identity = await readSession();
  if (!identity) throw new Error('Invalid username or password.');
  return identity;
}

export async function signOut(): Promise<void> {
  const csrf = await csrfToken();
  let response: Response;
  try {
    response = await fetch('/logout', {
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

const warningMessages = {
  SYNTHETIC_ONLY: 'Synthetic fixture. These figures are for import review only.',
  REPORT_TIME_UNAVAILABLE: 'The source did not provide a report generation time.',
  FRESHNESS_UNASSESSED: 'Source freshness has not been assessed.',
  ZERO_DENOMINATOR: 'The affected percentage is unavailable because no assets were eligible.',
  DUPLICATE: 'This file was already imported.',
  CONFLICT: 'A different file already uses this snapshot ID.',
  INVALID_SIZE: 'Choose a non-empty JSON file of up to 8 KiB.',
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
    && value.sourceNamespace === 'PatchIt-mock' && value.reportingTimezone === 'UTC'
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
  if (!isObject(result) || !Array.isArray(result.warnings) || result.warnings.length === 0
      || result.warnings.length > 4) throw new ApiProblem('offline');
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
