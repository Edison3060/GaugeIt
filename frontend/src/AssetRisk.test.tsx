import { cleanup, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, expect, test } from 'vitest';
import { parseAssetRisk } from './assetRisk';
import { AssetRisk } from './pages/AssetRisk';

function observed() {
  return {
    status: 'OBSERVED',
    methodId: 'fixture-open-critical-assignment-count-v1',
    populationMethod: 'fixture-complete-distinct-assets-v1',
    period: {
      startUtc: '2026-01-01T00:00:00Z',
      endUtc: '2026-04-01T00:00:00Z',
      cutoffUtc: '2026-04-02T00:00:00Z',
      fixtureSha256: 'a'.repeat(64),
    },
    groups: [
      { group: 'EDGE', eligibleAssets: 3, assignments: { critical: 3, high: 1, medium: 1, low: 0, info: 0, unknown: 1 } },
      { group: 'INTERNAL', eligibleAssets: 3, assignments: { critical: 1, high: 2, medium: 0, low: 0, info: 0, unknown: 0 } },
    ],
  };
}

afterEach(cleanup);

test('reads known counts, denominator, period and legend with keyboard and table semantics', async () => {
  const view = parseAssetRisk(observed());
  if (!view) throw new Error('Known dataset failed validation');
  render(<AssetRisk view={view} />);

  const table = screen.getByRole('table', { name: /open ticket–asset assignments/i });
  expect(within(table).getAllByRole('rowheader').map(cell => cell.textContent)).toEqual(['Edge', 'Internal']);
  expect(within(table).getByRole('columnheader', { name: 'Eligible assets' }).getAttribute('scope')).toBe('col');
  const edgeCritical = within(table).getByRole('cell', { name: 'Edge, Critical, 3 open assignments, 3 eligible assets' });
  const edgeLow = within(table).getByRole('cell', { name: 'Edge, Low, 0 open assignments, 3 eligible assets' });
  expect(edgeCritical.textContent).toBe('3');
  expect(edgeLow.textContent).toBe('0');
  expect(within(table).getByRole('cell', { name: 'Internal, High, 2 open assignments, 3 eligible assets' })).toBeTruthy();
  expect(screen.getByText('2026-01-01T00:00:00Z').getAttribute('datetime')).toBe('2026-01-01T00:00:00Z');
  expect(screen.getByText('2026-04-01T00:00:00Z')).toBeTruthy();
  expect(screen.getByText('2026-04-02T00:00:00Z')).toBeTruthy();
  const keyboard = userEvent.setup();
  await keyboard.tab();
  expect(document.activeElement).toBe(edgeCritical);
  await keyboard.tab();
  expect(document.activeElement?.getAttribute('aria-label')).toBe('Edge, High, 1 open assignments, 3 eligible assets');
  expect(screen.getByText(/unshaded cells contain zero/i)).toBeTruthy();
});

test('renders withheld evidence as a status without an aggregate, timing or legend', () => {
  const { methodId, populationMethod } = observed();
  const view = parseAssetRisk({ status: 'WITHHELD', period: null, groups: [], methodId, populationMethod });
  if (!view) throw new Error('Withheld status failed validation');
  render(<AssetRisk view={view} />);
  expect(screen.getByRole('status').textContent).toMatch(/minimum cohort rule/);
  expect(screen.queryByRole('table')).toBeNull();
  expect(screen.queryByText(/source cutoff/i)).toBeNull();
});

test('fails closed on incomplete populations, tiny groups or an invalid cutoff', () => {
  const value = observed();
  const [edge] = value.groups;
  const invalid = [
    { ...value, groups: [{ ...edge, eligibleAssets: undefined }] },
    { ...value, groups: [{ ...edge, eligibleAssets: 2 }] },
    { ...value, groups: [{ ...edge, assignments: { ...edge.assignments, low: -1 } }] },
    { ...value, groups: [{ ...edge, alias: 'unapproved' }] },
    { ...value, groups: [edge, edge] },
    { ...value, period: { ...value.period, cutoffUtc: value.period.startUtc } },
    { ...value, status: 'WITHHELD' },
  ];
  for (const sample of invalid) expect(parseAssetRisk(sample)).toBeNull();
  expect(value.groups[0]).toBe(edge);
  expect(edge.eligibleAssets).toBe(3);
});
