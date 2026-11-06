# GaugeIt: owner-reserved decisions and routine design choices

Existing suite scoping questions are **not approvals**. Log decisions with explicit status and cite the affected original JRs.

### DEC-YYYY-NN | PENDING | JR-XXX | Title
- **Exact question requiring owner approval:**
- **RECOMMENDED ANSWER:** Best-supported option FIRST.
- **Why:** Grounded evidence, numerical consequences and risks.
- **Alternatives / trade-offs:**
- **Blocked JR IDs:** Exact dependent steps; continue unrelated safe work.
- **Owner approval and timestamp:** Pending until answered.
- **GitHub issue, commit or PR:**

### YYYY-MM-DD | Routine engineering decision | JR-XXX
- **Selected implementation and rationale:**
- **Alternatives and why rejected:**
- **Test/rollback evidence and Git SHA:**

_No JR execution-session decisions have yet been recorded._

### DEC-2026-01 | PENDING | JR-002–JR-005 | Leadership periodic report/view boundary
- **Exact question requiring owner approval:** May GaugeIt proceed with an initially **read-only periodic aggregate report shell**, sourced exclusively from manual offline PatchIt JSON, with ALL ratio/chart views unavailable until signed populations, metric methods, user roles/tenant policy and source freshness thresholds exist? Which leadership roles and permitted aggregate categories are approved for the first shell?
- **RECOMMENDED ANSWER:** Approve the **offline, tenant-authorized read-only summary boundary** now and keep numerical/report claims and sensitive asset identifiers disabled until separately approved schema, denominators, freshness and access policy. Preserve explicit source cutoff and methodology in any eventual display.
- **Why:** Locked suite architecture already prohibits live ticket access; the first-pass GaugeIt Product Spec is unsigned, no actual PatchIt producer payload exists, and missing denominators could produce misleading charts. This option avoids false status or privacy exposure while enabling later implementation.
- **Alternatives / trade-offs:** (a) Develop provisional chart and fake payload now: faster demo but hardcodes owner-reserved schema/denominators and risks rework; **reject**. (b) Live PatchIt DB/API queries: violates suite boundary; **not an option**. (c) Wait for every policy before even designing UI: safest but delays independent boundary documentation.
- **Blocked JR IDs:** JR-002 contract acceptance; JR-003 implementation; JR-004 output verification; JR-005 runtime negative tests. JR-006 survey remains independently eligible.
- **Owner approval and timestamp:** PENDING, no signature or authorized roles/population/freshness threshold provided.
- **GitHub issue, commit or PR:** `work/gaugeit-phase-01`; see JR-002 checkpoint and STEP-LOG.
