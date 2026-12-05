import { Link, NavLink } from 'react-router';
import type { SessionView } from '../api';

export function AppShell({ session, onLogout, children }: {
  session: SessionView;
  onLogout: () => Promise<void>;
  children: React.ReactNode;
}) {
  return <>
    <a className="skip" href="#main">Skip to main content</a>
    <header className="topbar">
      <Link to="/dashboard" className="brand">GaugeIt</Link>
      <nav aria-label="Main navigation">
        <NavLink to="/dashboard">Dashboard</NavLink>
        <NavLink to="/trends">Trends</NavLink>
        {session.role === 'CISO' && <NavLink to="/asset-risk">Asset risk</NavLink>}
        {session.role !== 'BOARD_VIEWER' && <NavLink to="/controls">Controls</NavLink>}
        <NavLink to="/reports">Reports</NavLink>
        {session.role === 'CISO' && <NavLink to="/imports">Imports</NavLink>}
      </nav>
      <div className="account">
        <span>Signed in as {session.username} ({session.role})</span>
        <button type="button" onClick={() => void onLogout()}>Sign out</button>
      </div>
    </header>
    <main id="main" tabIndex={-1}>{children}</main>
  </>;
}
