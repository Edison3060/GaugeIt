import { useState, type FormEvent } from 'react';
import { Link } from 'react-router';

export function Register({
  onRegister,
}: {
  onRegister: (payload: {
    email: string;
    password: string;
    displayName?: string;
    organizationName?: string;
  }) => Promise<void>;
}) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [organizationName, setOrganizationName] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) return;
    setBusy(true);
    setError('');
    try {
      await onRegister({
        email: email.trim(),
        password,
        displayName: displayName.trim() || undefined,
        organizationName: organizationName.trim() || undefined,
      });
      setPassword('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to create account.');
      setPassword('');
    } finally {
      setBusy(false);
    }
  }

  const inputClass =
    'bg-bg-canvas border border-border-default rounded-lg px-3 py-2 w-full text-sm text-text-strong';

  return (
    <main id="main" className="min-h-screen flex flex-col items-center justify-center p-6 bg-bg-app text-text-default">
      <div className="w-full max-w-md">
        <header className="mb-6 text-center">
          <div className="inline-flex items-center justify-center w-11 h-11 rounded-xl bg-primary text-white font-bold text-lg mb-2">
            GI
          </div>
          <div className="text-xl font-bold text-text-strong">GaugeIt</div>
          <p className="text-sm text-text-muted mt-1">Executive Security Posture &amp; Governance</p>
        </header>
        <section className="panel" aria-labelledby="register-title">
          <p className="eyebrow">GET STARTED</p>
          <h1 id="register-title" className="text-lg font-semibold text-text-strong mb-1">
            Create your GaugeIt account
          </h1>
          <p className="text-sm text-text-muted mb-5">
            Automatically provisions your executive tenant with CISO access.
          </p>
          <form onSubmit={(e) => void submit(e)} className="flex flex-col gap-4">
            <label className="flex flex-col gap-1.5 text-xs font-medium text-text-strong">
              Work email
              <input
                type="email"
                autoComplete="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="ciso@company.com"
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1.5 text-xs font-medium text-text-strong">
              Password <span className="text-text-muted font-normal">(min 12 characters)</span>
              <input
                type="password"
                autoComplete="new-password"
                required
                minLength={12}
                maxLength={128}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1.5 text-xs font-medium text-text-strong">
              Display name <span className="text-text-muted font-normal">(optional)</span>
              <input
                type="text"
                maxLength={120}
                value={displayName}
                onChange={(e) => setDisplayName(e.target.value)}
                placeholder="Jordan Taylor"
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1.5 text-xs font-medium text-text-strong">
              Organization name <span className="text-text-muted font-normal">(optional)</span>
              <input
                type="text"
                maxLength={120}
                value={organizationName}
                onChange={(e) => setOrganizationName(e.target.value)}
                placeholder="Acme Security Leadership"
                className={inputClass}
              />
            </label>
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
              {busy ? 'Creating workspace…' : 'Create account'}
            </button>
          </form>
          <p className="text-xs text-text-muted text-center mt-5 mb-0">
            Already have an account?{' '}
            <Link to="/sign-in" className="text-primary font-medium hover:underline">
              Sign in
            </Link>
          </p>
        </section>
      </div>
    </main>
  );
}
