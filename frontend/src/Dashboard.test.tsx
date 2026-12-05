import { act, cleanup, render, screen, within } from '@testing-library/react';
import { afterEach, expect, it, vi } from 'vitest';
import userEvent from '@testing-library/user-event';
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

function dashboardQuarter() {
  return {
    tenantId, year, quarter: 1, source: 'PatchIt-mock', metric: 'SLA_BREACHES',
    dataStatus: 'SYNTHETIC_NOT_APPROVED', period: q1(), freshness: series().freshness, selectedCount: 2,
  };
}

it('displays the server-selected quarterly chart and exact text equivalent', async () => {
  const fetch = vi.fn().mockResolvedValueOnce(Response.json(series()))
    .mockResolvedValueOnce(Response.json(dashboardQuarter()));
  vi.stubGlobal('fetch', fetch);
  const user = userEvent.setup();
  const { container } = render(<Dashboard tenantId={tenantId} />);
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '1');
  await user.selectOptions(screen.getByLabelText('Metric'), 'SLA_BREACHES');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  const figure = await screen.findByRole('figure', { name: 'SLA breached tickets in the selected quarter' });
  expect(fetch.mock.calls[1][0]).toBe(
    `/api/v1/tenants/${tenantId}/dashboard?year=${year}&quarter=1&source=PatchIt-mock&metric=SLA_BREACHES`);
  const table = within(figure).getByRole('table', { name: 'Selected quarter values' });
  const countRow = within(table).getByRole('rowheader', { name: 'Observed count' }).closest('tr')!;
  expect(within(countRow).getByRole('cell').textContent).toBe('2 of 8 tickets');
  const windowRow = within(table).getByRole('rowheader', { name: 'UTC reporting window' }).closest('tr')!;
  expect(within(windowRow).getByRole('cell').textContent).toBe(
    `${year}-01-01T00:00:00Z (inclusive) to ${year}-04-01T00:00:00Z (exclusive)`);
  const cutoffRow = within(table).getByRole('rowheader', { name: 'Source cutoff (UTC)' }).closest('tr')!;
  expect(within(cutoffRow).getByRole('cell').textContent).toBe(q1().observation.sourceCutoffUtc);
  expect(container.querySelector('meter')?.getAttribute('value')).toBe('2');
  expect(container.querySelector('meter')?.getAttribute('max')).toBe('8');
  expect(within(figure).getByText(q1().observation.sourceCutoffUtc)).toBeTruthy();
  expect(screen.getByText('2 / 8 (25%)')).toBeTruthy();
});

it('discards a late prior-quarter response and keeps the newest result', async () => {
  let resolveOld: (response: Response) => void = () => { throw new Error('Old request was not created'); };
  const oldResponse = new Promise<Response>(resolve => { resolveOld = resolve; });
  const q2 = {
    ...dashboardQuarter(), quarter: 2, metric: 'VERIFIED_RESOLUTIONS', selectedCount: 6,
    period: {
      ...q1(), startUtc: `${year}-04-01T00:00:00Z`, endUtc: `${year}-07-01T00:00:00Z`,
      observation: { ...q1().observation, snapshotId: 'trend-q2', sourceCutoffUtc: `${year}-07-02T00:00:00Z`,
        tickets: { ...q1().observation.tickets, verifiedResolvedInWindow: 6 } },
    },
    freshness: { ...series().freshness, sourceCutoffUtc: `${year}-07-02T00:00:00Z`, sourceAgeSeconds: 136 * 86400 },
  };
  const fetch = vi.fn().mockResolvedValueOnce(Response.json(series()))
    .mockReturnValueOnce(oldResponse).mockResolvedValueOnce(Response.json(q2));
  vi.stubGlobal('fetch', fetch);
  const user = userEvent.setup();
  render(<Dashboard tenantId={tenantId} />);
  await screen.findByText('3 / 10 (30%)');
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '1');
  await user.selectOptions(screen.getByLabelText('Metric'), 'SLA_BREACHES');
  const submit = screen.getByRole('button', { name: 'Show quarter' });
  await user.click(submit);
  expect(screen.queryByText('3 / 10 (30%)')).toBeNull();
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '2');
  await user.selectOptions(screen.getByLabelText('Metric'), 'VERIFIED_RESOLUTIONS');
  await user.click(submit);
  expect(await screen.findByText('6 tickets')).toBeTruthy();
  expect(fetch.mock.calls[1][1].signal.aborted).toBe(true);
  await act(async () => resolveOld(Response.json(dashboardQuarter())));
  expect(within(screen.getByRole('figure')).getByText(`${year}-07-02T00:00:00Z`)).toBeTruthy();
  expect(screen.queryByText('2 of 8 tickets')).toBeNull();
});

