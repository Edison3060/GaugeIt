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
    'bg-bg-canvas border border-border-default rounded-lg px-3.5 py-2.5 w-full text-sm text-text-strong placeholder:text-text-faint focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary transition-colors';

  return (
    <main id="main" className="min-h-screen flex items-center justify-center bg-bg-app text-text-default p-4 relative">
      <a className="skip" href="#register-form">Skip to registration form</a>
      <button
        type="button"
        onClick={handleToggleTheme}
        aria-label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
        title={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
        className="fixed top-4 right-4 w-10 h-10 rounded-full bg-bg-card border border-border-default flex items-center justify-center text-text-muted hover:text-text-strong hover:bg-bg-inset shadow-sm transition-colors"
      >
        {theme === 'dark' ? (
          <svg className="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="4" /><path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M4.93 19.07l1.41-1.41M17.66 6.34l1.41-1.41" /></svg>
        ) : (
          <svg className="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" /></svg>
        )}
      </button>

      <div className="w-full max-w-md">
        <header className="mb-6 text-center">
          <div className="w-14 h-14 rounded-2xl bg-primary text-white flex items-center justify-center shadow-lg mb-4 mx-auto">
            <svg className="w-7 h-7" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M12 3l7 3v5c0 5-3 8-7 10-4-2-7-5-7-10V6l7-3z" /><path d="M9 12l2 2 4-4" /></svg>
          </div>
          <h1 id="register-title" className="text-2xl font-bold text-text-strong tracking-tight">
            Create your Result account
          </h1>
          <p className="text-sm text-text-muted mt-1">
            Automatically provisions your executive tenant with CISO access.
          </p>
        </header>

        <section className="bg-bg-card rounded-xl shadow-sm border border-border-default p-6 md:p-8" aria-labelledby="register-title">
          <form id="register-form" onSubmit={(e) => void submit(e)} className="flex flex-col gap-4">
            <label className="flex flex-col gap-1.5 text-sm font-medium text-text-strong">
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
            <label className="flex flex-col gap-1.5 text-sm font-medium text-text-strong">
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
            <label className="flex flex-col gap-1.5 text-sm font-medium text-text-strong">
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
            <label className="flex flex-col gap-1.5 text-sm font-medium text-text-strong">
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
              <p role="alert" className="bg-danger-soft border border-danger/30 text-danger rounded-lg p-3 text-sm font-medium m-0">
                {error}
              </p>
            )}
            <button
              type="submit"
              disabled={busy}
              className="w-full bg-primary text-white rounded-lg px-4 py-2.5 text-sm font-semibold hover:bg-primary-hover disabled:opacity-50 transition-colors mt-1"
            >
              {busy ? 'Creating account...' : 'Create account'}
            </button>
          </form>
        </section>

        <p className="text-text-muted text-sm mt-6 text-center">
          Already have an account?{' '}
          <Link to="/sign-in" className="text-primary font-medium hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </main>
  );
}
