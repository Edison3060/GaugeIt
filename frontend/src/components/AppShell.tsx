import { useState } from 'react';
import { Link, NavLink } from 'react-router';
import type { SessionView } from '../api';
import { applyTheme, getInitialTheme, type ThemeMode } from '../theme';

export function AppShell({ session, onLogout, children }: {
  session: SessionView;
  onLogout: () => Promise<void>;
  children: React.ReactNode;
}) {
  const [theme, setTheme] = useState<ThemeMode>(getInitialTheme);

  function toggleTheme() {
    const next: ThemeMode = theme === 'dark' ? 'light' : 'dark';
    setTheme(next);
    applyTheme(next);
  }

  const navClass = ({ isActive }: { isActive: boolean }) =>
    `flex items-center gap-2.5 px-3 py-2 rounded-lg text-sm font-medium transition-colors whitespace-nowrap ${
      isActive ? 'bg-primary text-white shadow-sm' : 'text-white/75 hover:bg-white/10 hover:text-white'
    }`;

  const initial = session.username.trim().charAt(0).toUpperCase() || 'R';

  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-bg-app text-text-default">
      <a className="skip" href="#main">Skip to main content</a>
      <aside className="w-full md:w-64 md:min-h-screen bg-sidebar-bg text-white flex flex-col shrink-0 border-b md:border-b-0 md:border-r border-white/10">
        <div className="px-4 py-4 flex items-center justify-between gap-3 border-b border-white/10">
          <Link to="/dashboard" className="flex items-center gap-2.5 min-w-0 text-white no-underline">
            <div className="w-8 h-8 rounded-lg bg-primary flex items-center justify-center font-bold text-sm text-white shrink-0">
              RT
            </div>
            <div className="min-w-0">
              <div className="font-semibold text-sm tracking-tight text-white truncate">Result</div>
              <div className="text-[11px] text-white/55 truncate">Executive Posture</div>
            </div>
          </Link>
          <button
            type="button"
            onClick={toggleTheme}
            aria-label={`Switch to ${theme === 'dark' ? 'light' : 'dark'} theme`}
            className="px-2 py-1 rounded-md text-xs font-medium text-white/75 hover:text-white hover:bg-white/10 border border-white/15 transition-colors shrink-0"
          >
            {theme === 'dark' ? 'Light' : 'Dark'}
          </button>
        </div>

        <nav aria-label="Main navigation" className="px-3 py-3 flex md:flex-col gap-1 overflow-x-auto flex-1">
          <NavLink to="/dashboard" className={navClass}>Dashboard</NavLink>
          <NavLink to="/trends" className={navClass}>Trends</NavLink>
          {session.role === 'CISO' && <NavLink to="/asset-risk" className={navClass}>Asset risk</NavLink>}
          {session.role !== 'BOARD_VIEWER' && <NavLink to="/controls" className={navClass}>Controls</NavLink>}
          <NavLink to="/reports" className={navClass}>Reports</NavLink>
          {session.role === 'CISO' && <NavLink to="/imports" className={navClass}>Imports</NavLink>}
        </nav>

        <div className="hidden md:block px-3 py-3 border-t border-white/10">
          <p className="px-3 text-[10px] uppercase tracking-wider text-white/45 mb-1.5">Security Suite</p>
          <div className="grid grid-cols-2 gap-1.5">
            <a
              href="https://research.weilong.dev"
              rel="noopener noreferrer"
              className="px-2.5 py-1.5 rounded-md text-xs text-white/70 hover:text-white hover:bg-white/10 border border-white/10 transition-colors truncate"
            >
              Research
            </a>
            <a
              href="https://rescore.weilong.dev"
              rel="noopener noreferrer"
              className="px-2.5 py-1.5 rounded-md text-xs text-white/70 hover:text-white hover:bg-white/10 border border-white/10 transition-colors truncate"
            >
              Rescore
            </a>
            <a
              href="https://resolve.weilong.dev"
              rel="noopener noreferrer"
              className="px-2.5 py-1.5 rounded-md text-xs text-white/70 hover:text-white hover:bg-white/10 border border-white/10 transition-colors truncate"
            >
              Resolve
            </a>
            <span
              aria-current="location"
              className="px-2.5 py-1.5 rounded-md text-xs font-semibold bg-primary/20 text-white border border-primary/40 truncate"
            >
              Result
            </span>
          </div>
        </div>

        <div className="px-3 py-3 border-t border-white/10 flex flex-wrap md:flex-col items-center md:items-stretch justify-between gap-2 min-w-0">
          <div className="flex items-center gap-2.5 px-2 py-1 min-w-0 max-w-full">
            <div
              aria-hidden="true"
              className="w-7 h-7 rounded-full bg-primary flex items-center justify-center text-xs font-semibold text-white shrink-0"
            >
              {initial}
            </div>
            <span className="text-xs text-white/85 truncate" title={`Signed in as ${session.username} (${session.role})`}>
              Signed in as {session.username} ({session.role})
            </span>
          </div>
          <button
            type="button"
            onClick={() => void onLogout()}
            className="px-3 py-2 rounded-lg text-sm font-medium text-white/80 hover:bg-danger hover:text-white border border-white/15 md:border-transparent transition-colors text-left"
          >
            Sign out
          </button>
        </div>
      </aside>

      <div className="flex-1 flex flex-col min-w-0">
        <header className="sticky top-0 z-20 bg-bg-canvas border-b border-border-subtle px-4 md:px-6 py-3 flex items-center justify-between gap-3">
          <span className="text-sm font-semibold text-text-strong">Executive Security Posture</span>
          <span className="text-xs font-mono text-text-muted">Tenant: {session.tenantId.slice(0, 8)}…</span>
        </header>
        <main id="main" tabIndex={-1} className="flex-1 p-4 md:p-6 lg:p-8 min-w-0">
          <div className="max-w-6xl mx-auto min-w-0">{children}</div>
        </main>
      </div>
    </div>
  );
}
