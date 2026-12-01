# Private release evidence

## Scope

GaugeIt Operations owns this rehearsal and the release record. The tooling reads local metadata for one exact candidate. Store only sanitized evidence references and timestamps in the record. Keep unrestricted logs, customer exports, credentials, certificates and backup bytes in approved storage. Independent reviewers verify the original records and change approval before a private launch.

The current Phase 12 candidate is blocked. The production Compose file defines no services. The root Caddyfile is a historical template. Keep approved private infrastructure and deployment authority outside this repository workflow.

## Evidence record v1

Supply UTF-8 JSON with one object containing `schemaVersion` (integer 1), `candidateSha` (full lowercase 40-character GaugeIt Git SHA), and `checks` (object keyed by the names below). Keys may be absent where evidence is missing. Each present check has four required fields: `commitSha` (full lowercase 40-character SHA), `result` (`PASS` or `FAIL`), `scope` (`candidate` or `synthetic`), and `observedAt` (UTC `YYYY-MM-DDTHH:MM:SSZ`). It also has a required `reference`, a short sanitized, nonempty locator in the team's approved evidence store. There are no nullable fields or unknown keys. Each candidate record identifies the revision actually observed. Pass the independently established candidate SHA to the tool separately.

| Key | Evidence to verify independently | Owner |
|---|---|---|
| `backend` | Java 21 Maven verification and supported disposable PostgreSQL, including Flyway and readiness | GaugeIt engineering |
| `frontend` | npm lockfile install, lint, typecheck, DOM tests and build. Use the checked-in npm lint task, which fails on ESLint warnings and errors. | GaugeIt engineering |
| `http_security` | Same candidate HTTP authorization, tenant isolation, CSRF and bounded input checks | Security |
| `compose` | Isolated Compose startup and loopback verification on the candidate | GaugeIt engineering |
| `scanners` | Source, lockfile and packaged image scan logs for the candidate | Security |
| `restore_rollback` | Restore rehearsal with schema, provenance and artifact comparisons, timed RPO/RTO against approved units and thresholds, plus a tested rollback record | Operations |
| `tls_health` | Private proxy, verified TLS endpoint and DB-backed health on the observed candidate | Operations and Security |
| `signed_patchit` | Signed producer bytes authenticated against the approved key, tenant binding, a half-open UTC period and explicit source cutoff, eligible asset and evaluated ticket denominators with exclusions, and remediation seconds and cohort. A measured zero and a missing rate have different meanings. | PatchIt and GaugeIt owners |
| `privacy_and_mapping` | Independent privacy review for the intended audience plus traceable human review of published mapping claims and caveats | Privacy and Compliance |
| `release_approval` | Approved phase gates, named independent reviewers and change authority for this candidate | Repository owner and Operations |

Missing, failed, synthetic-only or revision-mismatched evidence leaves the candidate blocked. A check can record candidate scope when it verifies the actual candidate and fulfills that check's criteria. A reference fixture or rehearsal alone has synthetic scope for producer, privacy, private TLS and operational approval. Invalid JSON, unknown checks, duplicate keys and malformed fields are rejected. Complete metadata goes to independent review. The checker trusts no supplied reference as proof and grants no release authority.

PR association and the revision actually tested are distinct. For PR checks record the test merge revision when the workflow checks out the merge ref. Record the independently verified candidate revision for launch, and reconcile the GitHub checks required by the PR before merge. [GitHub pull request events](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows#pull_request) and [required checks](https://docs.github.com/en/pull-requests/how-tos/merge-and-close-pull-requests/troubleshooting-required-status-checks), accessed 2026-12-01.

## Local verification

From the repository root, run `python3 backend/scripts/test-private-release-evidence.py -v`. The test suite generates fictional records and checks that the CLI leaves the input bytes unchanged.

To read an actual metadata record, run `python3 backend/scripts/check-private-release-evidence.py <independently-verified-candidate-sha> <local-record.json>`. Keep the file at or below 32,768 bytes. Exit 1 prints `RELEASE_BLOCKED` and fixed reasons. Exit 2 prints `INVALID_RELEASE_EVIDENCE`. Exit 0 prints `INDEPENDENT_REVIEW_REQUIRED` and only means the metadata has no structural gaps. Keep the exact GitHub job, restore and private-environment evidence available to reviewers. Leave the prior environment selected if candidate evidence or rollback is unresolved.
