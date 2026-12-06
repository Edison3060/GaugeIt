import { useCallback, useEffect, useState, type ChangeEvent, type FormEvent } from 'react';
import {
  createControlMapping,
  executiveBriefUrl,
  listControlMappings,
  loadExecutiveDashboard,
  submitImport,
  type ControlMappingItem,
  type ExecutiveDashboardData,
} from '../api';

export function ExecutiveWorkspace({ tenantId }: { tenantId: string }) {
  const [dashboard, setDashboard] = useState<ExecutiveDashboardData | null>(null);
  const [controls, setControls] = useState<ControlMappingItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const [frameworkId, setFrameworkId] = useState('NIST-CSF');
  const [frameworkVersion, setFrameworkVersion] = useState('2.0');
  const [controlId, setControlId] = useState('ID.RA-01');
  const [limitations, setLimitations] = useState('Derived from PatchIt point-in-time posture snapshot.');
  const [reviewed, setReviewed] = useState(true);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [dash, ctrl] = await Promise.all([
        loadExecutiveDashboard(tenantId),
        listControlMappings(tenantId),
      ]);
      setDashboard(dash);
      setControls(ctrl);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load executive posture.');
    } finally {
      setLoading(false);
    }
  }, [tenantId]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  async function handleImport(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    if (!file) return;
    setBusy(true);
    setError('');
    setNotice('');
    try {
      const review = await submitImport(tenantId, file);
      if (review.accepted === 1) {
        setNotice(`Imported posture snapshot ${review.snapshot?.snapshotId.slice(0, 18) ?? ''} from PatchIt.`);
        await refresh();
      } else if (review.skipped === 1) {
        setNotice('Snapshot was already imported (idempotent replay).');
      } else {
        setError(review.warnings.join(' ') || 'Import file was rejected.');
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to import posture snapshot.');
    } finally {
      setBusy(false);
      event.target.value = '';
    }
  }

  async function handleAddControl(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const latest = dashboard?.snapshots[0];
    if (!latest || busy) return;
    setBusy(true);
    setError('');
    setNotice('');
    try {
      await createControlMapping(tenantId, {
        snapshotId: latest.snapshotId,
        frameworkId: frameworkId.trim(),
        frameworkVersion: frameworkVersion.trim(),
        controlId: controlId.trim(),
        limitations: limitations.trim(),
        reviewed,
      });
      setNotice(`Mapped control ${frameworkId} ${controlId} to latest snapshot.`);
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to save control mapping.');
    } finally {
      setBusy(false);
    }
  }

  const latest = dashboard?.snapshots[0] ?? null;

  return (
    <div className="flex flex-col gap-6">
      <section className="panel">
        <div className="flex flex-wrap items-start justify-between gap-4 mb-5">
          <div>
            <p className="eyebrow">PATCHIT → GAUGEIT EXECUTIVE POSTURE</p>
            <h1 className="text-xl font-bold text-text-strong m-0">
              {dashboard?.organizationName ?? 'Executive Posture Dashboard'}
            </h1>
            <p className="text-sm text-text-muted mt-1 mb-0">
              Upload a <code className="font-mono text-xs bg-bg-inset px-1.5 py-0.5 rounded">patchit-posture-export/0</code>{' '}
              JSON snapshot from PatchIt to populate live executive metrics, compliance controls, and board briefs.
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-2 shrink-0">
            <label className="px-4 py-2 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover cursor-pointer transition-colors">
              {busy ? 'Importing…' : '+ Import PatchIt JSON'}
              <input
                type="file"
                accept=".json,application/json"
                disabled={busy}
                onChange={(e) => void handleImport(e)}
                className="sr-only"
              />
            </label>
            {latest && (
              <a
                href={executiveBriefUrl(tenantId)}
                download="gaugeit-executive-brief.html"
                className="px-4 py-2 rounded-lg text-xs font-semibold border border-border-default bg-bg-canvas text-text-strong hover:bg-bg-inset transition-colors"
              >
                Download Executive Brief
              </a>
            )}
          </div>
        </div>

        {notice && (
          <p role="status" className="rounded-lg bg-success-soft text-success px-4 py-2.5 text-sm font-medium mb-4">
            {notice}
          </p>
        )}
        {error && (
          <p role="alert" className="rounded-lg bg-danger-soft text-danger px-4 py-2.5 text-sm font-medium mb-4">
            {error}
          </p>
        )}

        {loading ? (
          <p role="status" className="text-sm text-text-muted">Loading posture metrics…</p>
        ) : !latest ? (
          <div className="rounded-xl border border-dashed border-border-default p-8 text-center">
            <p className="text-sm font-semibold text-text-strong mb-1">No posture snapshots imported yet</p>
            <p className="text-xs text-text-muted m-0">
              Export a monthly posture JSON from PatchIt and click &ldquo;+ Import PatchIt JSON&rdquo; above.
            </p>
          </div>
        ) : (
          <div className="flex flex-col gap-5">
            <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
              <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                <div className="text-xs text-text-muted">Exposed Assets</div>
                <div className="text-2xl font-bold text-text-strong mt-1">
                  {latest.affectedAssets} / {latest.eligibleAssets}
                </div>
                <div className="text-xs text-text-muted mt-0.5">
                  {latest.affectedPercent !== null ? `${latest.affectedPercent}% of eligible assets` : 'No eligible assets'}
                </div>
              </div>
              <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                <div className="text-xs text-text-muted">Open Tickets</div>
                <div className="text-2xl font-bold text-text-strong mt-1">{latest.ticketsOpen ?? 0}</div>
                <div className="text-xs text-text-muted mt-0.5">
                  Population: {latest.ticketPopulation ?? 0}
                </div>
              </div>
              <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                <div className="text-xs text-text-muted">Verified Resolved</div>
                <div className="text-2xl font-bold text-success mt-1">{latest.ticketsVerifiedResolved ?? 0}</div>
                <div className="text-xs text-text-muted mt-0.5">
                  Risk Accepted: {latest.riskAccepted ?? 0}
                </div>
              </div>
              <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                <div className="text-xs text-text-muted">SLA Breaches</div>
                <div className="text-2xl font-bold text-danger mt-1">{latest.ticketsSlaBreached ?? 0}</div>
                <div className="text-xs text-text-muted mt-0.5">
                  Evaluated: {latest.ticketsSlaEvaluated ?? 0}
                </div>
              </div>
            </div>

            <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
              <h2 className="text-sm font-semibold text-text-strong mt-0 mb-3">Open Findings by Severity</h2>
              <div className="grid grid-cols-5 gap-2 text-center">
                {[
                  { label: 'CRITICAL', count: latest.openCritical ?? 0, tone: 'bg-danger-soft text-danger' },
                  { label: 'HIGH', count: latest.openHigh ?? 0, tone: 'bg-warning-soft text-warning' },
                  { label: 'MEDIUM', count: latest.openMedium ?? 0, tone: 'bg-primary-soft text-primary' },
                  { label: 'LOW', count: latest.openLow ?? 0, tone: 'bg-bg-inset text-text-strong' },
                  { label: 'INFO', count: latest.openInfo ?? 0, tone: 'bg-bg-inset text-text-muted' },
                ].map(sev => (
                  <div key={sev.label} className={`rounded-lg p-3 ${sev.tone}`}>
                    <div className="text-[10px] font-bold tracking-wider">{sev.label}</div>
                    <div className="text-lg font-bold mt-1">{sev.count}</div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}
      </section>

      {latest && (
        <section className="panel">
          <p className="eyebrow">COMPLIANCE GOVERNANCE</p>
          <h2 className="text-base font-semibold text-text-strong mt-0 mb-3">Framework Control Mappings</h2>
          <form onSubmit={(e) => void handleAddControl(e)} className="rounded-xl border border-border-subtle bg-bg-app p-4 grid gap-3 md:grid-cols-4 mb-5">
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Framework
              <input
                required
                value={frameworkId}
                onChange={(e) => setFrameworkId(e.target.value)}
                className="bg-bg-canvas border border-border-default rounded-lg px-3 py-1.5 text-sm text-text-strong"
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Version
              <input
                required
                value={frameworkVersion}
                onChange={(e) => setFrameworkVersion(e.target.value)}
                className="bg-bg-canvas border border-border-default rounded-lg px-3 py-1.5 text-sm text-text-strong"
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Control ID
              <input
                required
                value={controlId}
                onChange={(e) => setControlId(e.target.value)}
                className="bg-bg-canvas border border-border-default rounded-lg px-3 py-1.5 text-sm text-text-strong font-mono"
              />
            </label>
            <label className="flex items-center gap-2 text-xs font-medium text-text-strong pt-5">
              <input type="checkbox" checked={reviewed} onChange={(e) => setReviewed(e.target.checked)} />
              Mark as REVIEWED
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong md:col-span-3">
              Scope &amp; limitations
              <input
                required
                value={limitations}
                onChange={(e) => setLimitations(e.target.value)}
                className="bg-bg-canvas border border-border-default rounded-lg px-3 py-1.5 text-sm text-text-strong"
              />
            </label>
            <div className="flex items-end justify-end">
              <button
                type="submit"
                disabled={busy}
                className="px-4 py-2 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover disabled:opacity-50"
              >
                Map Control
              </button>
            </div>
          </form>

          {controls.length === 0 ? (
            <p className="text-xs text-text-muted m-0">No control mappings recorded yet.</p>
          ) : (
            <div className="flex flex-col gap-2">
              {controls.map(c => (
                <div
                  key={c.mappingId}
                  className="rounded-lg border border-border-subtle bg-bg-canvas p-3 flex flex-wrap items-center justify-between gap-3"
                >
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="font-semibold text-sm text-text-strong">
                        {c.frameworkId} {c.frameworkVersion} — <code className="font-mono">{c.controlId}</code>
                      </span>
                      <span
                        className={`text-[10px] font-bold uppercase px-2 py-0.5 rounded ${
                          c.reviewState === 'REVIEWED'
                            ? 'bg-success-soft text-success'
                            : 'bg-warning-soft text-warning'
                        }`}
                      >
                        {c.reviewState}
                      </span>
                    </div>
                    <p className="text-xs text-text-muted mt-1 m-0">{c.limitations}</p>
                  </div>
                  <span className="text-xs font-mono text-text-muted">{c.snapshotId.slice(0, 14)}…</span>
                </div>
              ))}
            </div>
          )}
        </section>
      )}
    </div>
  );
}
