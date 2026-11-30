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

## Session 22 exercised check results

JR-213 GitHub runners reported failure before exposing any job steps for
[backend and Compose](https://github.com/Edison3060/GaugeIt/actions/runs/46270913645),
[frontend](https://github.com/Edison3060/GaugeIt/actions/runs/46270913638),
[reference](https://github.com/Edison3060/GaugeIt/actions/runs/46270913669), and
[scanner](https://github.com/Edison3060/GaugeIt/actions/runs/46270913642).
The scanner retry showed the same outcome. Job log downloads returned
BlobNotFound. The same pattern already occurred on the earlier docs-only
JR-211 revision, including [the unchanged backend workflow](https://github.com/Edison3060/GaugeIt/actions/runs/46270624891).
The cause is unconfirmed and these conclusions block phase acceptance.

Locally, Node 24.22.3 and npm 11.19.1 installed from the lockfile and passed
typecheck, 58 DOM tests and build. Node also passed 42 reference tests.
Semgrep 1.187.0 passed three local rules across 87 scanned inputs.
Trivy 0.76.2 loaded its vulnerability database and found zero HIGH or
CRITICAL issues in the npm lockfile with development dependencies included.
The checks used workspace temporary directories after the first runs could
not create temporary files. Docker Compose 5.8.1 rendered cleanly and both
published ports resolved to 127.0.0.1. The scratch runtime has no Docker
daemon, so the resulting image and full Compose runtime still need CI.

### Refusal evidence

Using a private temporary directory outside the project, run Semgrep with
the committed rules against an isolated application.properties fixture
containing `spring.flyway.clean-disabled=false`. It reported
`flyway-clean-enabled` and exited 1. A missing rules file exited 7. Neither
fixture was committed or used to start the backend. Run `trivy fs` against
the frontend with an empty temporary cache and `--skip-db-update`. It
reported that the first run needs its database and exited 1. The workflow
does not request a database skip or ignore these errors.

Docker Compose 5.8.1 returned nonzero for each of the three missing values
`POSTGRES_DB`, `POSTGRES_USER` and `POSTGRES_PASSWORD` using
`--env-file /dev/null --profile app config --quiet`. The same command
succeeded with all three disposable values present. This check only
renders configuration. The full CI Compose job additionally attempts
a conflict on an occupied loopback port and checks the live database.

## Final source recheck on 2026-11-30

Each of the four GitHub PR workflows on source `5106ae0ddb15c93dc206e3fefaffa09db36ed752` failed again on attempt 2 with zero recorded job steps and an empty runner name. The retried scanner log returned HTTP 404 BlobNotFound. The cause remains unconfirmed. Runs are [backend and Compose](https://github.com/Edison3060/GaugeIt/actions/runs/46272400055), [frontend](https://github.com/Edison3060/GaugeIt/actions/runs/46272400011), [reference](https://github.com/Edison3060/GaugeIt/actions/runs/46272399954), and [supply-chain](https://github.com/Edison3060/GaugeIt/actions/runs/46272399951). JR-214 stays BLOCKED, and the Phase 11 merge gate stays closed.

Maven 3.9.11 and Java 21.0.13.1 ran `mvn -B -ntp -f backend/pom.xml verify` with disposable PostgreSQL 16.16. Exit 0, 148 tests, zero failures, errors, or skips, including Flyway V1–V9 and the telemetry test. A first attempt used a JRE without the full Java 21 compiler files. The completed run used a full JDK without repository changes. Node 24.22.3 and npm 11.19.1 ran `npm ci`, typecheck, 60 DOM tests, build and the 42 reference tests with exit 0. Semgrep 1.187.0 ran 3 rules on 88 targets with zero findings, and Trivy 0.76.2 reported zero HIGH/CRITICAL npm lockfile findings including dev dependencies. Missing Semgrep rules returned 7 and an empty Trivy database with updates disabled returned 1. Compose 5.8.1 rendered both publications at 127.0.0.1 with exit 0. Removing each required database setting independently returned exit 1. A Docker daemon is needed for the remaining image scan and live Compose jobs.
