import { cleanup, render, screen } from '@testing-library/react';
import { afterEach, expect, it, vi } from 'vitest';
import { Dashboard } from './pages/Dashboard';

const tenantId = '11111111-1111-4111-8111-111111111111';
const year = new Date().getUTCFullYear();

function q1() {
  return {
    startUtc: `${year}-01-01T00:00:00Z`,
    endUtc: `${year}-04-01T00:00:00Z`,
    status: 'OBSERVED',
    observation: {
      snapshotId: 'trend-q1', sourceSchemaVersion: 'gaugeit.patchit.provisional.1',
      producerRevision: 'synthetic-trend-v1', sourceDigest: 'a'.repeat(64),
      sourceCutoffUtc: `${year}-04-02T00:00:00Z`,
      populationMethodId: 'distinct-eligible-assets-v0',
      eligibleAssets: 10, affectedAssets: 3, excludedAssets: 2, affectedPercent: 30,
      tickets: {
        methodId: 'synthetic-distinct-ticket-window-v1', populationAtCutoff: 12, openAtCutoff: 5,
        verifiedResolvedInWindow: 3, slaEvaluatedAtCutoff: 8, slaBreachedAtCutoff: 2, slaBreachPercent: 25,
      },
    },
  };
}

function series() {
  const dates = [`${year}-04-01`, `${year}-07-01`, `${year}-10-01`, `${year + 1}-01-01`];
  return {
    year, cadence: 'QUARTERLY', dataStatus: 'SYNTHETIC_NOT_APPROVED',
    buckets: [q1(), ...dates.slice(0, 3).map((date, index) => ({
      startUtc: `${date}T00:00:00Z`, endUtc: `${dates[index + 1]}T00:00:00Z`,
      status: 'MISSING_WINDOW', observation: null,
    }))],
    freshness: {
      status: 'STALE', asOfUtc: `${year}-11-15T00:00:00Z`,
      sourceCutoffUtc: q1().observation.sourceCutoffUtc, importedAtUtc: `${year}-11-14T00:00:00Z`,
      sourceAgeSeconds: 227 * 86400, importAgeSeconds: 86400, staleAfterSeconds: 90 * 86400,
    },
  };
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

it('leads with the source cutoff and preserves hand-checked Q1 populations', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(Response.json(series())));
  render(<Dashboard tenantId={tenantId} />);
  const cutoff = await screen.findByText(q1().observation.sourceCutoffUtc);
  const coverage = screen.getByText('3 / 10 (30%)');
  expect(cutoff.compareDocumentPosition(coverage) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  expect(screen.getByText('2 / 8 (25%)')).toBeTruthy();
  expect(screen.getByText('Independently verified resolutions in period').nextElementSibling?.textContent).toBe('3');
  expect(screen.getByText(/most exposed cohort are unavailable/)).toBeTruthy();
});

it('shows stale historical evidence ahead of metrics even after a recent import', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(Response.json(series())));
  render(<Dashboard tenantId={tenantId} />);
  const warning = await screen.findByText('Source data is stale.');
  expect(warning.compareDocumentPosition(screen.getByText('3 / 10 (30%)'))
    & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  expect(screen.getByText('No approved posture data available. Any figures below are synthetic.')).toBeTruthy();
  expect(screen.queryByText(/compliant|certified|healthy/i)).toBeNull();
});

it('withholds inconsistent source time instead of showing reassuring figures', async () => {
  const payload = series();
  payload.freshness.sourceCutoffUtc = payload.freshness.importedAtUtc;
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(Response.json(payload)));
  render(<Dashboard tenantId={tenantId} />);
  expect((await screen.findByRole('alert')).textContent).toMatch(/could not be loaded/);
  expect(screen.queryByText('3 / 10 (30%)')).toBeNull();
});
