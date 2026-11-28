import { useEffect, useState } from 'react';
import { ApiProblem, readReportRevisions, reportArchivePath, writeReportRevision,
  type ReportRevision, type SessionView } from '../api';

type Selection = { year: string; quarter: string };
type Results = { kind: 'loading' | 'forbidden' | 'failed' }
  | { kind: 'loaded'; revisions: ReportRevision[] };

export function Reports({ session }: { session: SessionView }) {
  const today = new Date();
  const [selection, setSelection] = useState<Selection>({
    year: String(today.getUTCFullYear()), quarter: String(Math.floor(today.getUTCMonth() / 3) + 1),
  });
  const [period, setPeriod] = useState<Selection | null>(null);
  const [results, setResults] = useState<Results>({ kind: 'loading' });
  const [busy, setBusy] = useState(false);
  const [actionError, setActionError] = useState('');
  const [confirmedRevision, setConfirmedRevision] = useState<string | null>(null);

  useEffect(() => {
    if (!period) return;
    const request = new AbortController();
    void readReportRevisions(session.tenantId, new URLSearchParams(period), request.signal)
      .then(revisions => {
        if (request.signal.aborted) return;
        setResults({
          kind: 'loaded',
          revisions: session.role === 'BOARD_VIEWER' ? revisions.filter(revision => revision.reviewedAt) : revisions,
        });
      })
      .catch((error: unknown) => {
        if (!request.signal.aborted) setResults({
          kind: error instanceof ApiProblem && error.kind === 'forbidden' ? 'forbidden' : 'failed',
        });
      });
    return () => request.abort();
  }, [session.tenantId, session.role, period]);

  function load(next: Selection) {
    setResults({ kind: 'loading' });
    setActionError('');
    setConfirmedRevision(null);
    setPeriod({ ...next });
  }

  async function mutate(revision?: ReportRevision) {
    if (!period || busy) return;
    setBusy(true);
    setActionError('');
    try {
      await writeReportRevision(session.tenantId, new URLSearchParams(period), revision);
      load(period);
    } catch (error) {
      setActionError(error instanceof Error ? error.message : 'The archive action failed.');
    } finally {
      setBusy(false);
    }
  }

  return <section>
    <h1>Executive reports</h1>
    <p>Synthetic reports require review before board download.</p>
    <form onSubmit={event => { event.preventDefault(); load(selection); }}>
      <fieldset disabled={busy}>
        <legend>UTC reporting period</legend>
        <label>Year <input type="number" min="1" max="9998" required value={selection.year}
          onChange={event => setSelection({ ...selection, year: event.target.value })} /></label>
        <label>Quarter <select value={selection.quarter}
          onChange={event => setSelection({ ...selection, quarter: event.target.value })}>
          {[1, 2, 3, 4].map(value => <option key={value} value={value}>Q{value}</option>)}
        </select></label>
        <button type="submit">Load revisions</button>
      </fieldset>
    </form>
    {period && results.kind === 'loading' && <p role="status">Loading revisions…</p>}
    {period && results.kind === 'forbidden' && <p role="status">Reports are unavailable for this session.</p>}
    {period && results.kind === 'failed' && <p role="alert">Could not load report revisions.</p>}
    {actionError && <p role="alert">{actionError}</p>}
    {period && results.kind === 'loaded' && <>
      <h2>{period.year} Q{period.quarter} revisions</h2>
      {session.role === 'CISO' && <button disabled={busy} onClick={() => void mutate()}>Stage current evidence</button>}
      {results.revisions.length === 0 && <p role="status">No revisions are available for this quarter.</p>}
      <ul>{results.revisions.map(revision => {
        const artifact = `${reportArchivePath(session.tenantId)}/${revision.revisionId}`;
        return <li key={revision.revisionId}>
          <p>Template {revision.templateRevision} · {revision.reviewedAt ? 'Reviewed' : 'Awaiting review'}
            {' · '}<time dateTime={revision.createdAt}>{revision.createdAt}</time></p>
          <p>SHA-256 <code className="report-digest">{revision.sha256}</code></p>
          {session.role !== 'BOARD_VIEWER' && <p><a href={`${artifact}/preview`}>Open report artifact</a></p>}
          {revision.reviewedAt && <p><a href={`${artifact}/download`}>Download reviewed report</a></p>}
          {session.role === 'REVIEWER' && !revision.reviewedAt && <>
            <label><input type="checkbox" checked={confirmedRevision === revision.revisionId} disabled={busy}
              onChange={event => setConfirmedRevision(event.target.checked ? revision.revisionId : null)} />
              I have reviewed this report and its evidence.</label>
            <button disabled={busy || confirmedRevision !== revision.revisionId}
              onClick={() => void mutate(revision)}>Record review</button>
          </>}
        </li>;
      })}</ul>
    </>}
  </section>;
}
