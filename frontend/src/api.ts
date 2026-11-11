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
