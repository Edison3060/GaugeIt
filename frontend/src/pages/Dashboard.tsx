import { useEffect, useState, type FormEvent } from 'react';
import {
  ApiProblem, dashboardMetricLabels, dashboardSource, readDashboardQuarter, readTrend, trendGapLabels,
  type DashboardMetric, type DashboardQuery, type TrendBucket, type TrendFreshness,
} from '../api';
import { QuarterMetric } from '../components/charts/QuarterMetric';
import { FreshnessBanner } from '../components/FreshnessBanner';

type DashboardResult =
  | { kind: 'loading' | 'forbidden' | 'offline' }
  | { kind: 'ready'; period: TrendBucket | undefined; freshness: TrendFreshness | null; selectedCount: number | null };

export function Dashboard({ tenantId }: { tenantId: string }) {
  const [year, setYear] = useState(new Date().getUTCFullYear());
  const [quarter, setQuarter] = useState(Math.floor(new Date().getUTCMonth() / 3) + 1);
  const [metric, setMetric] = useState<DashboardMetric>('AFFECTED_ASSETS');
  const [request, setRequest] = useState<{ sequence: number; query: DashboardQuery }>();
  const [invalid, setInvalid] = useState(false);

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!Number.isInteger(year) || year < 1 || year > 9998 || ![1, 2, 3, 4].includes(quarter)) {
      setInvalid(true);
      return;
    }
    setInvalid(false);
    setRequest(previous => ({ sequence: (previous?.sequence ?? 0) + 1,
      query: { year, quarter, source: dashboardSource, metric } }));
  }

  return <section aria-labelledby="dashboard-title">
    <h1 id="dashboard-title">Security posture</h1>
    <p>No approved posture data available. Any figures below are synthetic.</p>
    <form className="trend-filter" onSubmit={submit} onInvalid={() => setInvalid(true)}>
      <label>UTC year <input type="number" min="1" max="9998" required
        value={Number.isNaN(year) ? '' : year} onChange={event => setYear(event.currentTarget.valueAsNumber)} /></label>
      <div className="dashboard-filter-field">
        <label htmlFor="dashboard-quarter">UTC quarter</label>
        <select id="dashboard-quarter" value={quarter} onChange={event => setQuarter(Number(event.currentTarget.value))}>
          {[1, 2, 3, 4].map(value => <option key={value} value={value}>Q{value}</option>)}
        </select>
      </div>
      <div className="dashboard-filter-field">
        <label htmlFor="dashboard-metric">Metric</label>
        <select id="dashboard-metric" value={metric}
          onChange={event => setMetric(event.currentTarget.value as DashboardMetric)}>
          {Object.entries(dashboardMetricLabels).map(([value, label]) =>
            <option key={value} value={value}>{label}</option>)}
        </select>
      </div>
      <p>Source <strong>{dashboardSource}</strong></p>
      <button type="submit">Show quarter</button>
    </form>
    {invalid && <p role="alert">Enter a UTC year from 1 through 9998 and select a quarter.</p>}
    {!invalid && <DashboardData key={`${tenantId}:${request?.sequence ?? 0}`} tenantId={tenantId}
      selection={request?.query} />}
  </section>;
}

function DashboardData({ tenantId, selection }: { tenantId: string; selection?: DashboardQuery }) {
  const [result, setResult] = useState<DashboardResult>({ kind: 'loading' });

  useEffect(() => {
    const controller = new AbortController();
    const pending = selection ? readDashboardQuarter(tenantId, selection, controller.signal) :
      readTrend(tenantId, new Date().getUTCFullYear(), 'QUARTERLY', controller.signal).then(series => ({
        period: series.buckets.filter(period => period.status === 'OBSERVED').at(-1),
        freshness: series.freshness, selectedCount: null,
      }));
    void pending.then(data => {
      if (controller.signal.aborted) return;
      setResult({ kind: 'ready', ...data });
    }, error => {
      if (!controller.signal.aborted) {
        setResult({ kind: error instanceof ApiProblem ? error.kind : 'offline' });
      }
    });
    return () => controller.abort();
  }, [tenantId, selection]);

  return <>
    {result.kind === 'loading' && <p role="status">Loading synthetic dashboard…</p>}
    {result.kind === 'forbidden' && <p role="alert">The dashboard preview is unavailable for this session.</p>}
    {result.kind === 'offline' && <p role="alert">The dashboard preview could not be loaded.</p>}
    {result.kind === 'ready' && <>
      <h2>{selection ? `Q${selection.quarter} ${selection.year} (UTC)` : 'Latest observed quarter this UTC year'}</h2>
      <DashboardSummary period={result.period} freshness={result.freshness} />
      {selection && result.period?.status === 'OBSERVED' && (result.selectedCount === null
        ? <p>{dashboardMetricLabels[selection.metric]} is unavailable for this quarter.</p>
        : <QuarterMetric metric={selection.metric} count={result.selectedCount} period={result.period} />)}
    </>}
  </>;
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
