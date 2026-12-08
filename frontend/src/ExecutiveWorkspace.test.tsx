import { afterEach, describe, expect, it, vi } from 'vitest';
import { cleanup, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { App } from './App';

const TENANT_ID = '11111111-1111-4111-8111-111111111111';

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

describe('ExecutiveWorkspace live Resolve posture view', () => {
  it('renders live Resolve posture KPIs, severity counts, and Executive Brief download for email accounts', async () => {
    const fetchMock = vi.fn().mockImplementation(async (url: string) => {
      if (url === '/api/v1/auth/session') {
        return {
          status: 200,
          ok: true,
          json: async () => ({
            username: 'ciso@acme.com',
            tenantId: TENANT_ID,
            role: 'CISO',
            source: 'SERVER_SESSION',
          }),
        };
      }
      if (url === `/api/v1/tenants/${TENANT_ID}/executive-dashboard`) {
        return {
          status: 200,
          ok: true,
          json: async () => ({
            tenantId: TENANT_ID,
            organizationName: 'Acme Security Leadership',
            snapshots: [
              {
                snapshotId: 'sha256-abcdef1234567890',
                sourceNamespace: 'Resolve',
                sourceSchemaVersion: 'resolve-posture-export/0',
                synthetic: false,
                reportingStartUtc: '2026-12-01T00:00:00Z',
                reportingEndUtc: '2027-01-01T00:00:00Z',
                sourceCutoffUtc: '2026-12-06T09:00:00Z',
                ingestedAt: '2026-12-06T09:05:00Z',
                eligibleAssets: 5,
                affectedAssets: 2,
                excludedAssets: 0,
                affectedPercent: 40,
                ticketPopulation: 3,
                ticketsOpen: 2,
                ticketsVerifiedResolved: 1,
                ticketsSlaEvaluated: 3,
                ticketsSlaBreached: 0,
                openCritical: 1,
                openHigh: 1,
                openMedium: 0,
                openLow: 0,
                openInfo: 0,
                riskAccepted: 0,
                reopenedInPeriod: 0,
                meanResolutionSeconds: 3600,
              },
            ],
          }),
        };
      }
      if (url === `/api/v1/tenants/${TENANT_ID}/controls`) {
        return { status: 200, ok: true, json: async () => [] };
      }
      return { status: 404, ok: false };
    });
    vi.stubGlobal('fetch', fetchMock);

    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <App />
      </MemoryRouter>,
    );

    expect(await screen.findByText('Acme Security Leadership')).toBeTruthy();
    expect(screen.getByText('2 / 5')).toBeTruthy();
    const briefLink = screen.getByRole('link', { name: 'Download Executive Brief' });
    expect(briefLink.getAttribute('href')).toBe(`/api/v1/tenants/${TENANT_ID}/executive-brief`);
  });

  it.each([
    ['/trends', 'Posture Trends'],
    ['/asset-risk', 'Asset Risk Exposure'],
    ['/controls', 'Framework Control Mappings'],
    ['/reports', 'Executive Reports'],
    ['/imports', 'Posture Snapshot Imports'],
  ])('renders distinct section heading on %s', async (route, heading) => {
    const fetchMock = vi.fn().mockImplementation(async (url: string) => {
      if (url === '/api/v1/auth/session') {
        return {
          status: 200,
          ok: true,
          json: async () => ({
            username: 'ciso@acme.com',
            tenantId: TENANT_ID,
            role: 'CISO',
            source: 'SERVER_SESSION',
          }),
        };
      }
      if (url === `/api/v1/tenants/${TENANT_ID}/executive-dashboard`) {
        return {
          status: 200,
          ok: true,
          json: async () => ({
            tenantId: TENANT_ID,
            organizationName: 'Acme Security Leadership',
            snapshots: [],
          }),
        };
      }
      if (url === `/api/v1/tenants/${TENANT_ID}/controls`) {
        return { status: 200, ok: true, json: async () => [] };
      }
      return { status: 404, ok: false };
    });
    vi.stubGlobal('fetch', fetchMock);

    render(
      <MemoryRouter initialEntries={[route]}>
        <App />
      </MemoryRouter>,
    );

    expect(await screen.findByRole('heading', { level: 1, name: heading })).toBeTruthy();
  });
});
