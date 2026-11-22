import { afterEach, expect, it, vi } from 'vitest';
import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { App } from './App';

const session = {
  username: 'synthetic-ciso', tenantId: '2136d631-c40b-4a81-8c58-21c23c617f03',
  role: 'CISO', source: 'SERVER_SESSION',
};
const postUrl = `/api/v1/tenants/${session.tenantId}/imports`;
const facts = {
  snapshotId: 'synthetic-q1', sourceNamespace: 'PatchIt-mock',
  sourceSchemaVersion: 'gaugeit.patchit.provisional.0', producerRevision: 'synthetic-fixture-1',
  sourceDigest: 'a'.repeat(64), reportingStartUtc: '2026-01-01T00:00:00Z',
  reportingEndUtc: '2026-04-01T00:00:00Z', sourceCutoffUtc: '2026-04-02T00:00:00Z',
  producerReportAtUtc: null, ingestedAt: '2026-11-22T09:00:00Z', reportingTimezone: 'UTC',
  populationMethodId: 'distinct-eligible-assets-v0', affectedAssets: 3, eligibleAssets: 10,
  excludedAssets: 2, affectedPercent: 30, freshness: 'UNASSESSED',
};
const accepted = { outcome: 'IMPORTED', accepted: 1, skipped: 0, invalid: 0, snapshot: facts,
  warnings: ['SYNTHETIC_ONLY', 'REPORT_TIME_UNAVAILABLE', 'FRESHNESS_UNASSESSED'] };

function mount(response: unknown, status = 200, role = session.role) {
  const fetch = vi.fn(async (path: string) => {
    if (path === '/api/v1/auth/session') return Response.json({ ...session, role });
    if (path === '/api/v1/auth/csrf') {
      return Response.json({ headerName: 'X-CSRF-TOKEN', token: 'synthetic-token-12345' });
    }
    if (path === postUrl) return Response.json(response, { status });
    throw new Error('Unexpected test route');
  });
  vi.stubGlobal('fetch', fetch);
  render(<MemoryRouter initialEntries={['/imports']}><App /></MemoryRouter>);
  return fetch;
}

async function submitFixture() {
  const user = userEvent.setup();
  const file = new File(['{}'], 'fixture.json', { type: 'application/json' });
  await user.upload(await screen.findByLabelText('Synthetic JSON file'), file);
  await user.click(screen.getByRole('button', { name: 'Import fixture' }));
  return file;
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

it('submits original file with session CSRF and displays immutable facts with freshness unassessed', async () => {
  const fetch = mount(accepted);
  const file = await submitFixture();
  expect(await screen.findByText('Accepted 1 · Skipped 0 · Invalid 0')).toBeTruthy();
  expect(screen.getByText('3 of 10')).toBeTruthy();
  expect(screen.getByText('30%')).toBeTruthy();
  expect(screen.getByText('2026-04-02T00:00:00Z')).toBeTruthy();
  expect(screen.getByText('Source freshness has not been assessed.')).toBeTruthy();
  expect(fetch).toHaveBeenCalledWith(postUrl, expect.objectContaining({
    body: file, method: 'POST', credentials: 'same-origin', cache: 'no-store',
    headers: { 'X-CSRF-TOKEN': 'synthetic-token-12345', 'Content-Type': 'application/json' },
  }));
});
