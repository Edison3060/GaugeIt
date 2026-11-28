# Synthetic executive report archive

A separate, default-off flag `gaugeit.synthetic.report-archive.enabled`
requires the existing synthetic preview flag. These routes use live
tenant membership and share the application request and response budgets.
Writes require the session CSRF token. Disable the archive flag to stop
all archive actions while retaining existing records.

## API

All routes are under `/api/v1/tenants/{tenantId}/executive-report-revisions`.
Periods use UTC calendar quarters and the existing draft selection rules.

| Request | Access | Result |
|---|---|---|
| GET with year and quarter | CISO, reviewer, board viewer | Revisions for that quarter. Board viewers see only reviewed revisions. |
| POST with year and quarter | CISO | Stage an immutable revision from a selected snapshot with a verified cutoff. Identical bytes reuse the saved revision. |
| GET with revision UUID followed by /preview | CISO, reviewer | The exact saved print-safe HTML attachment for review. |
| POST with revision UUID followed by /review and sha256 | Reviewer | Record a review of the exact saved bytes. The reviewer must differ from the staging actor. |
| GET with revision UUID followed by /download | CISO, reviewer, board viewer | Reviewed HTML attachment. An unreviewed or absent revision returns 404. |

Only the parameters shown are accepted, once each. No custom title, report
body, scope override or claimed reviewer is accepted. Review rejects a
wrong digest or different reviewer on a previously reviewed revision
with 409. A same-reviewer retry with the correct digest is idempotent.

Revision metadata contains a UUID, integer template revision, creation time
in UTC, lowercase hex SHA-256 over exact UTF-8 bytes, and nullable review
time in UTC. Attachments return the SHA-256 in X-Report-SHA256 and use a
server-owned filename. Reviewer and staging identities stay in the internal
archive, outside the attachment and list response. The review attests to
a synthetic artifact and carries no certification or production authority.

## Evidence and retention

The attachment preserves the inclusive start, exclusive end, exact source
cutoff, source digest and schema, asset and SLA method and eligible counts,
exclusions, and verified resolutions. Optional remediation comparisons
retain both source references and use seconds with exact numerator and
denominator. A zero denominator leaves the percentage unavailable. The
artifact shows historical scope and synthetic limitations. It uses semantic
headings and lists, plain UTF-8 HTML with no scripts or external resources,
and may be printed by the browser. A hash in the content policy allows only
the fixed inline stylesheet for reflow and printing.

A revision and its optional review are append-only. One composite tenant
foreign key protects each snapshot reference. Review binds the staged actor,
revision and byte digest. Prior revisions remain individually addressable
after a later import, staging or review. Download processing records revision
and principal attribution in the application log. The preview is capped at
32 KiB per artifact and 100 revisions per tenant. No automated expiry or
production retention term is approved. Production access, release, identity
retention and deletion policy remain subject to owner and security review.

Synthetic fixtures do not supply signed PatchIt bytes or human approval of
real business reporting. See [the draft contract](EXECUTIVE-DRAFT.md) for
the source contract. For the attachment header, see
[MDN Content-Disposition](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Content-Disposition)
(accessed November 28, 2026).
The stylesheet hash follows [MDN style-src guidance](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Content-Security-Policy/style-src)
(accessed November 28, 2026).
