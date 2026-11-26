import { useCallback, useEffect, useState } from 'react';
import { Link, Navigate, Route, Routes, useNavigate } from 'react-router';
import { ApiProblem, readSession, signIn, signOut, type SessionView } from './api';
import { AppShell } from './components/AppShell';
import { Login } from './pages/Login';
import { Imports } from './pages/Imports';
import { Trends } from './pages/Trends';
import { AssetRiskPage } from './pages/AssetRisk';
import { Controls } from './pages/Controls';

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
    if (auth.kind === 'checking') return <main id="main" role="status">Checking your session…</main>;
    if (auth.kind === 'offline') return <main id="main"><h1>Service unavailable</h1>
      <p role="alert">Cannot verify the server session. No posture data is displayed.</p>
      <button onClick={() => void refresh()}>Retry connection</button></main>;
    if (auth.kind === 'forbidden') return <main id="main"><h1>Access forbidden</h1>
      <p role="alert">Your account is not authorized. No posture data is displayed.</p>
      <Link to="/sign-in">Sign in</Link></main>;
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
    <Route path="/dashboard" element={protectedView(<section aria-labelledby="dashboard-title">
      <h1 id="dashboard-title">Security posture</h1>
      <p role="status">No approved posture data available.</p>
      <p>Snapshots require a verified PatchIt export, reviewed reporting method, and tenant privacy approval.</p>
      <p>No figures or freshness claims are shown until validation is complete.</p>
    </section>)} />
    <Route path="/trends" element={protectedView(auth.kind === 'authenticated'
      ? <Trends key={auth.session.tenantId} tenantId={auth.session.tenantId} /> : null)} />
    <Route path="/asset-risk" element={protectedView(auth.kind === 'authenticated' && auth.session.role === 'CISO'
      ? <AssetRiskPage key={auth.session.tenantId} tenantId={auth.session.tenantId} />
      : <p role="alert">Asset risk preview requires CISO access.</p>)} />
    <Route path="/imports" element={protectedView(auth.kind === 'authenticated' && auth.session.role === 'CISO'
      ? <Imports key={auth.session.tenantId} tenantId={auth.session.tenantId} />
      : <p role="alert">Import review requires CISO access.</p>)} />
    <Route path="/controls" element={protectedView(auth.kind === 'authenticated' && auth.session.role !== 'BOARD_VIEWER'
      ? <Controls key={auth.session.tenantId} tenantId={auth.session.tenantId} />
      : <p role="alert">The framework preview requires CISO or reviewer access.</p>)} />
    <Route path="/reports" element={protectedView(<section>
      <h1>Executive reports</h1>
      <p role="status">Reports are unavailable pending human review and authorization.</p>
      <p>A reviewed control mapping is not evidence of certification.</p>
    </section>)} />
    <Route path="*" element={<main id="main"><h1>Page not found</h1>
      <p>This route is not available.</p><Link to="/sign-in">Go to sign in</Link></main>} />
  </Routes>;
}
