import { useEffect, useState, type FormEvent } from 'react';
import {
  ApiProblem, dashboardMetricLabels, dashboardSource, readDashboardQuarter, readTrend, trendGapLabels,
  type DashboardMetric, type DashboardQuery, type TrendBucket, type TrendFreshness,
} from '../api';
import { QuarterMetric } from '../components/charts/QuarterMetric';
import { DataState } from '../components/DataState';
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
  const [attempt, setAttempt] = useState(0);

  function retry() {
    setResult({ kind: 'loading' });
    setAttempt(previous => previous + 1);
  }

  useEffect(() => {
    const controller = new AbortController();
    const pending = selection ? readDashboardQuarter(tenantId, selection, controller.signal) :
      readTrend(tenantId, new Date().getUTCFullYear(), 'QUARTERLY', controller.signal).then(series => ({
        period: series.buckets.filter(period => period.status === 'OBSERVED').at(-1) ??
          series.buckets.filter(period => period.status !== 'MISSING_WINDOW').at(-1),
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
  }, [tenantId, selection, attempt]);

  return <>
    {result.kind === 'loading' && <p role="status">Loading synthetic dashboard…</p>}
    {result.kind === 'forbidden' && <DataState alert
      message="The dashboard preview is unavailable for this session."
      guidance="Check your session access with the tenant administrator." />}
    {result.kind === 'offline' && <DataState alert message="The dashboard preview could not be loaded."
      guidance="Retry to request the same period.">
      <button type="button" onClick={retry}>Retry dashboard request</button>
    </DataState>}
    {result.kind === 'ready' && <>
      <h2>{selection ? `Q${selection.quarter} ${selection.year} (UTC)` : result.period?.status === 'OBSERVED'
        ? 'Latest observed quarter this UTC year' : 'Current UTC year'}</h2>
      <DashboardSummary period={result.period} freshness={result.freshness} />
      {selection && result.period?.status === 'OBSERVED' &&
        <SelectedMetric metric={selection.metric} count={result.selectedCount} period={result.period} />}
    </>}
  </>;
}

function SelectedMetric({ metric, count, period }: {
  metric: DashboardMetric;
  count: number | null;
  period: Extract<TrendBucket, { status: 'OBSERVED' }>;
}) {
  if (count === null) return <DataState message="The selected metric is unavailable for this quarter."
    guidance="The snapshot lacks the required evidence. Choose a metric supported by this snapshot." />;

  const observation = period.observation;
  const emptyPopulation = metric === 'AFFECTED_ASSETS' && observation.eligibleAssets === 0 ||
    metric === 'SLA_BREACHES' && observation.tickets?.slaEvaluatedAtCutoff === 0;
  return <>
    {emptyPopulation ? <DataState message="Rate unavailable for an empty population."
      guidance="Check the population method in Source provenance." /> : count === 0 &&
      <DataState message="Observed zero for the selected metric."
        guidance="Read this count for the stated population and source cutoff." />}
    <QuarterMetric metric={metric} count={count} period={period} />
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
    {observation && <FreshnessBanner freshness={freshness} />}
    {freshness?.status === 'STALE' &&
      <p>Use these figures as historical evidence. Ask the import reviewer for a newer source cutoff.</p>}
    {period && <p>UTC reporting window (start inclusive, end exclusive) <time dateTime={period.startUtc}>
      {period.startUtc.slice(0, 10)}</time> to <time dateTime={period.endUtc}>{period.endUtc.slice(0, 10)}</time></p>}
    {(!period || period.status === 'MISSING_WINDOW') &&
      <DataState message="No imported snapshot covers the selected period."
        guidance="Choose another period or ask an authorized import reviewer to check for a matching snapshot." />}
    {period && period.status !== 'OBSERVED' && period.status !== 'MISSING_WINDOW' &&
      <DataState message="The source window could not be verified."
        guidance={`${trendGapLabels[period.status]}. Ask the import reviewer to check the source evidence.`} />}
    {observation && <dl className="dashboard-facts">
      <dt>Affected / eligible distinct assets</dt>
      <dd>{observation.affectedAssets} / {observation.eligibleAssets} ({showPercent(observation.affectedPercent)})</dd>
      <dt>Excluded assets outside the eligible population</dt><dd>{observation.excludedAssets}</dd>
      <dt>SLA breached / evaluated tickets at cutoff</dt>
      <dd>{tickets ? `${tickets.slaBreachedAtCutoff} / ${tickets.slaEvaluatedAtCutoff} (${showPercent(tickets.slaBreachPercent)})`
        : 'Unavailable'}</dd>
      <dt>Independently verified resolutions in period</dt><dd>{tickets?.verifiedResolvedInWindow ?? 'Unavailable'}</dd>
    </dl>}
    {observation && <p>Severity distribution and most exposed cohort are unavailable for this source and population.</p>}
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
