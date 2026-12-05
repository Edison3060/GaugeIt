# Import review inventory

2026-11-22. GaugeIt importer and UI are owned by GaugeIt maintainers. PatchIt exporter owner supplies authenticated contract evidence. GaugeIt security and reporting owners must approve production upload permissions and quality policy.

Inspected Phase 04 source through JR-075. No Imports page or upload controller exists. The React shell obtains identity from the server. CISO, reviewer and board roles are provisional. Spring Security validates session and CSRF; TenantGuard rechecks the local membership in PostgreSQL. A global declared-length cap and tenant request budget exist, and the private parser has an 8192-byte limit. The existing attempt journal attaches only to existing snapshots, so invalid files have no corresponding durable record. Existing read-only previews are disabled by default.

The original Q1 fixture can prove 3/10 with 2 exclusions and an April 2 source cutoff. The parser cannot supply a producer report time or approved source freshness classification. The PatchIt tree is planning-only. Default runtime must keep uploads unavailable until authentic producer, role, streaming quotas, retention, privacy and independent security decisions are approved.
