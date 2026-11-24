import type { TrendFreshness } from '../api';

export function FreshnessBanner({ freshness }: { freshness: TrendFreshness | null }) {
  const stale = freshness?.status === 'STALE';
  return <div role="status" className={stale ? 'freshness freshness-stale' : 'freshness'}>
    {stale && <p><strong>Source data is stale.</strong></p>}
    {freshness?.sourceCutoffUtc ? <p>
      Last source cutoff (UTC) <time dateTime={freshness.sourceCutoffUtc}>{freshness.sourceCutoffUtc}</time>
      {freshness.sourceAgeSeconds !== null && <> · {Math.floor(freshness.sourceAgeSeconds / 86400)} elapsed days ago</>}
    </p> : <p>{freshness ? 'No observed source period for this selection.' : 'Source freshness is unavailable.'}</p>}
    {freshness?.importedAtUtc && <p>
      Imported (UTC) <time dateTime={freshness.importedAtUtc}>{freshness.importedAtUtc}</time>
    </p>}
    {freshness?.status === 'MISSING_IMPORT_TIME' && <p>Source freshness is unavailable because the import time is missing.</p>}
    {freshness?.status === 'INVALID_TIME_ORDER' && <p>Source freshness is unavailable because the timestamps are inconsistent.</p>}
  </div>;
}
