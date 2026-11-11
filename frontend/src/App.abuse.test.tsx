import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { cleanup, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { App } from './App';
import { ApiProblem } from './api';
import * as api from './api';

vi.mock('./api', async () => {
  const original = await vi.importActual<typeof import('./api')>('./api');
  return { ...original, readSession: vi.fn(), signIn: vi.fn(), signOut: vi.fn() };
});

function view(path: string) {
  return render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>);
}

beforeEach(() => {
  vi.clearAllMocks();
  vi.mocked(api.readSession).mockResolvedValue(null);
});
afterEach(() => cleanup());

describe('JR-060 expired, forbidden, offline, bad-credential and deep-link denial', () => {
  it('denies expired session on deep-linked dashboard without displaying tenant data', async () => {
    view('/dashboard');
    expect(await screen.findByRole('heading', { name: 'Sign in to GaugeIt' })).toBeTruthy();
    expect(api.readSession).toHaveBeenCalledOnce();
    expect(screen.queryByRole('heading', { name: 'Security posture' })).toBeNull();
    expect(screen.queryByText(/Signed in as/)).toBeNull();
  });

  it('shows forbidden state rather than following an unauthorised deep link', async () => {
    vi.mocked(api.readSession).mockRejectedValue(new ApiProblem('forbidden'));
    view('/reports');
    expect(await screen.findByRole('heading', { name: 'Access forbidden' })).toBeTruthy();
    expect(screen.getByRole('alert').textContent).toContain('not authorized');
    expect(screen.queryByRole('heading', { name: 'Executive reports' })).toBeNull();
  });

  it('shows fail-closed outage with retry and only renders empty state after a new server check', async () => {
    vi.mocked(api.readSession).mockRejectedValueOnce(new ApiProblem('offline')).mockResolvedValueOnce({
      username: 'synthetic-reviewer',
      tenantId: '11111111-1111-1111-1111-111111111111',
      role: 'REVIEWER',
      source: 'SERVER_SESSION'
    });
    view('/dashboard');
    const retry = await screen.findByRole('button', { name: 'Retry connection' });
    expect(screen.getByRole('alert').textContent).toContain('No posture data is displayed');
    expect(screen.queryByRole('heading', { name: 'Security posture' })).toBeNull();
    await userEvent.setup().click(retry);
    expect(await screen.findByRole('heading', { name: 'Security posture' })).toBeTruthy();
    expect(screen.getByRole('status').textContent).toContain('No approved posture data');
    expect(api.readSession).toHaveBeenCalledTimes(2);
  });

  it('does not disclose whether user exists on invalid credentials', async () => {
    vi.mocked(api.signIn).mockRejectedValue(new Error('Invalid username or password.'));
    view('/sign-in');
    const user = userEvent.setup();
    await user.type(await screen.findByRole('textbox', { name: 'Username' }), 'unknown-account');
    await user.type(screen.getByLabelText('Password'), 'incorrect');
    await user.click(screen.getByRole('button', { name: 'Sign in' }));
    await waitFor(() => expect(screen.getByRole('alert').textContent).toBe('Invalid username or password.'));
    expect((screen.getByLabelText('Password') as HTMLInputElement).value).toBe('');
    expect(screen.queryByRole('heading', { name: 'Security posture' })).toBeNull();
  });

  it('gives unknown deep link an accessible 404 without data or download', async () => {
    view('/tenant-b/secret-report');
    expect(await screen.findByRole('heading', { name: 'Page not found' })).toBeTruthy();
    expect(screen.getByRole('link', { name: 'Go to sign in' })).toBeTruthy();
    expect(screen.queryByRole('link', { name: /download/i })).toBeNull();
    expect(screen.queryByText(/affected/i)).toBeNull();
  });
});