it.each([
  ['tenant', { tenantId: '22222222-2222-4222-8222-222222222222' }],
  ['window', { quarter: 2 }],
  ['metric', { metric: 'VERIFIED_RESOLUTIONS' }],
  ['count', { selectedCount: 3 }],
])('withholds a response with mismatched %s', async (_, mismatch) => {
  const fetch = vi.fn().mockResolvedValueOnce(Response.json(series()))
    .mockResolvedValueOnce(Response.json({ ...dashboardQuarter(), ...mismatch }));
  vi.stubGlobal('fetch', fetch);
  const user = userEvent.setup();
  render(<Dashboard tenantId={tenantId} />);
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '1');
  await user.selectOptions(screen.getByLabelText('Metric'), 'SLA_BREACHES');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  expect((await screen.findByRole('alert')).textContent).toMatch(/could not be loaded/);
  expect(screen.queryByRole('figure')).toBeNull();
  expect(screen.queryByText('3 / 10 (30%)')).toBeNull();
});

it('rejects an invalid year without requesting or showing an older selection', async () => {
  const fetch = vi.fn().mockResolvedValueOnce(Response.json(series()));
  vi.stubGlobal('fetch', fetch);
  const user = userEvent.setup();
  render(<Dashboard tenantId={tenantId} />);
  await screen.findByText('3 / 10 (30%)');
  const yearInput = screen.getByLabelText('UTC year');
  await user.clear(yearInput);
  await user.type(yearInput, '9999');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  expect((await screen.findByRole('alert')).textContent).toContain('1 through 9998');
  expect(fetch).toHaveBeenCalledTimes(1);
  expect(screen.queryByText('3 / 10 (30%)')).toBeNull();
});

it('shows exact zero-population counts without drawing a proportional mark', async () => {
  const payload = dashboardQuarter();
  payload.selectedCount = 0;
  Object.assign(payload.period.observation.tickets, {
    slaEvaluatedAtCutoff: 0, slaBreachedAtCutoff: 0, slaBreachPercent: null,
  });
  vi.stubGlobal('fetch', vi.fn().mockResolvedValueOnce(Response.json(series()))
    .mockResolvedValueOnce(Response.json(payload)));
  const user = userEvent.setup();
  const { container } = render(<Dashboard tenantId={tenantId} />);
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '1');
  await user.selectOptions(screen.getByLabelText('Metric'), 'SLA_BREACHES');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  const table = await screen.findByRole('table', { name: 'Selected quarter values' });
  expect(within(table).getByRole('cell', { name: '0 of 0 tickets' })).toBeTruthy();
  expect(container.querySelector('meter')).toBeNull();
  expect(screen.getByText('0 / 0 (Unavailable)')).toBeTruthy();
  expect(screen.getByText('Rate unavailable for an empty population.')).toBeTruthy();
  expect(screen.queryByText('0%')).toBeNull();
});

function noObservation() {
  return {
    ...series().freshness, status: 'NO_OBSERVATION', sourceCutoffUtc: null,
    importedAtUtc: null, sourceAgeSeconds: null, importAgeSeconds: null,
  };
}

it('explains the scope of a missing import and gives the reader a safe next action', async () => {
  const annual = series();
  const empty = { ...annual, freshness: noObservation(), buckets: annual.buckets.map(period => ({
    ...period, status: 'MISSING_WINDOW', observation: null,
  })) };
  const gap = { ...dashboardQuarter(), selectedCount: null, freshness: noObservation(), period: empty.buckets[0] };
  vi.stubGlobal('fetch', vi.fn().mockResolvedValueOnce(Response.json(empty))
    .mockResolvedValueOnce(Response.json(gap)));
  const user = userEvent.setup();
  render(<Dashboard tenantId={tenantId} />);
  expect(await screen.findByText('No imported snapshot covers the selected period.')).toBeTruthy();
  expect(screen.getByText(/ask an authorized import reviewer/)).toBeTruthy();
  expect(screen.queryByRole('figure')).toBeNull();
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '1');
  await user.selectOptions(screen.getByLabelText('Metric'), 'SLA_BREACHES');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  expect(await screen.findByText('No imported snapshot covers the selected period.')).toBeTruthy();
  expect(screen.queryByRole('table')).toBeNull();
  expect(screen.queryByText(/0%|observed zero/i)).toBeNull();
});

