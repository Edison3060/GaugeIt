import { mttrCohortLabels, mttrComparisonLabels, mttrMethods, trendGapLabels, type TrendSeries } from '../api';

function measure(value: number | null | undefined, suffix: string) {
  return value == null ? 'Unavailable' : `${value}${suffix}`;
}

export function MttrComparisonTable({ series }: { series: TrendSeries }) {
  if (!series.buckets.some(bucket => bucket.observation?.mttr)) return null;

  return <div className="trend-table-region" role="region" aria-label="MTTR values" tabIndex={0}>
    <table className="trend-table">
      <caption>Mean time to remediation (MTTR) by UTC period</caption>
      <thead>
        <tr>
          <th scope="col">UTC period [start, end)</th><th scope="col">Source cutoff (UTC)</th>
          <th scope="col">Method and cohort</th><th scope="col">Verified resolutions</th>
          <th scope="col">Mean (seconds)</th><th scope="col">Change (seconds)</th>
          <th scope="col">Change (%)</th><th scope="col">Comparison with previous period</th>
        </tr>
      </thead>
      <tbody>
        {series.buckets.map(bucket => {
          const mttr = bucket.observation?.mttr;
          const comparison = bucket.mttrComparison;
          return <tr key={bucket.startUtc}>
            <th scope="row">{bucket.startUtc.slice(0, 10)} to {bucket.endUtc.slice(0, 10)}</th>
            <td>{bucket.observation?.sourceCutoffUtc ?? 'Unavailable'}</td>
            <td>{mttr ? `${mttrMethods[mttr.methodId]} · ${mttrCohortLabels[mttr.cohortId]} · ${mttr.policyRevision}` : 'Unavailable'}</td>
            <td>{mttr?.resolvedTickets ?? 'Unavailable'}</td>
            <td>{measure(mttr?.meanSeconds, ' s')}</td>
            <td>{measure(comparison?.absoluteChangeSeconds, ' s')}</td>
            <td>{measure(comparison?.percentChange, '%')}</td>
            <td>{comparison ? mttrComparisonLabels[comparison.status]
              : bucket.status === 'OBSERVED' ? 'No MTTR evidence' : trendGapLabels[bucket.status]}</td>
          </tr>;
        })}
      </tbody>
    </table>
  </div>;
}
