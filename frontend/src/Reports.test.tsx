import { afterEach, beforeEach, expect, it, vi } from 'vitest';
import { cleanup, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Reports } from './pages/Reports';
import { reportArchivePath, type SessionView } from './api';

const tenant = '11111111-1111-1111-1111-111111111111';
const base = reportArchivePath(tenant);
const reviewed = {
  revisionId: '22222222-2222-2222-2222-222222222222',
  sha256: 'a'.repeat(64),
  templateRevision: 1,
  createdAt: '2026-11-28T14:05:00Z',
  reviewedAt: '2026-11-28T14:06:00Z',
};
const pending = {
  ...reviewed,
  revisionId: '33333333-3333-3333-3333-333333333333',
  sha256: 'b'.repeat(64),
  reviewedAt: null,
};
const fetcher = vi.fn<typeof fetch>();

beforeEach(() => {
  fetcher.mockReset();
  vi.stubGlobal('fetch', fetcher);
});
afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

async function open(role: SessionView['role']) {
  render(<Reports session={{ role, username: 'session-test', tenantId: tenant, source: 'SERVER_SESSION' }} />);
  const user = userEvent.setup();
  await user.clear(screen.getByRole('spinbutton', { name: 'Year' }));
  await user.type(screen.getByRole('spinbutton', { name: 'Year' }), '2026');
  await user.selectOptions(screen.getByLabelText('Quarter'), '1');
  await user.click(screen.getByRole('button', { name: 'Load revisions' }));
  return user;
}

it('shows the board viewer only reviewed attachments', async () => {
  fetcher.mockResolvedValueOnce(Response.json([reviewed, pending]));
  await open('BOARD_VIEWER');
  const link = await screen.findByRole('link', { name: 'Download reviewed report' });
  expect(link.getAttribute('href')).toBe(`${base}/${reviewed.revisionId}/download`);
  expect(fetcher).toHaveBeenCalledWith(`${base}?year=2026&quarter=1`, expect.anything());
  expect(screen.queryByText(/Awaiting review/)).toBeNull();
  expect(screen.queryByRole('link', { name: 'Open report artifact' })).toBeNull();
  expect(screen.queryByRole('button', { name: 'Stage current evidence' })).toBeNull();
});

it('binds an explicitly confirmed review to the stored digest and session CSRF token', async () => {
  fetcher.mockResolvedValueOnce(Response.json([pending]));
  const user = await open('REVIEWER');
  const preview = await screen.findByRole('link', { name: 'Open report artifact' });
  expect(preview.getAttribute('href')).toBe(`${base}/${pending.revisionId}/preview`);
  const review = screen.getByRole('button', { name: 'Record review' }) as HTMLButtonElement;
  expect(review.disabled).toBe(true);
  expect(screen.queryByRole('link', { name: 'Download reviewed report' })).toBeNull();
  await user.click(screen.getByRole('checkbox'));
  fetcher.mockResolvedValueOnce(Response.json({ headerName: 'X-CSRF-TOKEN', token: 'fresh-test-token-123' }));
  fetcher.mockResolvedValueOnce(new Response(null, { status: 204 }));
  fetcher.mockResolvedValueOnce(Response.json([{ ...pending, reviewedAt: reviewed.reviewedAt }]));
  await user.click(review);
  await waitFor(() => expect(fetcher).toHaveBeenCalledWith(
    `${base}/${pending.revisionId}/review?sha256=${pending.sha256}`,
    expect.objectContaining({ method: 'POST', headers: { 'X-CSRF-TOKEN': 'fresh-test-token-123' } }),
  ));
  expect(await screen.findByRole('link', { name: 'Download reviewed report' })).toBeTruthy();
});

it('rejects invalid revisions instead of using them to build links', async () => {
  fetcher.mockResolvedValueOnce(Response.json([{ ...reviewed, revisionId: '../foreign' }]));
  await open('CISO');
  expect((await screen.findByRole('alert')).textContent).toBe('Could not load report revisions.');
  expect(screen.queryByRole('link')).toBeNull();
});
