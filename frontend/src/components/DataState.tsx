import type { ReactNode } from 'react';

export function DataState({ message, guidance, alert = false, children }: {
  message: string;
  guidance: string;
  alert?: boolean;
  children?: ReactNode;
}) {
  return <div className="data-state">
    <div role={alert ? 'alert' : 'status'}>
      <p><strong>{message}</strong></p>
      <p>{guidance}</p>
    </div>
    {children}
  </div>;
}
