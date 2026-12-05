import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { cleanup, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { App } from './App';
import * as api from './api';
import type { SessionView } from './api';

vi.mock('./api', async () => {
  const original = await vi.importActual<typeof import('./api')>('./api');
  return { ...original, readSession: vi.fn(), signIn: vi.fn(), signOut: vi.fn(), readReportRevisions: vi.fn() };
});

const fixture: SessionView = {
  username: 'synthetic-ciso',
  tenantId: '11111111-1111-1111-1111-111111111111',
  role: 'CISO',
  source: 'SERVER_SESSION'
};

function mount(route: string) {
  return render(<MemoryRouter initialEntries={[route]}><App /></MemoryRouter>);
}

beforeEach(() => {
  vi.clearAllMocks();
  vi.mocked(api.readSession).mockResolvedValue(fixture);
  vi.mocked(api.signIn).mockResolvedValue(fixture);
  vi.mocked(api.signOut).mockResolvedValue();
});
afterEach(() => cleanup());

describe('JR-059 accessible positive synthetic-only auth UX', () => {
  it('shows only approved empty state after server identity; keyboard skip and reports remain safe', async () => {
    mount('/dashboard');
    expect(await screen.findByRole('heading', { name: 'Security posture' })).toBeTruthy();
    expect(screen.getByText(/No approved posture data available/)).toBeTruthy();
    expect(screen.getByRole('navigation', { name: 'Main navigation' })).toBeTruthy();
    const user = userEvent.setup();
    await user.tab();
    expect(document.activeElement?.textContent).toBe('Skip to main content');
    await user.click(screen.getByRole('link', { name: 'Reports' }));
    expect(await screen.findByRole('heading', { name: 'Executive reports' })).toBeTruthy();
    vi.mocked(api.readReportRevisions).mockRejectedValueOnce(new api.ApiProblem('forbidden'));
    await user.click(screen.getByRole('button', { name: 'Load revisions' }));
    expect(await screen.findByText('Reports are unavailable for this session.')).toBeTruthy();
    expect(screen.queryByRole('link', { name: /download/i })).toBeNull();
    expect(vi.mocked(api.readSession)).toHaveBeenCalled();
  });

  it('uses labelled keyboard reachable sign-in fields and confirms authenticated destination', async () => {
    vi.mocked(api.readSession).mockResolvedValue(null);
    mount('/sign-in');
    const user = userEvent.setup();
    await user.type(await screen.findByRole('textbox', { name: 'Username' }), 'synthetic-ciso');
    await user.type(screen.getByLabelText('Password'), 'local-test-password');
    await user.click(screen.getByRole('button', { name: 'Sign in' }));
    await waitFor(() => expect(api.signIn).toHaveBeenCalledWith('synthetic-ciso', 'local-test-password'));
    expect(await screen.findByRole('heading', { name: 'Security posture' })).toBeTruthy();
    expect(screen.getByText(/No approved posture data available/)).toBeTruthy();
  });

  it('signs out with server request, then removes the authenticated user shell', async () => {
    mount('/dashboard');
    const user = userEvent.setup();
    await user.click(await screen.findByRole('button', { name: 'Sign out' }));
    await waitFor(() => expect(api.signOut).toHaveBeenCalledOnce());
    expect(await screen.findByRole('heading', { name: 'Sign in to GaugeIt' })).toBeTruthy();
    expect(screen.queryByText(/Signed in as/)).toBeNull();
  });
});
