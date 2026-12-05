import type { ControlReport, Mapping } from '../frameworkReport';

function MappingEvidence({ mapping }: { mapping: Mapping }) {
  const { reviewState, reviewedAtUtc, source } = mapping;
  return <article className="framework-mapping">
    <h3>Snapshot {source.snapshotId}</h3>
    <p><strong className="framework-review-badge">{reviewState === 'CANDIDATE' ? 'Candidate' : 'Reviewed'}</strong></p>
    {reviewedAtUtc && <p>Advisory review time (UTC) <time dateTime={reviewedAtUtc}>{reviewedAtUtc}</time>.</p>}
    <p>{source.affectedAssets} affected of {source.eligibleAssets} eligible distinct assets.
      {' '}{source.excludedAssets} excluded outside the denominator.</p>
    <p>Reporting period (UTC) <time dateTime={source.startUtc}>{source.startUtc}</time>
      {' to '}<time dateTime={source.endUtc}>{source.endUtc}</time> (end exclusive).</p>
    <p>Source cutoff (UTC) <time dateTime={source.cutoffUtc}>{source.cutoffUtc}</time>.</p>
    <p>Direct control-test evidence unavailable. Control exception status unavailable.</p>
    <details>
      <summary>Source provenance</summary>
      <dl>
        <dt>Source</dt><dd>{source.sourceNamespace}</dd>
        <dt>Schema</dt><dd>{source.schemaVersion}</dd>
        <dt>Producer revision</dt><dd>{source.producerRevision}</dd>
        <dt>Source digest (SHA-256)</dt><dd>{source.digest}</dd>
        <dt>Population method</dt><dd>{source.populationMethodId}</dd>
      </dl>
    </details>
  </article>;
}

export function FrameworkPanel({ controls }: { controls: ControlReport[] }) {
  return <>
    <p>The catalog covers selected controls. Advisory mappings describe potential exposure.
      Control effectiveness and certification require separate evidence and approval.</p>
    {controls.map(({ key, mappings }) => {
      const reference = `${key.frameworkId} / ${key.edition} / ${key.controlId}`;
      return <section key={reference} aria-label={reference}>
        <h2>{reference}</h2>
        {mappings.length === 0 && <p>No advisory mapping available.</p>}
        {mappings.map(mapping => <MappingEvidence key={mapping.source.snapshotId} mapping={mapping} />)}
      </section>;
    })}
  </>;
}
