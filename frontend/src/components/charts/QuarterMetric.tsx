import { useId } from 'react';
import { dashboardMetricLabels, type DashboardMetric, type TrendBucket } from '../../api';

export function QuarterMetric({ metric, count, period }: {
  metric: DashboardMetric;
  count: number;
  period: Extract<TrendBucket, { status: 'OBSERVED' }>;
}) {
  const captionId = useId();
  const { observation } = period;
  const unit = metric === 'AFFECTED_ASSETS' ? 'assets' : 'tickets';
  const denominator = {
    AFFECTED_ASSETS: observation.eligibleAssets,
    SLA_BREACHES: observation.tickets?.slaEvaluatedAtCutoff,
    VERIFIED_RESOLUTIONS: undefined,
  }[metric];

  return <figure className="quarter-metric" aria-labelledby={captionId}>
    <figcaption id={captionId}>{dashboardMetricLabels[metric]} in the selected quarter</figcaption>
    {denominator !== undefined && denominator > 0 && <div className="quarter-scale" aria-hidden="true">
      <meter min={0} max={denominator} value={count} />
      <div className="quarter-scale-labels"><span>0</span><span>{denominator} {unit}</span></div>
    </div>}
    <table>
      <caption>Selected quarter values</caption>
      <tbody>
        <tr><th scope="row">Observed count</th><td>{denominator === undefined
          ? `${count} ${unit}` : `${count} of ${denominator} ${unit}`}</td></tr>
        <tr><th scope="row">UTC reporting window</th><td>
          <time dateTime={period.startUtc}>{period.startUtc}</time> (inclusive) to{' '}
          <time dateTime={period.endUtc}>{period.endUtc}</time> (exclusive)
        </td></tr>
        <tr><th scope="row">Source cutoff (UTC)</th><td>
          <time dateTime={observation.sourceCutoffUtc}>{observation.sourceCutoffUtc}</time>
        </td></tr>
      </tbody>
    </table>
  </figure>;
}
