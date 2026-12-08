import { useState, type FormEvent } from 'react';
import { Link } from 'react-router';
import { applyTheme, getInitialTheme, type ThemeMode } from '../theme';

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
  const [theme, setTheme] = useState<ThemeMode>(() => getInitialTheme());

  function handleToggleTheme() {
    const next: ThemeMode = theme === 'dark' ? 'light' : 'dark';
    setTheme(next);
    applyTheme(next);
  }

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
    <main id="main" className="min-h-screen flex flex-col items-center justify-center p-6 bg-bg-app text-text-default relative">
      <a className="skip" href="#register-form">Skip to registration form</a>
      <button
        type="button"
        onClick={handleToggleTheme}
        aria-label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
        className="fixed top-4 right-4 w-9 h-9 rounded-full border border-border-default bg-bg-card text-text-muted hover:text-text-strong flex items-center justify-center shadow-sm transition-colors"
      >
        {theme === 'dark' ? (
          <svg className="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
            <circle cx="12" cy="12" r="4" />
            <path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M4.93 19.07l1.41-1.41M17.66 6.34l1.41-1.41" />
          </svg>
        ) : (
          <svg className="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
            <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" />
          </svg>
        )}
      </button>

      <div className="w-full max-w-[400px]">
        <header className="mb-6 text-center">
          <div className="inline-flex items-center justify-center w-12 h-12 rounded-2xl bg-primary text-white shadow-sm mb-3">
            <svg className="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
              <path d="M12 3l7 3v5c0 5-3 8-7 10-4-2-7-5-7-10V6l7-3z" />
              <path d="M9 12l2 2 4-4" />
            </svg>
          </div>
          <h1 id="register-title" className="text-2xl font-bold text-text-strong tracking-tight">
            Create your Result account
          </h1>
          <p className="text-sm text-text-muted mt-1">
            Automatically provisions your executive tenant with CISO access.
          </p>
        </header>

        <section className="panel" aria-labelledby="register-title">
          <form id="register-form" onSubmit={(e) => void submit(e)} className="flex flex-col gap-4">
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
              {busy ? 'Creating account...' : 'Create account'}
            </button>
          </form>
        </section>

        <p className="mt-5 text-center text-xs text-text-muted">
          Already have an account?{' '}
          <Link to="/sign-in" className="text-primary font-medium hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </main>
  );
}
