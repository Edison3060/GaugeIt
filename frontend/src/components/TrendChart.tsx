import { trendGapLabels, type TrendSeries } from '../api';

const monthLabels = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
const seriesLabels = ['Open at cutoff', 'Verified resolved in period', 'SLA breached at cutoff'];

function percent(value: number | null): string {
  return value === null ? 'Unavailable' : `${value}%`;
}

export function TrendChart({ series }: { series: TrendSeries }) {
  const rows = series.buckets.map((bucket, index) => {
    const tickets = bucket.observation?.tickets;
    return {
      bucket,
      label: series.cadence === 'MONTHLY' ? monthLabels[index] : `Q${index + 1}`,
      counts: tickets ? [tickets.openAtCutoff, tickets.verifiedResolvedInWindow, tickets.slaBreachedAtCutoff] : null,
    };
  });
  const allCounts = rows.flatMap(row => row.counts ?? []);
  const ceiling = Math.max(1, ...allCounts);
  const ticks = ceiling > 1 ? [ceiling, Math.floor(ceiling / 2), 0] : [1, 0];

  return <>
    <p>Synthetic preview. Figures reflect each observation’s source cutoff.</p>
    {allCounts.length > 0 && <figure className="trend-figure">
      <figcaption>Ticket counts by UTC reporting period. Exact values are in the table below.</figcaption>
      <div aria-hidden="true">
        <ul className="trend-legend">
          {seriesLabels.map((label, index) => <li key={label} data-series={index}>{label}</li>)}
        </ul>
        <div className="trend-plot-scroll"><div>
          <div className="trend-axis-y">Tickets</div>
          <div className="trend-plot" style={{ gridTemplateColumns: `minmax(3.5rem, ${String(ceiling).length + 2}ch) repeat(${rows.length}, minmax(0, 1fr))` }}>
            <div className="trend-scale">
              {ticks.map(value => <span key={value} style={{ bottom: `${value / ceiling * 100}%` }}>{value}</span>)}
            </div>
            {rows.map(row => <div className="trend-columns" key={row.bucket.startUtc}
                data-period={row.label} data-state={row.counts === null ? 'gap' : 'observed'}>
              {row.counts === null ? <span className="trend-gap">-</span> :
                row.counts.map((value, index) => <span className="trend-bar" key={index}
                  data-series={index} data-count={value} style={{ height: `${value / ceiling * 100}%` }} />)}
              <span className="trend-period-label">{row.label}</span>
            </div>)}
          </div>
          <div className="trend-axis-x">UTC reporting period ({series.year})</div>
        </div></div>
      </div>
    </figure>}
    <div className="trend-table-region" role="region" aria-label="Trend values" tabIndex={0}>
      <table className="trend-table">
        <caption>Posture observations for {series.year} (UTC)</caption>
        <thead><tr>
          <th scope="col">Period (start inclusive, end exclusive)</th>
          <th scope="col">Source cutoff and provenance</th>
          <th scope="col">Affected / eligible assets</th>
          <th scope="col">Affected assets (%)</th>
          <th scope="col">Ticket population at cutoff</th>
          <th scope="col">Open tickets at cutoff</th>
          <th scope="col">Verified resolved tickets in period</th>
          <th scope="col">SLA breached / evaluated at cutoff</th>
          <th scope="col">SLA breach (%)</th>
        </tr></thead>
        <tbody>{rows.map(({ bucket, label }) => {
          const { status, observation: value } = bucket;
          const tickets = value?.tickets;
          return <tr key={bucket.startUtc}>
            <th scope="row">{label}<br />{bucket.startUtc.slice(0, 10)} to {bucket.endUtc.slice(0, 10)}</th>
            {status !== 'OBSERVED' ? <td colSpan={8}>{trendGapLabels[status]}</td> : <>
              <td><time dateTime={value.sourceCutoffUtc}>{value.sourceCutoffUtc}</time>
                <details><summary>Provenance</summary>
                  <dl>
                    <dt>Snapshot</dt><dd>{value.snapshotId}</dd>
                    <dt>Source schema</dt><dd>{value.sourceSchemaVersion}</dd>
                    <dt>Producer revision</dt><dd>{value.producerRevision}</dd>
                    <dt>Source SHA-256</dt><dd>{value.sourceDigest}</dd>
                    <dt>Asset population method</dt><dd>{value.populationMethodId}</dd>
                    {tickets && <><dt>Ticket population method</dt><dd>{tickets.methodId}</dd></>}
                  </dl>
                </details></td>
              <td>{value.affectedAssets} / {value.eligibleAssets}<br />{value.excludedAssets} excluded</td>
              <td>{percent(value.affectedPercent)}</td>
              <td>{tickets?.populationAtCutoff ?? 'Unavailable'}</td>
              <td>{tickets?.openAtCutoff ?? 'Unavailable'}</td>
              <td>{tickets?.verifiedResolvedInWindow ?? 'Unavailable'}</td>
              <td>{tickets ? `${tickets.slaBreachedAtCutoff} / ${tickets.slaEvaluatedAtCutoff}` : 'Unavailable'}</td>
              <td>{tickets ? percent(tickets.slaBreachPercent) : 'Unavailable'}</td>
            </>}
          </tr>;
        })}</tbody>
      </table>
    </div>
  </>;
}
