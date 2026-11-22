# Reporting period and cutoff inventory

2026-11-22. GaugeIt importer owner: GaugeIt maintainers. Producer fields and provenance: PatchIt exporter owner. Reporting window and publication policy: GaugeIt reporting owner and independent reviewers.

At `57c25091`, the parser accepts UTC start, end and source cutoff; the Java snapshot domain and Flyway V1/V2 persist them separately from database-owned ingestion time. There is no producer report-generation timestamp. The parser currently permits a cutoff inside the window. The import service locks the tenant and checks overlaps using the source-qualified half-open predicate in the journal repository. Snapshot repository paging uses ingestion order and is unsuitable for reporting chronology. No trend implementation or PeriodValidator exists.

The checked-in Q1 fixture is [January 1, April 1), UTC, cutoff April 2, with 3 affected of 10 eligible and 2 excluded. Source inspection matches this baseline; CI regression evidence for the starting SHA is recorded in the previous handoff. PatchIt main tree `9b492fb2783cdfd3ee37968b3c7a585e2b6c5624` has an export roadmap and no exporter or authentic fixture. Signed producer window/cutoff/report time definitions, tenant and denominator semantics, historical correction and freshness policy remain pending.
