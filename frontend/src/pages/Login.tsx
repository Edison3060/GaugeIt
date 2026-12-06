import { useState, type FormEvent } from 'react';
import { Link } from 'react-router';

export function Login({ onLogin }: { onLogin: (username: string, password: string) => Promise<void> }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      await onLogin(username.trim(), password);
    } catch (reason) {
      setError(reason instanceof Error && reason.message === 'Invalid username or password.'
        ? 'Invalid username or password.' : 'Sign-in unavailable or not permitted.');
    } finally {
      setBusy(false);
      setPassword('');
    }
  }

  return (
    <main id="main" className="min-h-screen flex flex-col items-center justify-center p-6 bg-bg-app text-text-default">
      <a className="skip" href="#login-form">Skip to sign-in form</a>
      <div className="w-full max-w-md">
        <header className="mb-6 text-center">
          <div className="inline-flex items-center justify-center w-11 h-11 rounded-xl bg-primary text-white font-bold text-lg mb-2">
            GI
          </div>
          <div className="text-xl font-bold text-text-strong">GaugeIt</div>
          <p className="text-sm text-text-muted mt-1">Executive Security Posture &amp; Governance</p>
        </header>
        <section className="panel" aria-labelledby="signin-title">
          <p className="eyebrow">SIGN IN</p>
          <h1 id="signin-title" className="text-lg font-semibold text-text-strong mb-1">Sign in to GaugeIt</h1>
          <p className="text-sm text-text-muted mb-5">Access your executive posture snapshots and compliance reports.</p>
          <form id="login-form" onSubmit={(event) => void submit(event)} className="flex flex-col gap-4">
            <div className="flex flex-col gap-1.5">
              <label htmlFor="username" className="text-xs font-medium text-text-strong">Username</label>
              <input
                id="username"
                name="username"
                autoComplete="username"
                placeholder="ciso@company.com"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                required
                className="bg-bg-canvas border border-border-default rounded-lg px-3 py-2 w-full text-sm text-text-strong"
              />
            </div>
            <div className="flex flex-col gap-1.5">
              <label htmlFor="password" className="text-xs font-medium text-text-strong">Password</label>
              <input
                id="password"
                name="password"
                type="password"
                autoComplete="current-password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                required
                className="bg-bg-canvas border border-border-default rounded-lg px-3 py-2 w-full text-sm text-text-strong"
              />
            </div>
            {error && (
              <p role="alert" className="rounded-lg bg-danger-soft text-danger px-3 py-2 text-sm m-0">
                {error}
              </p>
            )}
            <button
              type="submit"
              disabled={busy}
              className="w-full py-2.5 px-4 rounded-lg text-sm font-semibold bg-primary text-white hover:bg-primary-hover disabled:opacity-50 transition-colors"
            >
              {busy ? 'Signing in…' : 'Sign in'}
            </button>
          </form>
          <div className="mt-5 flex flex-col gap-2 text-center text-xs text-text-muted">
            <p className="m-0">
              Need a workspace?{' '}
              <Link to="/register" className="text-primary font-medium hover:underline">
                Create an account
              </Link>
            </p>
            <p className="m-0">
              <Link to="/dashboard" className="text-text-muted hover:text-text-strong">
                Return to dashboard
              </Link>
            </p>
          </div>
        </section>
      </div>
    </main>
  );
}
