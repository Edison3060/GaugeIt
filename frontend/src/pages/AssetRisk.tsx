import { RiskHeatmap } from '../components/RiskHeatmap';
import type { AssetRiskView } from '../assetRisk';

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
