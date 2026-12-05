import { cleanup, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { afterEach, expect, it, vi } from 'vitest';
import { App } from './App';

const tenantId = '11111111-1111-4111-8111-111111111111';
const year = new Date().getUTCFullYear();

function knownSeries() {
  const dates = [`${year}-01-01`, `${year}-04-01`, `${year}-07-01`, `${year}-10-01`, `${year + 1}-01-01`];
  const utc = (date: string) => `${date}T00:00:00Z`;
  const cases = [
    { assets: [10, 3, 2, 30], tickets: [12, 5, 3, 8, 2, 25] },
    { assets: [12, 0, 1, 0], tickets: [10, 4, 6, 5, 0, 0] },
    { assets: [0, 0, 2, null], tickets: [4, 2, 1, 0, 0, null] },
  ];
  return {
    year, cadence: 'QUARTERLY', dataStatus: 'SYNTHETIC_NOT_APPROVED',
    buckets: dates.slice(0, 4).map((date, i) => ({
      startUtc: utc(date), endUtc: utc(dates[i + 1]), status: i < 3 ? 'OBSERVED' : 'MISSING_WINDOW',
      observation: i < 3 ? {
        snapshotId: `trend-q${i + 1}`, sourceSchemaVersion: 'gaugeit.patchit.provisional.1',
        producerRevision: 'synthetic-trend-v1', sourceDigest: 'a'.repeat(64),
        sourceCutoffUtc: utc(dates[i + 1].replace(/01$/, '02')),
        populationMethodId: 'distinct-eligible-assets-v0',
        eligibleAssets: cases[i].assets[0], affectedAssets: cases[i].assets[1],
        excludedAssets: cases[i].assets[2], affectedPercent: cases[i].assets[3],
        tickets: {
          methodId: 'synthetic-distinct-ticket-window-v1',
          populationAtCutoff: cases[i].tickets[0], openAtCutoff: cases[i].tickets[1],
          verifiedResolvedInWindow: cases[i].tickets[2], slaEvaluatedAtCutoff: cases[i].tickets[3],
          slaBreachedAtCutoff: cases[i].tickets[4], slaBreachPercent: cases[i].tickets[5],
        },
      } : null,
    })),
  };
}

function openTrends(result: Response) {
  const fetch = vi.fn().mockResolvedValueOnce(Response.json({
    username: 'fixture-reviewer', tenantId, role: 'REVIEWER', source: 'SERVER_SESSION',
  })).mockResolvedValueOnce(result);
  vi.stubGlobal('fetch', fetch);
  const view = render(<MemoryRouter initialEntries={['/trends']}><App /></MemoryRouter>);
  return { ...view, fetch };
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

it('renders three exact ticket count sets, labeled axes and the accessible source table', async () => {
  const view = openTrends(Response.json(knownSeries()));
  const table = await screen.findByRole('table', { name: `Posture observations for ${year} (UTC)` });
  expect(view.fetch.mock.calls[1][0]).toBe(`/api/v1/tenants/${tenantId}/trends?year=${year}&cadence=QUARTERLY`);
  expect(screen.getByText('Tickets')).toBeTruthy();
  expect(screen.getByText(`UTC reporting period (${year})`)).toBeTruthy();
  expect([...view.container.querySelectorAll('.trend-scale span')].map(el => el.textContent))
    .toEqual(['6', '3', '0']);
  expect([...view.container.querySelectorAll('.trend-period-label')].map(el => el.textContent))
    .toEqual(['Q1', 'Q2', 'Q3', 'Q4']);
  expect([...view.container.querySelectorAll('[data-count]')].map(el => el.getAttribute('data-count')))
    .toEqual(['5', '3', '2', '4', '6', '0', '2', '1', '0']);
  const rows = within(table).getAllByRole('row');
  expect(within(rows[1]).getByRole('rowheader').textContent).toContain(`${year}-01-01 to ${year}-04-01`);
  expect(within(rows[1]).getByText(`${year}-04-02T00:00:00Z`)).toBeTruthy();
  expect(within(rows[1]).getByText('25%')).toBeTruthy();
  expect(within(rows[2]).getByText('0 / 5')).toBeTruthy();
  expect(within(rows[2]).getAllByText('0%')).toHaveLength(2);
  expect(within(rows[3]).getAllByText('Unavailable')).toHaveLength(2);
});

it('shows missing and legacy periods as gaps while preserving a measured zero', async () => {
  const series = knownSeries();
  const legacy = series.buckets[0].observation!;
  legacy.sourceSchemaVersion = 'gaugeit.patchit.provisional.0';
  const view = openTrends(Response.json({
    ...series,
    buckets: series.buckets.map((bucket, i) => i === 0
      ? { ...bucket, observation: { ...legacy, tickets: null } }
      : i === 2 ? { ...bucket, observation: null, status: 'MISSING_WINDOW' } : bucket),
  }));
  const table = await screen.findByRole('table');
  const rows = within(table).getAllByRole('row');
  expect(within(rows[1]).getAllByText('Unavailable')).toHaveLength(5);
  expect(within(rows[2]).getAllByText('0%')).toHaveLength(2);
  expect(within(rows[3]).getByText('Missing period')).toBeTruthy();
  expect([...view.container.querySelectorAll('[data-state=gap]')].map(el => el.getAttribute('data-period')))
    .toEqual(['Q1', 'Q3', 'Q4']);
  expect(view.container.querySelectorAll('[data-count="0"]')).toHaveLength(1);
});

it('renders a fractional measured rate without rounding it to an apparent zero', async () => {
  const series = knownSeries();
  const tickets = series.buckets[0].observation!.tickets;
  tickets.populationAtCutoff = 100_000_000;
  tickets.slaEvaluatedAtCutoff = 100_000_000;
  tickets.slaBreachedAtCutoff = 1;
  tickets.slaBreachPercent = 0.000001;
  openTrends(Response.json(series));
  expect(await screen.findByText('0.000001%')).toBeTruthy();
});

it('does not show a table if a missing window contains fabricated values', async () => {
  const series = knownSeries();
  series.buckets[1].status = 'MISSING_WINDOW';
  openTrends(Response.json(series));
  expect((await screen.findByRole('alert')).textContent).toBe('Trend periods could not be loaded.');
  expect(screen.queryByRole('table')).toBeNull();
});

it('keeps the trend view empty when preview access is denied', async () => {
  openTrends(new Response(null, { status: 403 }));
  expect((await screen.findByRole('alert')).textContent).toBe('Trend preview is unavailable for this session.');
  expect(screen.queryByRole('table')).toBeNull();
});

function mttrSeries() {
  const series = knownSeries();
  return {
    ...series,
    buckets: series.buckets.map((bucket, i) => i >= 2 ? bucket : {
      ...bucket,
      observation: {
        ...bucket.observation!,
        sourceSchemaVersion: 'gaugeit.patchit.provisional.2',
        mttr: {
          methodId: 'synthetic-import-to-verified-v1', cohortId: 'synthetic-all-verified-v1',
          policyRevision: 'synthetic-policy-v1', totalResolutionSeconds: i === 0 ? 5400 : 8100,
          resolvedTickets: i === 0 ? 3 : 6, meanSeconds: i === 0 ? 1800 : 1350,
        },
      },
      mttrComparison: {
        status: i === 0 ? 'NO_PREVIOUS_WINDOW' : 'AVAILABLE',
        absoluteChangeSeconds: i === 0 ? null : -450, percentChange: i === 0 ? null : -25,
      },
    }),
  };
}

it('displays matched duration windows, UTC cutoffs, counts and both signed changes', async () => {
  openTrends(Response.json(mttrSeries()));
  const table = await screen.findByRole('table', { name: 'Mean time to remediation (MTTR) by UTC period' });
  const rows = within(table).getAllByRole('row');
  expect(within(rows[1]).getByText('1800 s')).toBeTruthy();
  expect(within(rows[1]).getByText('3')).toBeTruthy();
  expect(within(rows[1]).getByText('No adjacent observed period')).toBeTruthy();
  expect(within(rows[2]).getByText(`${year}-07-02T00:00:00Z`)).toBeTruthy();
  expect(within(rows[2]).getByText('1350 s')).toBeTruthy();
  expect(within(rows[2]).getByText('6')).toBeTruthy();
  expect(within(rows[2]).getByText('-450 s')).toBeTruthy();
  expect(within(rows[2]).getByText('-25%')).toBeTruthy();
  expect(within(rows[2]).getByText(/All verified resolutions/)).toBeTruthy();
  expect(within(rows[3]).getByText('No MTTR evidence')).toBeTruthy();
  expect(within(rows[4]).getByText('Missing period')).toBeTruthy();
});

it('renders an explicit zero-baseline caveat without supplying a percentage', async () => {
  const series = mttrSeries();
  const buckets = series.buckets.map((bucket, i) => i === 1 ? {
    ...bucket,
    mttrComparison: { status: 'ZERO_BASELINE', absoluteChangeSeconds: 1350, percentChange: null },
  } : bucket);
  openTrends(Response.json({ ...series, buckets }));
  const table = await screen.findByRole('table', { name: 'Mean time to remediation (MTTR) by UTC period' });
  const row = within(table).getAllByRole('row')[2];
  expect(within(row).getByText('Unavailable')).toBeTruthy();
  expect(within(row).getByText('Percentage unavailable because the previous mean was zero')).toBeTruthy();
});

it('rejects duration changes supplied for incompatible cohorts', async () => {
  const series = mttrSeries();
  const buckets = series.buckets.map((bucket, i) => i === 1 ? {
    ...bucket,
    mttrComparison: { status: 'COHORT_CHANGED', absoluteChangeSeconds: -450, percentChange: -25 },
  } : bucket);
  openTrends(Response.json({ ...series, buckets }));
  expect((await screen.findByRole('alert')).textContent).toBe('Trend periods could not be loaded.');
  expect(screen.queryByRole('table')).toBeNull();
});

function freshnessSeries(sourceAgeSeconds: number) {
  const series = knownSeries();
  const sourceCutoffUtc = series.buckets[2].observation!.sourceCutoffUtc;
  const asOf = Date.parse(sourceCutoffUtc) + sourceAgeSeconds * 1000;
  const importedAtUtc = new Date(Date.parse(sourceCutoffUtc) + (7776000 - 3600) * 1000).toISOString();
  return {
    ...series,
    freshness: {
      status: sourceAgeSeconds >= 7776000 ? 'STALE' : 'WITHIN_THRESHOLD',
      asOfUtc: new Date(asOf).toISOString(), sourceCutoffUtc, importedAtUtc,
      sourceAgeSeconds, importAgeSeconds: sourceAgeSeconds - 7776000 + 3600,
      staleAfterSeconds: 7776000,
    },
  };
}

it('marks the source stale from the refreshed server assessment even when import is recent', async () => {
  const before = freshnessSeries(7775999);
  const next = freshnessSeries(7776000);
  const view = openTrends(Response.json(before));
  view.fetch.mockResolvedValueOnce(Response.json(next));

  await screen.findByText(before.freshness.importedAtUtc);
  expect(screen.queryByText('Source data is stale.')).toBeNull();
  screen.getByRole('button', { name: 'Show periods' }).click();

  const heading = await screen.findByText('Source data is stale.');
  const banner = heading.closest('[role="status"]') as HTMLElement;
  expect(within(banner).getByText(next.freshness.sourceCutoffUtc)).toBeTruthy();
  expect(within(banner).getByText(next.freshness.importedAtUtc)).toBeTruthy();
  expect(banner.textContent).toContain('90 elapsed days ago');
});

it('renders unavailable age without implying freshness when stored times are inconsistent', async () => {
  const series = freshnessSeries(7776000);
  openTrends(Response.json({
    ...series,
    freshness: {
      ...series.freshness, status: 'INVALID_TIME_ORDER', importedAtUtc: `${year + 2}-01-01T00:00:00Z`,
      sourceAgeSeconds: null, importAgeSeconds: null,
    },
  }));
  const caveat = await screen.findByText('Source freshness is unavailable because the timestamps are inconsistent.');
  const banner = caveat.closest('[role="status"]') as HTMLElement;
  expect(within(banner).getByText(series.freshness.sourceCutoffUtc)).toBeTruthy();
  expect(banner.textContent).not.toContain('elapsed days ago');
  expect(screen.queryByText('Source data is stale.')).toBeNull();
});

it('fails closed when a reported fresh status contradicts source age', async () => {
  const series = freshnessSeries(7776000);
  openTrends(Response.json({ ...series, freshness: { ...series.freshness, status: 'WITHIN_THRESHOLD' } }));
  expect((await screen.findByRole('alert')).textContent).toBe('Trend periods could not be loaded.');
  expect(screen.queryByRole('table')).toBeNull();
});

it('allows keyboard users to reach the trend table and return to the period controls', async () => {
  const user = userEvent.setup();
  openTrends(Response.json(knownSeries()));
  await screen.findByRole('table', { name: `Posture observations for ${year} (UTC)` });

  screen.getByRole('spinbutton', { name: 'UTC year' }).focus();
  await user.tab();
  expect(document.activeElement).toBe(screen.getByRole('combobox', { name: 'Reporting period' }));
  await user.tab();
  expect(document.activeElement).toBe(screen.getByRole('button', { name: 'Show periods' }));
  await user.tab();
  expect(document.activeElement).toBe(screen.getByRole('region', { name: 'Trend values' }));
  await user.tab({ shift: true });
  expect(document.activeElement).toBe(screen.getByRole('button', { name: 'Show periods' }));
});

it('renders candidate overflow as unavailable without chart values or provenance', async () => {
  const series = knownSeries();
  const view = openTrends(Response.json({
    ...series, buckets: series.buckets.map(bucket => ({
      ...bucket, status: 'CANDIDATE_LIMIT', observation: null,
    })),
  }));

  await screen.findByRole('table', { name: `Posture observations for ${year} (UTC)` });
  expect(screen.getAllByText('Too many source windows to verify')).toHaveLength(4);
  expect(view.container.querySelector('[data-count]')).toBeNull();
  expect(screen.queryByText('Provenance')).toBeNull();
});
