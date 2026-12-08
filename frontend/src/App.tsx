import { useCallback, useEffect, useState } from 'react';
import { Link, Navigate, Route, Routes, useNavigate } from 'react-router';
import { ApiProblem, readSession, signIn, signOut, signUp, type SessionView } from './api';
import { AppShell } from './components/AppShell';
import { Login } from './pages/Login';
import { Register } from './pages/Register';
import { Imports } from './pages/Imports';
import { Trends } from './pages/Trends';
import { AssetRiskPage } from './pages/AssetRisk';
import { Controls } from './pages/Controls';
import { Dashboard } from './pages/Dashboard';
import { ExecutiveWorkspace } from './pages/ExecutiveWorkspace';
import { Reports } from './pages/Reports';

type AuthState =
  | { kind: 'checking' | 'anonymous' | 'forbidden' | 'offline' }
  | { kind: 'authenticated'; session: SessionView };

export function App() {
  const [auth, setAuth] = useState<AuthState>({ kind: 'checking' });
  const [logoutError, setLogoutError] = useState('');
  const navigate = useNavigate();

  const refresh = useCallback(async () => {
    setAuth({ kind: 'checking' });
    try {
      const session = await readSession();
      setAuth(session ? { kind: 'authenticated', session } : { kind: 'anonymous' });
    } catch (reason) {
      setAuth({ kind: reason instanceof ApiProblem ? reason.kind : 'offline' });
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  async function login(username: string, password: string): Promise<void> {
    const session = await signIn(username, password);
    setAuth({ kind: 'authenticated', session });
    navigate('/dashboard', { replace: true });
  }

  async function register(payload: {
    email: string;
    password: string;
    displayName?: string;
    organizationName?: string;
  }): Promise<void> {
    const session = await signUp(payload);
    setAuth({ kind: 'authenticated', session });
    navigate('/dashboard', { replace: true });
  }

  async function logout() {
    setLogoutError('');
    try {
      await signOut();
      setAuth({ kind: 'anonymous' });
      navigate('/sign-in', { replace: true });
    } catch {
      setLogoutError('Sign-out could not be confirmed. Please retry.');
    }
  }

  const protectedView = (content: React.ReactNode) => {
    if (auth.kind === 'checking') {
      return (
        <main id="main" role="status" className="min-h-screen flex items-center justify-center bg-bg-app text-text-default p-4">
          <div className="w-full max-w-md bg-bg-card rounded-xl shadow-sm border border-border-default p-6 md:p-8 text-center text-sm text-text-muted">
            Checking your session…
          </div>
        </main>
      );
    }
    if (auth.kind === 'offline') {
      return (
        <main id="main" className="min-h-screen flex items-center justify-center bg-bg-app text-text-default p-4">
          <div className="w-full max-w-md bg-bg-card rounded-xl shadow-sm border border-border-default p-6 md:p-8 text-center flex flex-col items-center gap-4">
            <h1 className="text-xl font-bold text-text-strong tracking-tight">Service unavailable</h1>
            <p role="alert" className="bg-danger-soft border border-danger/30 text-danger rounded-lg p-3 text-sm font-medium w-full m-0">
              Cannot verify the server session. No posture data is displayed.
            </p>
            <button
              type="button"
              onClick={() => void refresh()}
              className="w-full bg-primary text-white rounded-lg px-4 py-2.5 text-sm font-semibold hover:bg-primary-hover transition-colors"
            >
              Retry connection
            </button>
          </div>
        </main>
      );
    }
    if (auth.kind === 'forbidden') {
      return (
        <main id="main" className="min-h-screen flex items-center justify-center bg-bg-app text-text-default p-4">
          <div className="w-full max-w-md bg-bg-card rounded-xl shadow-sm border border-border-default p-6 md:p-8 text-center flex flex-col items-center gap-4">
            <h1 className="text-xl font-bold text-text-strong tracking-tight">Access forbidden</h1>
            <p role="alert" className="bg-danger-soft border border-danger/30 text-danger rounded-lg p-3 text-sm font-medium w-full m-0">
              Your account is not authorized. No posture data is displayed.
            </p>
            <Link
              to="/sign-in"
              className="w-full bg-primary text-white rounded-lg px-4 py-2.5 text-sm font-semibold hover:bg-primary-hover transition-colors text-center no-underline"
            >
              Sign in
            </Link>
          </div>
        </main>
      );
    }
    if (auth.kind !== 'authenticated') return <Navigate to="/sign-in" replace />;
    return <AppShell session={auth.session} onLogout={logout}>
      {logoutError && <p role="alert">{logoutError}</p>}
      {content}
    </AppShell>;
  };

  return <Routes>
    <Route path="/" element={<Navigate to="/dashboard" replace />} />
    <Route path="/sign-in" element={auth.kind === 'authenticated'
      ? <Navigate to="/dashboard" replace />
      : <Login onLogin={login} />} />
    <Route path="/login" element={auth.kind === 'authenticated'
      ? <Navigate to="/dashboard" replace />
      : <Login onLogin={login} />} />
    <Route path="/register" element={auth.kind === 'authenticated'
      ? <Navigate to="/dashboard" replace />
      : <Register onRegister={register} />} />
    <Route path="/dashboard" element={protectedView(auth.kind === 'authenticated'
      ? (auth.session.username.includes('@')
        ? <ExecutiveWorkspace key={`${auth.session.tenantId}-dashboard`} tenantId={auth.session.tenantId} section="dashboard" />
        : <Dashboard key={auth.session.tenantId} tenantId={auth.session.tenantId} />)
      : null)} />
    <Route path="/trends" element={protectedView(auth.kind === 'authenticated'
      ? (auth.session.username.includes('@')
        ? <ExecutiveWorkspace key={`${auth.session.tenantId}-trends`} tenantId={auth.session.tenantId} section="trends" />
        : <Trends key={auth.session.tenantId} tenantId={auth.session.tenantId} />)
      : null)} />
    <Route path="/asset-risk" element={protectedView(auth.kind === 'authenticated' && auth.session.role === 'CISO'
      ? (auth.session.username.includes('@')
        ? <ExecutiveWorkspace key={`${auth.session.tenantId}-asset-risk`} tenantId={auth.session.tenantId} section="asset-risk" />
        : <AssetRiskPage key={auth.session.tenantId} tenantId={auth.session.tenantId} />)
      : <p role="alert">Asset risk preview requires CISO access.</p>)} />
    <Route path="/imports" element={protectedView(auth.kind === 'authenticated' && auth.session.role === 'CISO'
      ? (auth.session.username.includes('@')
        ? <ExecutiveWorkspace key={`${auth.session.tenantId}-imports`} tenantId={auth.session.tenantId} section="imports" />
        : <Imports key={auth.session.tenantId} tenantId={auth.session.tenantId} />)
      : <p role="alert">Import review requires CISO access.</p>)} />
    <Route path="/controls" element={protectedView(auth.kind === 'authenticated' && auth.session.role !== 'BOARD_VIEWER'
      ? (auth.session.username.includes('@')
        ? <ExecutiveWorkspace key={`${auth.session.tenantId}-controls`} tenantId={auth.session.tenantId} section="controls" />
        : <Controls key={auth.session.tenantId} tenantId={auth.session.tenantId} />)
      : <p role="alert">The framework preview requires CISO or reviewer access.</p>)} />
    <Route path="/reports" element={protectedView(auth.kind === 'authenticated'
      ? (auth.session.username.includes('@')
        ? <ExecutiveWorkspace key={`${auth.session.tenantId}-reports`} tenantId={auth.session.tenantId} section="reports" />
        : <Reports key={auth.session.tenantId} session={auth.session} />)
      : null)} />
    <Route path="*" element={
      <main id="main" className="min-h-screen flex items-center justify-center bg-bg-app text-text-default p-4">
        <div className="w-full max-w-md bg-bg-card rounded-xl shadow-sm border border-border-default p-6 md:p-8 text-center flex flex-col items-center gap-4">
          <h1 className="text-xl font-bold text-text-strong tracking-tight">Page not found</h1>
          <p className="text-sm text-text-muted m-0">This route is not available.</p>
          <Link
            to="/sign-in"
            className="w-full bg-primary text-white rounded-lg px-4 py-2.5 text-sm font-semibold hover:bg-primary-hover transition-colors text-center no-underline"
          >
            Go to sign in
          </Link>
        </div>
      </main>
    } />
  </Routes>;
}
