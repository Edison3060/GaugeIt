# GaugeIt Session 17 handoff

Session 17 covers JR-161–JR-170 on `work/gaugeit-phase-09`, stacked on unmerged Phase 08 at `9e2eb470dbad0609ab6a3f48c3d2680656769a1e`. [Phase 08 draft PR #7](https://github.com/Edison3060/GaugeIt/pull/7) remains open. Read the repository controller before starting any further increment.

| JR | Status | Checkpoint |
|---|---|---|
| JR-161 | DONE | [12d25355](https://github.com/Edison3060/GaugeIt/commit/12d25355b4065b04efdf57fff7076daecadcfd8d) |
| JR-162 | IN REVIEW | [e0f8d3dc](https://github.com/Edison3060/GaugeIt/commit/e0f8d3dca87522b380bb1e09580214301b5d9db9) |
| JR-163 | IN REVIEW | [c0310d52](https://github.com/Edison3060/GaugeIt/commit/c0310d52af35500857e45ff1fc629b7764b22456) |
| JR-164 | IN REVIEW | [d359be0f](https://github.com/Edison3060/GaugeIt/commit/d359be0f45d4c23544c3cdb3fe3fc5da0b379b50) |
| JR-165 | IN REVIEW | [4ad8074f](https://github.com/Edison3060/GaugeIt/commit/4ad8074f5609faf41353722e5f0b18eba55c3962) |
| JR-166 | DONE | [940466ba](https://github.com/Edison3060/GaugeIt/commit/940466ba7d9a665501bbb0c16547a5044a13ffb4) |
| JR-167 | IN REVIEW | [bc702729](https://github.com/Edison3060/GaugeIt/commit/bc7027290bcb048451392e12d51638e8a4c4fce8) |
| JR-168 | IN REVIEW | [2f923db1](https://github.com/Edison3060/GaugeIt/commit/2f923db13e0cfbf5117531f8d1d20d0fad3c085b) |
| JR-169 | IN REVIEW | [fa984fc7](https://github.com/Edison3060/GaugeIt/commit/fa984fc7f582cbe688ff8edbca0ac9a3cf510b49) |
| JR-170 | IN REVIEW | This commit |

## Latest evidence

Verify rejected filters and stale responses preserve isolation

Fresh PostgreSQL 16.16 with Java 21.0.11 and Maven 3.9.11 mvn verify passed 131/131, exit 0. A previous local run against the browser-seeded database failed two baseline row-count assertions; rerun on a fresh database fixed the environment. Node 24.22.3 typecheck, 48/48 DOM tests and bundle build passed, as did 42/42 reference tests. HTTP tests confirmed anonymous 401, foreign or revoked membership 403, invalid/duplicate selectors 400, missing local quarter null even when a foreign tenant has data, and unchanged snapshot and journal counts. DOM tests confirmed an aborted late response and mismatched identity/counter cannot replace current values. Live Chromium tested invalid filters and preserved the valid result. Disable gaugeit.synthetic.preview.enabled to close dashboard server access. Production and independent review remain open.

## Remaining work

Reconcile exact-head checks and the controller. Signed PatchIt exports, approved source population and cutoff, production authorization and privacy, independent security/accessibility review and accepted upstream phases remain open. The preview is synthetic and gated. No production release is authorized.
