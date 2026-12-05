import { useEffect, useState } from 'react';
import { RiskHeatmap } from '../components/RiskHeatmap';
import { parseAssetRisk, type AssetRiskView } from '../assetRisk';

export function AssetRisk({ view }: { view: AssetRiskView }) {
  if (view.status === 'WITHHELD') {
    return <p role="status">Group counts are withheld under the preview’s minimum cohort rule.</p>;
  }
  if (view.status !== 'OBSERVED') {
    return <p role="status">No complete asset group evidence is available.</p>;
  }

  return <>
    <p>Reporting period (UTC) <time dateTime={view.period.startUtc}>{view.period.startUtc}</time>
      {' to '}<time dateTime={view.period.endUtc}>{view.period.endUtc}</time> (end exclusive).</p>
    <p>Source cutoff (UTC) <time dateTime={view.period.cutoffUtc}>{view.period.cutoffUtc}</time>.</p>
    <p>Counts show assignment concentration. Business impact and exploitation probability require separate evidence.</p>
    <RiskHeatmap groups={view.groups} />
  </>;
}

type LoadState = { kind: 'loading' | 'forbidden' | 'unavailable' } | { kind: 'ready'; view: AssetRiskView };

export function AssetRiskPage({ tenantId }: { tenantId: string }) {
  const [state, setState] = useState<LoadState>({ kind: 'loading' });

  useEffect(() => {
    const request = new AbortController();
    async function load() {
      try {
        const response = await fetch(`/api/v1/tenants/${encodeURIComponent(tenantId)}/asset-risk`, {
          signal: request.signal, credentials: 'same-origin', cache: 'no-store',
        });
        if (response.status === 401 || response.status === 403) {
          if (!request.signal.aborted) setState({ kind: 'forbidden' });
          return;
        }
        const view = response.ok ? parseAssetRisk(await response.json()) : null;
        if (!request.signal.aborted) setState(view ? { kind: 'ready', view } : { kind: 'unavailable' });
      } catch {
        if (!request.signal.aborted) setState({ kind: 'unavailable' });
      }
    }
    void load();
    return () => request.abort();
  }, [tenantId]);

  return <section aria-labelledby="asset-risk-title">
    <h1 id="asset-risk-title">Asset risk heatmap</h1>
    <p>Synthetic preview for reporting review.</p>
    {state.kind === 'loading' && <p role="status">Loading aggregate evidence.</p>}
    {state.kind === 'forbidden' && <p role="alert">The asset risk preview is unavailable for this session.</p>}
    {state.kind === 'unavailable' && <p role="alert">Complete group evidence could not be verified.</p>}
    {state.kind === 'ready' && <AssetRisk view={state.view} />}
  </section>;
}
