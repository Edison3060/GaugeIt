// Synthetic review example, not an audit, approved mapping or certification.
import {readFileSync} from 'node:fs';
import {candidateMapping,mockReviewMapping,mappingPreview} from './compliance.mjs';
const input=JSON.parse(readFileSync(new URL('./fixtures/mapping.synthetic.json',import.meta.url),'utf8'));
const candidate=candidateMapping(input);
const review={reviewerId:'reviewer-1',reviewedAtUtc:'2026-04-03T00:00:00Z',
 frameworkVersionConfirmed:'draft-v0',limitations:'MAPPING_ONLY_NO_CONTROL_TEST'};
const actor={tenantId:'tenant-a',id:'reviewer-1',roles:['mock-compliance-reviewer']};
const reviewed=mockReviewMapping(candidate,review,actor);
console.log(JSON.stringify({candidate:mappingPreview(candidate),mockReviewed:mappingPreview(reviewed)},null,2));