it('preserves other observations when a v0 snapshot lacks ticket fields', async () => {
  const quarter = dashboardQuarter();
  const period = { ...quarter.period, observation: {
    ...quarter.period.observation, sourceSchemaVersion: 'gaugeit.patchit.provisional.0', tickets: null,
  } };
  vi.stubGlobal('fetch', vi.fn().mockResolvedValueOnce(Response.json(series()))
    .mockResolvedValueOnce(Response.json({ ...quarter, period, selectedCount: null })));
  const user = userEvent.setup();
  render(<Dashboard tenantId={tenantId} />);
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '1');
  await user.selectOptions(screen.getByLabelText('Metric'), 'SLA_BREACHES');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  expect(await screen.findByText('The selected metric is unavailable for this quarter.')).toBeTruthy();
  expect(screen.getByText(/Choose a metric supported by this snapshot/)).toBeTruthy();
  expect(screen.getByText('3 / 10 (30%)')).toBeTruthy();
  expect(screen.queryByRole('figure')).toBeNull();
});

it('limits a measured zero to the stated population and historical cutoff', async () => {
  const payload = dashboardQuarter();
  payload.selectedCount = 0;
  Object.assign(payload.period.observation.tickets, { slaBreachedAtCutoff: 0, slaBreachPercent: 0 });
  vi.stubGlobal('fetch', vi.fn().mockResolvedValueOnce(Response.json(series()))
    .mockResolvedValueOnce(Response.json(payload)));
  const user = userEvent.setup();
  const { container } = render(<Dashboard tenantId={tenantId} />);
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '1');
  await user.selectOptions(screen.getByLabelText('Metric'), 'SLA_BREACHES');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  expect(await screen.findByText('Observed zero for the selected metric.')).toBeTruthy();
  expect(screen.getByText(/Use these figures as historical evidence/)).toBeTruthy();
  expect(screen.getByText('0 of 8 tickets')).toBeTruthy();
  expect(container.querySelector('meter')?.getAttribute('value')).toBe('0');
  expect(screen.queryByText(/healthy|compliant|certified/i)).toBeNull();
});

it('withholds all claims when an annual source window fails integrity checks', async () => {
  const annual = series();
  const rejected = { ...annual, freshness: noObservation(), buckets: [
    { ...annual.buckets[0], status: 'OVERLAPPING_WINDOWS', observation: null },
    ...annual.buckets.slice(1),
  ] };
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(Response.json(rejected)));
  render(<Dashboard tenantId={tenantId} />);
  expect(await screen.findByText('The source window could not be verified.')).toBeTruthy();
  expect(screen.getByText(/Overlapping source windows/)).toBeTruthy();
  expect(screen.queryByText(/No imported snapshot|0%|observed zero|healthy|certified/i)).toBeNull();
  expect(screen.queryByRole('figure')).toBeNull();
});

it('clears previous figures after an API failure and retries only the submitted selection', async () => {
  const fetch = vi.fn().mockResolvedValueOnce(Response.json(series()))
    .mockResolvedValueOnce(new Response('private upstream details', { status: 503 }))
    .mockResolvedValueOnce(Response.json(dashboardQuarter()));
  vi.stubGlobal('fetch', fetch);
  const user = userEvent.setup();
  render(<Dashboard tenantId={tenantId} />);
  await screen.findByText('3 / 10 (30%)');
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '1');
  await user.selectOptions(screen.getByLabelText('Metric'), 'SLA_BREACHES');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  expect((await screen.findByRole('alert')).textContent).toContain('The dashboard preview could not be loaded.');
  expect(screen.queryByText(/private upstream details|3 \/ 10|0%|observed zero/i)).toBeNull();
  expect(screen.queryByRole('figure')).toBeNull();
  await user.selectOptions(screen.getByLabelText('UTC quarter'), '2');
  await user.click(screen.getByRole('button', { name: 'Retry dashboard request' }));
  expect(await screen.findByText('2 of 8 tickets')).toBeTruthy();
  expect(fetch.mock.calls[2][0]).toBe(fetch.mock.calls[1][0]);
  expect(fetch.mock.calls[2][1]).toMatchObject({ credentials: 'same-origin', cache: 'no-store' });
  expect(fetch.mock.calls[2][1].method).toBeUndefined();
});

it('shows access guidance without a retry or retained posture figures after denial', async () => {
  const fetch = vi.fn().mockResolvedValueOnce(Response.json(series()))
    .mockResolvedValueOnce(new Response(null, { status: 403 }));
  vi.stubGlobal('fetch', fetch);
  const user = userEvent.setup();
  render(<Dashboard tenantId={tenantId} />);
  await screen.findByText('3 / 10 (30%)');
  await user.click(screen.getByRole('button', { name: 'Show quarter' }));
  expect((await screen.findByRole('alert')).textContent).toContain('Check your session access');
  expect(screen.queryByRole('button', { name: 'Retry dashboard request' })).toBeNull();
  expect(screen.queryByText('3 / 10 (30%)')).toBeNull();
  expect(screen.queryByRole('figure')).toBeNull();
});
