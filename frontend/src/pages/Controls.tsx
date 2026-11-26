import { useEffect, useState } from 'react';
import { ApiProblem } from '../api';
import { FrameworkPanel } from '../components/FrameworkPanel';
import { readFrameworkReport, type ControlReport } from '../frameworkReport';

type LoadState =
  | { kind: 'loading' | 'forbidden' | 'unavailable' }
  | { kind: 'ready'; controls: ControlReport[] };

export function Controls({ tenantId }: { tenantId: string }) {
  const [state, setState] = useState<LoadState>({ kind: 'loading' });

  useEffect(() => {
    const request = new AbortController();
    readFrameworkReport(tenantId, request.signal).then(controls => {
      if (!request.signal.aborted) setState({ kind: 'ready', controls });
    }).catch((error: unknown) => {
      if (!request.signal.aborted) {
        setState({ kind: error instanceof ApiProblem && error.kind === 'forbidden' ? 'forbidden' : 'unavailable' });
      }
    });
    return () => request.abort();
  }, [tenantId]);

  return <section aria-labelledby="controls-title">
    <h1 id="controls-title">Framework controls</h1>
    <p>Synthetic advisory preview.</p>
    {state.kind === 'loading' && <p role="status">Loading framework evidence.</p>}
    {state.kind === 'forbidden' && <p role="alert">The framework preview is unavailable for this session.</p>}
    {state.kind === 'unavailable' && <p role="alert">The full framework report could not be verified.</p>}
    {state.kind === 'ready' && <FrameworkPanel controls={state.controls} />}
  </section>;
}
