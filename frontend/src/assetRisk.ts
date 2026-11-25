export const severityLabels = {
  critical: 'Critical',
  high: 'High',
  medium: 'Medium',
  low: 'Low',
  info: 'Informational',
  unknown: 'Unknown severity',
} as const;

export const groupLabels = { EDGE: 'Edge', INTERNAL: 'Internal' } as const;
export type Severity = keyof typeof severityLabels;
export type AssetRiskGroup = {
  group: keyof typeof groupLabels;
  eligibleAssets: number;
  assignments: Record<Severity, number>;
};

type Period = { startUtc: string; endUtc: string; cutoffUtc: string; fixtureSha256: string };

export type AssetRiskView =
  | { status: 'OBSERVED'; period: Period; groups: AssetRiskGroup[] }
  | { status: 'NO_EVIDENCE' | 'WITHHELD'; period: null; groups: [] };

export const severities = Object.keys(severityLabels) as Severity[];

function fields(input: unknown, keys: readonly string[]): input is Record<string, unknown> {
  return typeof input === 'object' && input !== null && !Array.isArray(input)
    && Object.keys(input).length === keys.length && keys.every(key => Object.hasOwn(input, key));
}

function isUtc(value: unknown): value is string {
  return typeof value === 'string' && /^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\dZ$/.test(value)
    && Number.isFinite(Date.parse(value)) && new Date(value).toISOString() === value.replace('Z', '.000Z');
}

function isPeriod(value: unknown): value is Period {
  return fields(value, ['startUtc', 'endUtc', 'cutoffUtc', 'fixtureSha256'])
    && isUtc(value.startUtc) && isUtc(value.endUtc) && isUtc(value.cutoffUtc)
    && value.startUtc < value.endUtc && value.endUtc <= value.cutoffUtc
    && typeof value.fixtureSha256 === 'string' && /^[0-9a-f]{64}$/.test(value.fixtureSha256);
}

function count(value: unknown): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= 0;
}

function isGroup(value: unknown): value is AssetRiskGroup {
  if (!fields(value, ['group', 'eligibleAssets', 'assignments'])) return false;
  const assignments = value.assignments;
  return (value.group === 'EDGE' || value.group === 'INTERNAL')
    && count(value.eligibleAssets) && value.eligibleAssets >= 3
    && fields(assignments, severities) && severities.every(key => count(assignments[key]));
}

export function parseAssetRisk(input: unknown): AssetRiskView | null {
  if (!fields(input, ['status', 'period', 'groups', 'methodId', 'populationMethod'])
    || input.methodId !== 'fixture-open-critical-assignment-count-v1'
    || input.populationMethod !== 'fixture-complete-distinct-assets-v1' || !Array.isArray(input.groups)) {
    return null;
  }
  if ((input.status === 'NO_EVIDENCE' || input.status === 'WITHHELD')
    && input.period === null && input.groups.length === 0) {
    return { status: input.status, period: null, groups: [] };
  }
  if (input.status !== 'OBSERVED' || !isPeriod(input.period) || input.groups.length < 1
    || input.groups.length > 2 || !input.groups.every(isGroup)
    || new Set(input.groups.map(group => group.group)).size !== input.groups.length) return null;

  return { status: input.status, period: input.period, groups: input.groups };
}
