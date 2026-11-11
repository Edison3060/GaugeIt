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
      await onLogin(username, password);
    } catch (reason) {
      setError(reason instanceof Error && reason.message === 'Invalid username or password.'
        ? 'Invalid username or password.' : 'Sign-in unavailable or not permitted.');
    } finally {
      setBusy(false);
      setPassword('');
    }
  }
  return <main id="main" className="auth-page">
    <a className="skip" href="#login-form">Skip to sign-in form</a>
    <section className="panel" aria-labelledby="signin-title">
      <h1 id="signin-title">Sign in to GaugeIt</h1>
      <p>Access is limited to provisioned leadership accounts.</p>
      <form id="login-form" onSubmit={(event) => void submit(event)}>
        <label htmlFor="username">Username</label>
        <input id="username" name="username" autoComplete="username" value={username}
          onChange={(event) => setUsername(event.target.value)} required />
        <label htmlFor="password">Password</label>
        <input id="password" name="password" type="password" autoComplete="current-password"
          value={password} onChange={(event) => setPassword(event.target.value)} required />
        {error && <p role="alert">{error}</p>}
        <button type="submit" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
      </form>
      <p><Link to="/dashboard">Return to dashboard</Link></p>
    </section>
  </main>;
}
