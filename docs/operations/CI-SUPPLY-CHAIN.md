# Phase 11 synthetic CI gate

## Contract

Every job checks out the same event revision and runs with read-only repository
permissions. Commit references for external Actions are 40 hexadecimal
characters and come from the publisher's repository. The backend build and
runtime images and both PostgreSQL uses carry registry manifest SHA-256
digests. Review digest refreshes on a new commit with the same gate.

| Check | Required evidence |
|---|---|
| Backend | Java 21 and PostgreSQL 16, Maven verify, DB-backed readiness and isolated loopback Compose |
| Migration | Flyway validates V1–V9 checksums on startup and rejects a future revision in the disposable recovery rehearsal |
| Frontend | Node 24, npm ci from the tracked lockfile, typecheck, DOM tests and production bundle compilation |
| Static scan | Semgrep CLI against the versioned local rules, with findings and scanner errors treated as failures |
| Dependency and image scan | Trivy CLI, HIGH and CRITICAL vulnerability findings including unfixed findings, and a fresh database download or valid scanner-managed database |
| Compose | Render with explicit disposable settings, require loopback publication, and reject missing database credentials |

A check result takes the form of a Git revision, workflow/job name, conclusion
and exit status where available. Failed installation, scan or runtime verification
blocks that check. Use remediation or a new pinned version for rollback. Keep
prior failures visible. The existing PR stack remains the phase review surface.

The app source is synthetic here. The unsigned PatchIt preview remains a
rejection fixture. A real signed PatchIt source file, independent security
review and repository owner approval for required-check rules remain pending.

Sources verified 2026-11-29. [GitHub Actions secure use](https://docs.github.com/en/actions/reference/security/secure-use),
[Docker base image guidance](https://docs.docker.com/build/building/best-practices/),
[npm ci](https://docs.npmjs.com/cli/v11/commands/npm-ci),
[Semgrep CLI](https://semgrep.dev/docs/cli-reference),
[Trivy CLI](https://trivy.dev/docs/latest/guide/configuration/others/).
