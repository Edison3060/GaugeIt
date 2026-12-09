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
import { AnimatedNumber } from '../components/AnimatedNumber';

export type ExecutiveSection = 'dashboard' | 'trends' | 'asset-risk' | 'controls' | 'reports' | 'imports';

function formatHours(seconds: number | null): string {
  if (seconds === null || Number.isNaN(seconds)) return '-';
  const hours = seconds / 3600;
  return hours >= 24 ? `${(hours / 24).toFixed(1)}d` : `${hours.toFixed(1)}h`;
}

export function ExecutiveWorkspace({
  tenantId,
  section = 'dashboard',
}: {
  tenantId: string;
  section?: ExecutiveSection;
}) {
  const [dashboard, setDashboard] = useState<ExecutiveDashboardData | null>(null);
  const [controls, setControls] = useState<ControlMappingItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [controlFormOpen, setControlFormOpen] = useState(true);
  const [expandedControlId, setExpandedControlId] = useState<string | null>(null);

  const [frameworkId, setFrameworkId] = useState('NIST-CSF');
  const [frameworkVersion, setFrameworkVersion] = useState('2.0');
  const [controlId, setControlId] = useState('ID.RA-01');
  const [limitations, setLimitations] = useState('Derived from Resolve point-in-time posture snapshot.');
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
        setNotice(`Imported posture snapshot ${review.snapshot?.snapshotId.slice(0, 18) ?? ''} from Resolve.`);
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

  const snapshots = dashboard?.snapshots ?? [];
  const latest = snapshots[0] ?? null;

  const sectionMeta: Record<ExecutiveSection, { eyebrow: string; title: string; subtitle: string }> = {
    dashboard: {
      eyebrow: 'RESOLVE → RESULT EXECUTIVE POSTURE',
      title: dashboard?.organizationName ?? 'Executive Posture Dashboard',
      subtitle: 'Live executive posture metrics, severity breakdown, and board-ready briefs from Resolve snapshots.',
    },
    trends: {
      eyebrow: 'HISTORICAL POSTURE',
      title: 'Posture Trends',
      subtitle: 'Compare exposed assets, open backlog, verified closures, and SLA breaches across imported monthly snapshots.',
    },
    'asset-risk': {
      eyebrow: 'EXPOSURE & DENOMINATORS',
      title: 'Asset Risk Exposure',
      subtitle: 'Eligible asset denominators, explicit exclusions, exposure rate, and open findings by severity.',
    },
    controls: {
      eyebrow: 'COMPLIANCE GOVERNANCE',
      title: 'Framework Control Mappings',
      subtitle: 'Map Resolve posture snapshots to NIST CSF 2.0 and ISO 27001 controls with explicit scope limitations.',
    },
    reports: {
      eyebrow: 'BOARD REPORTING',
      title: 'Executive Reports',
      subtitle: 'Download self-contained HTML executive briefs backed by the latest verified Resolve posture snapshot.',
    },
    imports: {
      eyebrow: 'RESOLVE → RESULT HANDOFF',
      title: 'Posture Snapshot Imports',
      subtitle: 'Upload resolve-posture-export/0 JSON snapshots from Resolve and review immutable import provenance.',
    },
  };

  const meta = sectionMeta[section];

  const importButton = (
    <label className="px-4 py-2 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover cursor-pointer transition-colors">
      {busy ? 'Importing...' : '+ Import Resolve JSON'}
      <input
        type="file"
        accept=".json,application/json"
        disabled={busy}
        onChange={(e) => void handleImport(e)}
        className="sr-only"
      />
    </label>
  );

  const briefLink = latest && (
    <a
      href={executiveBriefUrl(tenantId)}
      download="result-executive-brief.html"
      className="px-4 py-2 rounded-lg text-xs font-semibold border border-border-default bg-bg-canvas text-text-strong hover:bg-bg-inset transition-colors"
    >
      Download Executive Brief
    </a>
  );

  const severityBlock = latest && (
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
            <div className="text-lg font-bold mt-1">
              <AnimatedNumber value={sev.count} />
            </div>
          </div>
        ))}
      </div>
    </div>
  );

  return (
    <div className="flex flex-col gap-6">
      <section className="panel">
        <div className="flex flex-wrap items-start justify-between gap-4 mb-5">
          <div>
            <p className="eyebrow">{meta.eyebrow}</p>
            <h1 className="text-xl font-bold text-text-strong m-0">{meta.title}</h1>
            <p className="text-sm text-text-muted mt-1 mb-0">{meta.subtitle}</p>
          </div>
          <div className="flex flex-wrap items-center gap-2 shrink-0">
            {(section === 'dashboard' || section === 'imports') && importButton}
            {(section === 'dashboard' || section === 'reports') && briefLink}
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
          <p role="status" className="text-sm text-text-muted">Loading posture metrics...</p>
        ) : !latest ? (
          <div className="rounded-xl border border-dashed border-border-default p-8 text-center">
            <p className="text-sm font-semibold text-text-strong mb-1">No posture snapshots imported yet</p>
            <p className="text-xs text-text-muted mb-4">
              Export a monthly <code className="font-mono">resolve-posture-export/0</code> JSON from Resolve and import it here.
            </p>
            {section !== 'dashboard' && section !== 'imports' && importButton}
          </div>
        ) : (
          <>
            {section === 'dashboard' && (
              <div className="flex flex-col gap-5">
                <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
                  <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                    <div className="text-xs text-text-muted">Exposed Assets</div>
                    <div className="text-2xl font-bold text-text-strong mt-1">
                      <AnimatedNumber value={latest.affectedAssets} /> / <AnimatedNumber value={latest.eligibleAssets} />
                    </div>
                    <div className="text-xs text-text-muted mt-0.5">
                      {latest.affectedPercent !== null ? `${latest.affectedPercent}% of eligible assets` : 'No eligible assets'}
                    </div>
                  </div>
                  <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                    <div className="text-xs text-text-muted">Open Tickets</div>
                    <div className="text-2xl font-bold text-text-strong mt-1">
                      <AnimatedNumber value={latest.ticketsOpen ?? 0} />
                    </div>
                    <div className="text-xs text-text-muted mt-0.5">
                      Population: {latest.ticketPopulation ?? 0}
                    </div>
                  </div>
                  <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                    <div className="text-xs text-text-muted">Verified Resolved</div>
                    <div className="text-2xl font-bold text-success mt-1">
                      <AnimatedNumber value={latest.ticketsVerifiedResolved ?? 0} />
                    </div>
                    <div className="text-xs text-text-muted mt-0.5">
                      Risk Accepted: {latest.riskAccepted ?? 0}
                    </div>
                  </div>
                  <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                    <div className="text-xs text-text-muted">SLA Breaches</div>
                    <div className="text-2xl font-bold text-danger mt-1">
                      <AnimatedNumber value={latest.ticketsSlaBreached ?? 0} />
                    </div>
                    <div className="text-xs text-text-muted mt-0.5">
                      Evaluated: {latest.ticketsSlaEvaluated ?? 0}
                    </div>
                  </div>
                </div>
                {severityBlock}
              </div>
            )}

            {section === 'trends' && (
              <div className="overflow-x-auto rounded-xl border border-border-subtle">
                <table className="w-full text-left border-collapse text-sm">
                  <thead className="bg-bg-inset text-xs uppercase tracking-wider text-text-muted">
                    <tr>
                      <th className="px-4 py-3">Period (UTC)</th>
                      <th className="px-4 py-3">Exposed Assets</th>
                      <th className="px-4 py-3">Open Tickets</th>
                      <th className="px-4 py-3">Verified Resolved</th>
                      <th className="px-4 py-3">SLA Breaches</th>
                      <th className="px-4 py-3">Mean Resolution</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-border-subtle bg-bg-canvas">
                    {snapshots.map(s => (
                      <tr key={s.snapshotId}>
                        <td className="px-4 py-3 font-mono text-xs text-text-strong">
                          {s.reportingStartUtc.slice(0, 10)} to {s.reportingEndUtc.slice(0, 10)}
                        </td>
                        <td className="px-4 py-3 text-text-strong">
                          {s.affectedAssets} / {s.eligibleAssets} ({s.affectedPercent ?? 0}%)
                        </td>
                        <td className="px-4 py-3 text-text-strong">{s.ticketsOpen ?? 0}</td>
                        <td className="px-4 py-3 text-success font-medium">{s.ticketsVerifiedResolved ?? 0}</td>
                        <td className="px-4 py-3 text-danger font-medium">{s.ticketsSlaBreached ?? 0}</td>
                        <td className="px-4 py-3 font-mono text-xs text-text-muted">
                          {formatHours(s.meanResolutionSeconds)}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}

            {section === 'asset-risk' && (
              <div className="flex flex-col gap-5">
                <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
                  <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                    <div className="text-xs text-text-muted">Eligible Assets</div>
                    <div className="text-2xl font-bold text-text-strong mt-1">
                      <AnimatedNumber value={latest.eligibleAssets} />
                    </div>
                  </div>
                  <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                    <div className="text-xs text-text-muted">Affected Assets</div>
                    <div className="text-2xl font-bold text-danger mt-1">
                      <AnimatedNumber value={latest.affectedAssets} />
                    </div>
                  </div>
                  <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                    <div className="text-xs text-text-muted">Exposure Rate</div>
                    <div className="text-2xl font-bold text-text-strong mt-1">
                      {latest.affectedPercent !== null ? `${latest.affectedPercent}%` : '-'}
                    </div>
                  </div>
                  <div className="rounded-xl border border-border-subtle bg-bg-app p-4">
                    <div className="text-xs text-text-muted">Excluded Assets</div>
                    <div className="text-2xl font-bold text-text-muted mt-1">
                      <AnimatedNumber value={latest.excludedAssets} />
                    </div>
                  </div>
                </div>
                {severityBlock}
              </div>
            )}

            {section === 'controls' && (
              <div>
                <div className="flex items-center justify-between gap-3 mb-3">
                  <h2 className="text-sm font-semibold text-text-strong m-0">Control Mapping Entry</h2>
                  <button
                    type="button"
                    aria-expanded={controlFormOpen}
                    onClick={() => setControlFormOpen(open => !open)}
                    className="px-3 py-1.5 rounded-lg text-xs font-medium border border-border-default bg-bg-canvas text-text-strong hover:bg-bg-inset"
                  >
                    {controlFormOpen ? 'Hide form' : '+ Map Control'}
                  </button>
                </div>

                <div className="res-expand" data-open={controlFormOpen ? 'true' : 'false'}>
                  <div>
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
                  </div>
                </div>

                {controls.length === 0 ? (
                  <p className="text-xs text-text-muted m-0">No control mappings recorded yet.</p>
                ) : (
                  <div className="flex flex-col gap-2">
                    {controls.map(c => {
                      const isExpanded = expandedControlId === c.mappingId;
                      return (
                        <div
                          key={c.mappingId}
                          className="rounded-lg border border-border-subtle bg-bg-canvas p-3"
                        >
                          <div className="flex flex-wrap items-center justify-between gap-3">
                            <div className="flex items-center gap-2">
                              <span className="font-semibold text-sm text-text-strong">
                                {c.frameworkId} {c.frameworkVersion}: <code className="font-mono">{c.controlId}</code>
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
                            <div className="flex items-center gap-2">
                              <span className="text-xs font-mono text-text-muted">{c.snapshotId.slice(0, 14)}...</span>
                              <button
                                type="button"
                                aria-expanded={isExpanded}
                                onClick={() => setExpandedControlId(isExpanded ? null : c.mappingId)}
                                className="px-2 py-1 rounded text-xs font-medium text-text-muted hover:text-text-strong hover:bg-bg-inset"
                              >
                                {isExpanded ? 'Hide details' : 'Details'}
                              </button>
                            </div>
                          </div>
                          <div className="res-expand" data-open={isExpanded ? 'true' : 'false'}>
                            <div>
                              <div className="pt-2 mt-2 border-t border-border-subtle flex flex-col gap-1">
                                <p className="text-xs text-text-muted m-0">{c.limitations}</p>
                                <p className="text-[11px] font-mono text-text-faint m-0">Snapshot: {c.snapshotId}</p>
                              </div>
                            </div>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            )}

            {section === 'reports' && (
              <div className="rounded-xl border border-border-subtle bg-bg-app p-5 flex flex-col gap-3">
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div>
                    <h2 className="text-base font-semibold text-text-strong m-0">Latest Executive Brief</h2>
                    <p className="text-xs text-text-muted mt-1 mb-0">
                      Reporting period: {latest.reportingStartUtc.slice(0, 10)} to {latest.reportingEndUtc.slice(0, 10)} (UTC)
                    </p>
                  </div>
                  {briefLink}
                </div>
                <dl className="grid gap-3 sm:grid-cols-3 text-xs m-0 pt-2 border-t border-border-subtle">
                  <div>
                    <dt className="text-text-muted">Snapshot ID</dt>
                    <dd className="font-mono text-text-strong m-0 mt-0.5">{latest.snapshotId.slice(0, 22)}...</dd>
                  </div>
                  <div>
                    <dt className="text-text-muted">Source Cutoff (UTC)</dt>
                    <dd className="font-mono text-text-strong m-0 mt-0.5">{latest.sourceCutoffUtc}</dd>
                  </div>
                  <div>
                    <dt className="text-text-muted">Mapped Controls</dt>
                    <dd className="font-semibold text-text-strong m-0 mt-0.5">{controls.length}</dd>
                  </div>
                </dl>
              </div>
            )}

            {section === 'imports' && (
              <div className="overflow-x-auto rounded-xl border border-border-subtle">
                <table className="w-full text-left border-collapse text-sm">
                  <thead className="bg-bg-inset text-xs uppercase tracking-wider text-text-muted">
                    <tr>
                      <th className="px-4 py-3">Snapshot ID</th>
                      <th className="px-4 py-3">Source</th>
                      <th className="px-4 py-3">Schema</th>
                      <th className="px-4 py-3">Period (UTC)</th>
                      <th className="px-4 py-3">Ingested At</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-border-subtle bg-bg-canvas">
                    {snapshots.map(s => (
                      <tr key={s.snapshotId}>
                        <td className="px-4 py-3 font-mono text-xs text-text-strong">{s.snapshotId.slice(0, 22)}...</td>
                        <td className="px-4 py-3 text-text-strong">{s.sourceNamespace}</td>
                        <td className="px-4 py-3 font-mono text-xs text-text-muted">{s.sourceSchemaVersion}</td>
                        <td className="px-4 py-3 font-mono text-xs text-text-strong">
                          {s.reportingStartUtc.slice(0, 10)} to {s.reportingEndUtc.slice(0, 10)}
                        </td>
                        <td className="px-4 py-3 font-mono text-xs text-text-muted">{s.ingestedAt}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </>
        )}
      </section>
    </div>
  );
}
