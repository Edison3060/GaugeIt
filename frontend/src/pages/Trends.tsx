import { useEffect, useState, type FormEvent } from 'react';
import { ApiProblem, readTrend, type TrendCadence, type TrendSeries } from '../api';
import { FreshnessBanner } from '../components/FreshnessBanner';
import { MttrComparisonTable } from '../components/MttrComparisonTable';
import { TrendChart } from '../components/TrendChart';

type Result = { kind: 'loading' | 'forbidden' | 'offline' } | { kind: 'ready'; series: TrendSeries };

export function Trends({ tenantId }: { tenantId: string }) {
  const [year, setYear] = useState(new Date().getUTCFullYear());
  const [cadence, setCadence] = useState<TrendCadence>('QUARTERLY');
  const [request, setRequest] = useState({ year, cadence });
  const [result, setResult] = useState<Result>({ kind: 'loading' });

  useEffect(() => {
    const controller = new AbortController();
    void readTrend(tenantId, request.year, request.cadence, controller.signal).then(series => {
      if (!controller.signal.aborted) setResult({ kind: 'ready', series });
    }, error => {
      if (!controller.signal.aborted) {
        setResult({ kind: error instanceof ApiProblem ? error.kind : 'offline' });
      }
    });
    return () => controller.abort();
  }, [tenantId, request]);

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!Number.isInteger(year) || year < 1 || year > 9998) return;
    setResult({ kind: 'loading' });
    setRequest({ year, cadence });
  }

  return <section aria-labelledby="trend-heading">
    <h1 id="trend-heading">Posture trends</h1>
    <form className="trend-filter" onSubmit={submit}>
      <label>UTC year <input type="number" min="1" max="9998" required value={Number.isNaN(year) ? '' : year}
        onChange={event => setYear(event.currentTarget.valueAsNumber)} /></label>
      <label>Reporting period <select value={cadence}
        onChange={event => setCadence(event.currentTarget.value === 'MONTHLY' ? 'MONTHLY' : 'QUARTERLY')}>
        <option value="QUARTERLY">Quarterly</option>
        <option value="MONTHLY">Monthly</option>
      </select></label>
      <button type="submit">Show periods</button>
    </form>
    {result.kind === 'loading' && <p role="status">Loading trend periods…</p>}
    {result.kind === 'forbidden' && <p role="alert">Trend preview is unavailable for this session.</p>}
    {result.kind === 'offline' && <p role="alert">Trend periods could not be loaded.</p>}
    {result.kind === 'ready' && <>
      <FreshnessBanner freshness={result.series.freshness} />
      <TrendChart series={result.series} />
      <MttrComparisonTable series={result.series} />
    </>}
  </section>;
}
