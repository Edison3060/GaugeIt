# Framework and control reference catalog

This catalog is a small GaugeIt-owned index for synthetic advisory mapping.
The catalog carries identifiers, exact edition labels and publisher pointers.
Approval of the catalog for production and its terms of use remains pending.

| Framework ID | Exact edition key | Control ID | Reference owner |
|---|---|---|---|
| ISO-27001 | 2022 | A.8.8 | ISO/IEC 27001:2022, Annex A |
| SOC-2 | 2017-TSC-2022-POF | CC7.1 | AICPA 2017 Trust Services Criteria with revised 2022 points of focus |
| PCI-DSS | 4.0.1 | 6.3.3 | PCI Security Standards Council, PCI DSS v4.0.1 |

## Contract

The exact key is three required case-sensitive strings, `frameworkId`,
`edition` and `controlId`. Max storage lengths are 32, 32 and 24 characters.
Each result also contains a required official HTTPS `publisherUrl` and
`REFERENCE_METADATA_ONLY` usage. The registry is shared reference metadata.
Tenant, time, counts and denominators are inapplicable to registry entries.
The synthetic mapping workflow below binds those facts from GaugeIt snapshots.

Lookup accepts only the complete key and returns an explicit empty result
for all unknown tuples, including unsupported edition, partial ID, ambiguous
alias or a recognized ID paired with the wrong framework. It never selects a
newer edition as a fallback. The service has no catalog write or network route.
Historical references stay pinned to the edition stored on the mapping.
A future catalog update requires a reviewed additive migration and publisher
verification. Keep approved copies and permissions with the compliance owner.

No publisher text, images, logos, entitlement or full framework catalogs are
bundled. The pointers serve for reviewer lookup. Obtain licensed access and
review redistribution rights and applicable amendments before wider use.
The coverage is one illustrative control per edition. A lookup is neither a
control test nor a determination that the control applies to a tenant.

## Sources checked on 2026-11-26

- ISO lists edition 3 (2022). Annex A identifier corroborated against public
  statements of applicability. An authorized reviewer must confirm the ID and
  relevant amendments in the licensed copy.
  [ISO edition](https://www.iso.org/standard/27001) ·
  [Annex A identifier corroboration](https://www.euronext.com/sites/default/files/2025-12/Euronext%20Clearing%20SoA%20-%20ISO27001.pdf?VersionId=kfSTrBuyPTM8ENlrtycG48x3.DBn1hf9) ·
  [ISO copyright](https://www.iso.org/copyright.html).
- AICPA publishes the 2017 criteria with 2022 revised points of focus. CC7.1
  appears in its public reference PDF, page 33.
  [AICPA edition](https://www.aicpa-cima.com/resources/download/2017-trust-services-criteria-with-revised-points-of-focus-2022) ·
  [Public reference PDF](https://us.aicpa.org/content/dam/aicpa/interestareas/frc/assuranceadvisoryservices/downloadabledocuments/trust-services-criteria-redlined.pdf).
- PCI SSC published v4.0.1 in June 2024 and references 6.3.3 in its public
  material. The primary PDF was access-restricted during this check.
  [PCI SSC library](https://www.pcisecuritystandards.org/document_library/?class=pcidss&doc=pci_dss) ·
  [Publication announcement](https://blog.pcisecuritystandards.org/just-published-pci-dss-v4-0-1) ·
  [Public reference](https://www.pcisecuritystandards.org/wp-content/uploads/2026/11/APCM_THURS_07_FONG_FINAL.pdf) ·
  [License policy](https://www.pcisecuritystandards.org/about_us/policies/).

PatchIt draft `4e603619` supplies a provisional aggregate with no framework or
direct control evidence. The current offline GaugeIt synthetic import remains
the only input for mapping demonstrations. The selected editions and control
IDs are a provisional seed, pending owner and reviewer approval.

## Local catalog check

A PostgreSQL-backed test looked up all three rows and verified exact control
keys, the HTTPS publisher host and metadata-only usage for each. This service
has no chart or browser view. The registry itself carries no dates or
population measures. The mapping lifecycle test traces those facts to the
original Q1 fixture.
