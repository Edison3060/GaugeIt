import { cleanup, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { afterEach, expect, test, vi } from 'vitest';
import { App } from './App';

const tenantId = '00000000-0000-4000-8000-000000000001';
const reportPath = `/api/v1/tenants/${tenantId}/framework-report`;
const digest = '8532e7725c657ca9259e847f8f46e599c70cb61b32a5a8213eb801deed4998ae';

function report() {
  const source = {
    snapshotId: 'synthetic-q1',
    sourceNamespace: 'PatchIt-mock',
    schemaVersion: 'gaugeit.patchit.provisional.0',
    producerRevision: 'synthetic-fixture-1',
    digest,
    startUtc: '2026-01-01T00:00:00Z',
    endUtc: '2026-04-01T00:00:00Z',
    cutoffUtc: '2026-04-02T00:00:00Z',
    reportingTimezone: 'UTC',
    populationMethodId: 'distinct-eligible-assets-v0',
    affectedAssets: 3,
    eligibleAssets: 10,
    excludedAssets: 2,
  };
  const evidence = {
    signal: 'SYNTHETIC_AGGREGATE_POSTURE',
    directEvidence: 'UNAVAILABLE',
    exceptions: 'UNAVAILABLE',
  };
  return {
    dataStatus: 'SYNTHETIC_ADVISORY',
    controls: [
      {
        key: { frameworkId: 'ISO-27001', edition: '2022', controlId: 'A.8.8' },
        mappings: [{
          source, reviewState: 'REVIEWED', reviewedAtUtc: '2026-11-26T14:00:00.123456Z',
          evidence: { ...evidence, validationRequirement: 'DIRECT_CONTROL_TEST_REQUIRED' },
        }],
      },
      {
        key: { frameworkId: 'PCI-DSS', edition: '4.0.1', controlId: '6.3.3' },
        mappings: [{
          source, reviewState: 'CANDIDATE', reviewedAtUtc: null,
          evidence: { ...evidence, validationRequirement: 'REVIEW_REQUIRED' },
        }],
      },
      {
        key: { frameworkId: 'SOC-2', edition: '2017-TSC-2022-POF', controlId: 'CC7.1' },
        mappings: [],
      },
    ],
  };
}

function mount(role: 'CISO' | 'REVIEWER' | 'BOARD_VIEWER', payload: unknown, status = 200, path = '/controls') {
  const request = vi.fn(async (url: string) => {
    if (url === '/api/v1/auth/session') {
      return Response.json({ username: 'local-reviewer', tenantId, role, source: 'SERVER_SESSION' });
    }
    if (url === reportPath) return Response.json(payload, { status });
    throw new Error(`Unexpected URL ${url}`);
  });
  vi.stubGlobal('fetch', request);
  render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>);
  return request;
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

test('a reviewer can navigate to the complete advisory report and read its source facts', async () => {
  const request = mount('REVIEWER', report(), 200, '/dashboard');
  const user = userEvent.setup();
  await user.click(await screen.findByRole('link', { name: 'Controls' }));
  const iso = within(await screen.findByRole('region', { name: 'ISO-27001 / 2022 / A.8.8' }));
  const pci = within(screen.getByRole('region', { name: 'PCI-DSS / 4.0.1 / 6.3.3' }));
  const soc = within(screen.getByRole('region', { name: 'SOC-2 / 2017-TSC-2022-POF / CC7.1' }));
  expect(iso.getByText('Reviewed')).toBeTruthy();
  expect(pci.getByText('Candidate')).toBeTruthy();
  expect(iso.getByText(/3 affected of 10 eligible distinct assets.*2 excluded/)).toBeTruthy();
  expect(iso.getByText('2026-04-02T00:00:00Z').getAttribute('datetime')).toBe('2026-04-02T00:00:00Z');
  expect(iso.getByText(/Direct control-test evidence unavailable/)).toBeTruthy();
  expect(soc.getByText('No advisory mapping available.')).toBeTruthy();
  const provenance = iso.getByText('Source provenance');
  await user.click(provenance);
  expect(provenance.closest('details')?.open).toBe(true);
  expect(iso.getByText(digest)).toBeTruthy();
  expect(request).toHaveBeenCalledWith(reportPath, expect.objectContaining({
    cache: 'no-store', credentials: 'same-origin',
  }));
});

test('does not fetch the preview using an unapproved board session', async () => {
  const request = mount('BOARD_VIEWER', report());
  expect((await screen.findByRole('alert')).textContent).toContain('requires CISO or reviewer access');
  expect(screen.queryByRole('link', { name: 'Controls' })).toBeNull();
  expect(request).toHaveBeenCalledTimes(1);
});

test.each([403, 503])('hides figures after a denied or unavailable HTTP %s response', async status => {
  mount('REVIEWER', report(), status);
  expect(await screen.findByRole('alert')).toBeTruthy();
  expect(screen.queryByText('Reviewed')).toBeNull();
  expect(screen.queryByText(/affected of/)).toBeNull();
});

test.each([
  ['cross-framework equivalence', () => {
    const sample = report();
    return { ...sample, controls: [{ ...sample.controls[0], equivalentTo: sample.controls[1].key }] };
  }],
  ['unsupported control state', () => {
    const sample = report();
    sample.controls[0].mappings[0].reviewState = 'CERTIFIED';
    return sample;
  }],
  ['empty filtered coverage', () => ({ ...report(), controls: [] })],
  ['invalid cutoff', () => {
    const sample = report();
    sample.controls[0].mappings[0].source.cutoffUtc = '2026-03-31T23:59:59Z';
    return sample;
  }],
])('fails closed on %s in the response', async (_description, payload) => {
  mount('REVIEWER', payload());
  expect((await screen.findByRole('alert')).textContent).toContain('The full framework report could not be verified.');
  expect(screen.queryByText('Reviewed')).toBeNull();
  expect(screen.queryByText(/affected of|100%/)).toBeNull();
});
