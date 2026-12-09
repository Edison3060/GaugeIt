import { useLayoutEffect, useRef, useState } from 'react';
import { Link, NavLink, useLocation } from 'react-router';
import type { SessionView } from '../api';
import { applyTheme, getInitialTheme, type ThemeMode } from '../theme';
import { ThemeIcon } from './ThemeIcon';

export function AppShell({ session, onLogout, children }: {
  session: SessionView;
  onLogout: () => Promise<void>;
  children: React.ReactNode;
}) {
  const [theme, setTheme] = useState<ThemeMode>(getInitialTheme);
  const location = useLocation();
  const navRef = useRef<HTMLElement>(null);
  const [indicator, setIndicator] = useState<{ top: number; height: number } | null>(null);

  useLayoutEffect(() => {
    function measure() {
      const active = navRef.current?.querySelector<HTMLElement>('a[aria-current="page"]');
      if (active && active.offsetHeight > 0) {
        setIndicator({ top: active.offsetTop, height: active.offsetHeight });
      } else {
        setIndicator(null);
      }
    }
    measure();
    window.addEventListener('resize', measure);
    return () => window.removeEventListener('resize', measure);
  }, [location.pathname, session.role]);

  function toggleTheme() {
    const next: ThemeMode = theme === 'dark' ? 'light' : 'dark';
    setTheme(next);
    applyTheme(next);
  }

  const navClass = ({ isActive }: { isActive: boolean }) =>
    `relative z-10 flex items-center gap-2.5 px-3 py-2 rounded-lg text-sm font-medium transition-colors whitespace-nowrap ${
      isActive
        ? indicator
          ? 'bg-primary md:bg-transparent text-white shadow-sm md:shadow-none'
          : 'bg-primary text-white shadow-sm'
        : 'text-white/75 hover:bg-white/10 hover:text-white'
    }`;

  const initial = session.username.trim().charAt(0).toUpperCase() || 'R';

  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-bg-app text-text-default">
      <a className="skip" href="#main">Skip to main content</a>
      <aside className="w-full md:w-64 md:min-h-screen bg-sidebar-bg text-white flex flex-col shrink-0 border-b md:border-b-0 md:border-r border-white/10">
        <div className="h-16 px-4 flex items-center justify-between gap-3 border-b border-white/10">
          <Link to="/dashboard" className="flex items-center gap-2.5 min-w-0 text-white no-underline">
            <div className="w-9 h-9 rounded-lg bg-primary text-white flex items-center justify-center shrink-0 shadow-sm">
              <svg className="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M12 3l7 3v5c0 5-3 8-7 10-4-2-7-5-7-10V6l7-3z" /><path d="M9 12l2 2 4-4" /></svg>
            </div>
            <div className="min-w-0">
              <div className="font-semibold text-base leading-none tracking-tight text-white truncate">Result</div>
              <div className="text-[10px] text-white/55 uppercase tracking-wider mt-1 truncate">Executive Posture</div>
            </div>
          </Link>
          <button
            type="button"
            onClick={toggleTheme}
            aria-label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
            title={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
            className="w-8 h-8 rounded-lg border border-white/15 bg-white/5 hover:bg-white/15 text-white/80 hover:text-white flex items-center justify-center shrink-0 transition-colors"
          >
            <ThemeIcon theme={theme} />
          </button>
        </div>

        <nav ref={navRef} aria-label="Main navigation" className="relative px-3 py-3 flex md:flex-col gap-1 overflow-x-auto flex-1">
          {indicator && (
            <span
              aria-hidden="true"
              className="hidden md:block pointer-events-none absolute left-3 right-3 top-0 rounded-lg bg-primary shadow-sm"
              style={{
                transform: `translateY(${indicator.top}px)`,
                height: `${indicator.height}px`,
                transition: 'transform 200ms cubic-bezier(0.2, 0, 0, 1), height 200ms cubic-bezier(0.2, 0, 0, 1)',
              }}
            />
          )}
          <NavLink to="/dashboard" className={navClass}>Dashboard</NavLink>
          <NavLink to="/trends" className={navClass}>Trends</NavLink>
          {session.role === 'CISO' && <NavLink to="/asset-risk" className={navClass}>Asset Risk</NavLink>}
          {session.role !== 'BOARD_VIEWER' && <NavLink to="/controls" className={navClass}>Controls</NavLink>}
          <NavLink to="/reports" className={navClass}>Reports</NavLink>
          {session.role === 'CISO' && <NavLink to="/imports" className={navClass}>Imports</NavLink>}
        </nav>

        <div className="hidden md:block px-3 py-3 border-t border-white/10">
          <p className="px-3 text-[10px] uppercase tracking-wider text-white/45 mb-1.5">RES Suite</p>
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
            <div className="min-w-0">
              <div className="text-sm text-white/90 truncate" title={session.username}>
                {session.username}
              </div>
              <div className="text-[11px] text-white/50 truncate">{session.role}</div>
            </div>
          </div>
          <button
            type="button"
            onClick={() => void onLogout()}
            className="flex items-center gap-2 px-3 py-2 rounded-lg text-sm font-medium text-white/80 hover:bg-danger hover:text-white border border-white/15 md:border-transparent transition-colors text-left"
          >
            <svg className="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><polyline points="16 17 21 12 16 7" /><line x1="21" y1="12" x2="9" y2="12" /></svg>
            Sign out
          </button>
        </div>
      </aside>

      <div className="flex-1 flex flex-col min-w-0">
        <header className="sticky top-0 z-20 bg-bg-canvas border-b border-border-subtle h-16 px-4 md:px-6 flex items-center justify-between gap-3">
          <span className="text-lg font-semibold text-text-strong truncate">Executive Security Posture</span>
          <span className="text-xs font-mono text-text-muted shrink-0">Tenant: {session.tenantId.slice(0, 8)}…</span>
        </header>
        <main id="main" tabIndex={-1} className="flex-1 p-4 md:p-6 lg:p-8 min-w-0">
          <div className="max-w-6xl mx-auto min-w-0">{children}</div>
        </main>
      </div>
    </div>
  );
}
