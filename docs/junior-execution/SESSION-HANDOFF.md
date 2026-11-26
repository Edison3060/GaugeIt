# GaugeIt Session 15 handoff

Session 15 covers JR-141–JR-150 on `work/gaugeit-phase-08`, stacked on the unaccepted Phase 07 head `3cd8baaae634fa1e7e73815c2e583549a88699af` (draft PR #6). The controller remains on Session 15 while evidence is gathered.

| JR | Status |
|---|---|
| | JR-141 | DONE |

Latest checkpoint is JR-141. Registry ownership and dependencies inventoried. Its parent is `3cd8baaae634fa1e7e73815c2e583549a88699af`. See the numbered commit and the [append-only step log](STEP-LOG.md) for paths and commands.

Read the Phase 08 roadmap, suite contracts, product spec, current Java/SQL, phase logs and open stacked PR #6 at 3cd8baaa. V1 has free-text framework identifiers and no registry; V6 is the latest migration. The current legacy mapping preview exposes only a tenant-scoped summary. No FrameworkVersion class exists. Current app owns registry metadata; compliance and rights owners must approve exact editions, licensing and applicability. The Node 24 reference demo exited 0 and returned CANDIDATE_MAPPING_ONLY and REVIEWED_MAPPING_ONLY with certification NOT_ASSESSED. PatchIt draft 4e603619 has aggregate counts and an in-period UTC cutoff, with no framework, control test or signed handoff. GaugeIt mock fixture SHA-256 8532e7725c657ca9259e847f8f46e599c70cb61b32a5a8213eb801deed4998ae has 3 of 10 affected assets, 2 excluded and Apr 2 UTC cutoff. No product code changed.

Specify the versioned framework registry and explicit unknown-ID behavior in JR-142.

Phase 07 acceptance, approved framework editions and usage rights, accountable reviewer and production role policy, signed producer integration, and independent review remain open. Keep the stacked phase unmerged.
