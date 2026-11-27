import { useEffect, useState } from 'react';
import { ApiProblem, readTrend, trendGapLabels, type TrendBucket, type TrendFreshness } from '../api';
import { FreshnessBanner } from '../components/FreshnessBanner';

type DashboardResult =
  | { kind: 'loading' | 'forbidden' | 'offline' }
  | { kind: 'ready'; period: TrendBucket | undefined; freshness: TrendFreshness | null };

export function Dashboard({ tenantId }: { tenantId: string }) {
  const [result, setResult] = useState<DashboardResult>({ kind: 'loading' });

  useEffect(() => {
    const controller = new AbortController();
    void readTrend(tenantId, new Date().getUTCFullYear(), 'QUARTERLY', controller.signal).then(series => {
      if (controller.signal.aborted) return;
      setResult({ kind: 'ready', period: series.buckets.filter(period => period.status === 'OBSERVED').at(-1),
        freshness: series.freshness });
    }, error => {
      if (!controller.signal.aborted) {
        setResult({ kind: error instanceof ApiProblem ? error.kind : 'offline' });
      }
    });
    return () => controller.abort();
  }, [tenantId]);

  return <section aria-labelledby="dashboard-title">
    <h1 id="dashboard-title">Security posture</h1>
    <p role="status">No approved posture data available. Any figures below are synthetic.</p>
    {result.kind === 'loading' && <p>Loading synthetic dashboard…</p>}
    {result.kind === 'forbidden' && <p role="alert">The dashboard preview is unavailable for this session.</p>}
    {result.kind === 'offline' && <p role="alert">The dashboard preview could not be loaded.</p>}
    {result.kind === 'ready' && <DashboardSummary period={result.period} freshness={result.freshness} />}
  </section>;
}

function showPercent(value: number | null): string {
  return value === null ? 'Unavailable' : `${value}%`;
}

function DashboardSummary({ period, freshness }: {
  period?: TrendBucket;
  freshness: TrendFreshness | null;
}) {
  const observation = period?.observation;
  const tickets = observation?.tickets;
  return <>
    <FreshnessBanner freshness={freshness} />
    {period && <p>UTC reporting window (start inclusive, end exclusive) <time dateTime={period.startUtc}>
      {period.startUtc.slice(0, 10)}</time> to <time dateTime={period.endUtc}>{period.endUtc.slice(0, 10)}</time></p>}
    {!period && <p>No observed quarterly data for this selection.</p>}
    {period && period.status !== 'OBSERVED' && <p>{trendGapLabels[period.status]}.</p>}
    {observation && <dl className="dashboard-facts">
      <dt>Affected / eligible distinct assets</dt>
      <dd>{observation.affectedAssets} / {observation.eligibleAssets} ({showPercent(observation.affectedPercent)})</dd>
      <dt>Excluded assets outside the eligible population</dt><dd>{observation.excludedAssets}</dd>
      <dt>SLA breached / evaluated tickets at cutoff</dt>
      <dd>{tickets ? `${tickets.slaBreachedAtCutoff} / ${tickets.slaEvaluatedAtCutoff} (${showPercent(tickets.slaBreachPercent)})`
        : 'Unavailable'}</dd>
      <dt>Independently verified resolutions in period</dt><dd>{tickets?.verifiedResolvedInWindow ?? 'Unavailable'}</dd>
    </dl>}
    <p>Severity distribution and most exposed cohort are unavailable for this source and population.</p>
    {observation && <details>
      <summary>Source provenance</summary>
      <dl>
        <dt>Snapshot</dt><dd>{observation.snapshotId}</dd>
        <dt>Producer revision</dt><dd>{observation.producerRevision}</dd>
        <dt>Source schema</dt><dd>{observation.sourceSchemaVersion}</dd>
        <dt>Source SHA-256</dt><dd className="dashboard-digest">{observation.sourceDigest}</dd>
        <dt>Asset population method</dt><dd>{observation.populationMethodId}</dd>
        {tickets && <><dt>Ticket population method</dt><dd>{tickets.methodId}</dd></>}
      </dl>
    </details>}
  </>;
}
