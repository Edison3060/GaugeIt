import { useState } from 'react';
import { ApiProblem, submitImport, type ImportReview } from '../api';
import { DataState } from '../components/DataState';

export function Imports({ tenantId }: { tenantId: string }) {
  const [file, setFile] = useState<File | null>(null);
  const [pending, setPending] = useState(false);
  const [error, setError] = useState('');
  const [review, setReview] = useState<ImportReview | null>(null);

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!file || pending) return;
    setReview(null);
    setError('');
    if (file.size === 0 || file.size > 8192) {
      setError('Choose a non-empty JSON file of up to 8 KiB.');
      return;
    }
    setPending(true);
    try {
      setReview(await submitImport(tenantId, file));
    } catch (reason) {
      setError(reason instanceof ApiProblem && reason.kind === 'forbidden'
        ? 'You do not have access to import for this tenant.'
        : 'Synthetic import review is unavailable.');
    } finally {
      setPending(false);
    }
  }

  const snapshot = review?.snapshot;
  return <section aria-labelledby="imports-title">
    <h1 id="imports-title">Snapshot import review</h1>
    <p>Use a synthetic fixture in an enabled test environment.</p>
    <form onSubmit={event => void submit(event)}>
      <label htmlFor="snapshot-file">Synthetic JSON file</label>
      <input id="snapshot-file" type="file" accept=".json,application/json" disabled={pending}
        onChange={event => {
          setFile(event.currentTarget.files?.[0] ?? null);
          setReview(null);
          setError('');
        }} />
      <button type="submit" disabled={!file || pending}>Import fixture</button>
    </form>
    {pending && <p role="status">Reviewing import…</p>}
    {error && <p role="alert">{error}</p>}
    {review && <section aria-labelledby="review-title">
      <h2 id="review-title">Import result</h2>
      <p role="status">Accepted {review.accepted} · Skipped {review.skipped} · Invalid {review.invalid}</p>
      {review.invalid > 0 && <DataState alert message="The snapshot file was rejected."
        guidance="Check the reasons below and request a corrected export before trying again." />}
      <ul>{review.warnings.map(warning => <li key={warning}>{warning}</li>)}</ul>
      {snapshot && <dl>
        <dt>Snapshot</dt><dd>{snapshot.snapshotId}</dd>
        <dt>Source and version</dt><dd>{snapshot.sourceNamespace} · {snapshot.sourceSchemaVersion}</dd>
        <dt>Producer revision</dt><dd>{snapshot.producerRevision}</dd>
        <dt>Source SHA-256</dt><dd><code>{snapshot.sourceDigest}</code></dd>
        <dt>Reporting start (UTC, inclusive)</dt><dd>{snapshot.reportingStartUtc}</dd>
        <dt>Reporting end (UTC, exclusive)</dt><dd>{snapshot.reportingEndUtc}</dd>
        <dt>Source cutoff (UTC)</dt><dd>{snapshot.sourceCutoffUtc}</dd>
        <dt>Ingestion time (UTC)</dt><dd>{snapshot.ingestedAt}</dd>
        <dt>Population method</dt><dd>{snapshot.populationMethodId}</dd>
        <dt>Affected assets</dt><dd>{snapshot.affectedAssets} of {snapshot.eligibleAssets}</dd>
        <dt>Excluded assets</dt><dd>{snapshot.excludedAssets}</dd>
        <dt>Affected percentage</dt><dd>{snapshot.affectedPercent === null
          ? 'Unavailable' : `${snapshot.affectedPercent}%`}</dd>
      </dl>}
    </section>}
  </section>;
}
