import { groupLabels, severities, severityLabels, type AssetRiskGroup } from '../assetRisk';

export function RiskHeatmap({ groups }: { groups: AssetRiskGroup[] }) {
  return <>
    <p id="asset-heatmap-legend">
      Shaded cells contain one or more open assignments. Unshaded cells contain zero.
      “Unknown severity” counts assignments with no source severity.
    </p>
    <div className="asset-heatmap-scroll">
      <table className="asset-heatmap" aria-describedby="asset-heatmap-legend">
        <caption>Open ticket–asset assignments at source cutoff by group and severity</caption>
        <thead><tr>
          <th scope="col">Asset group</th>
          <th scope="col">Eligible assets</th>
          {severities.map(severity => <th key={severity} scope="col">{severityLabels[severity]}</th>)}
        </tr></thead>
        <tbody>
          {groups.map(({ group, eligibleAssets, assignments }) => <tr key={group}>
            <th scope="row">{groupLabels[group]}</th>
            <td>{eligibleAssets}</td>
            {severities.map(severity => <td key={severity} tabIndex={0}
              className={assignments[severity] > 0 ? 'asset-heatmap-present' : undefined}
              aria-label={`${groupLabels[group]}, ${severityLabels[severity]}, ${assignments[severity]} open assignments, ${eligibleAssets} eligible assets`}>
              {assignments[severity]}
            </td>)}
          </tr>)}
        </tbody>
      </table>
    </div>
  </>;
}
