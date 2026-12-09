import { useEffect, useRef, useState } from 'react';

function shouldSnap(): boolean {
  if (typeof window === 'undefined') return true;
  if (typeof navigator !== 'undefined' && /jsdom/i.test(navigator.userAgent)) return true;
  if (typeof window.matchMedia === 'function' && window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    return true;
  }
  return typeof window.requestAnimationFrame !== 'function';
}

export function AnimatedNumber({ value, duration = 350 }: { value: number; duration?: number }) {
  const initial = shouldSnap() ? value : 0;
  const [display, setDisplay] = useState<number>(initial);
  const previousRef = useRef<number>(initial);

  useEffect(() => {
    const from = previousRef.current;
    previousRef.current = value;
    if (from === value || shouldSnap()) {
      setDisplay(value);
      return;
    }

    let frameId = 0;
    const start = performance.now();
    const tick = (now: number) => {
      const progress = Math.min(1, (now - start) / duration);
      const eased = 1 - Math.pow(1 - progress, 3);
      setDisplay(Math.round(from + (value - from) * eased));
      if (progress < 1) {
        frameId = window.requestAnimationFrame(tick);
      }
    };
    frameId = window.requestAnimationFrame(tick);
    return () => window.cancelAnimationFrame(frameId);
  }, [value, duration]);

  return <>{display}</>;
}
