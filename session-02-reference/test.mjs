import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {ProvisionalConsumer} from '../session-01-reference/consumer.mjs';
import {previewAggregate,previewDetailedExport,previewAssetIdentifiers,configureRetention,TEST_POLICY,TEST_MIN_GROUP} from './governance.mjs';
const valid=JSON.parse(readFileSync(new URL('../session-01-reference/fixtures/valid.synthetic.json',import.meta.url),'utf8'));
const actor={tenantId:'tenant-a',roles:['mock-importer','mock-leader']};
const snapshot=(eligible,affected)=>{const x=structuredClone(valid);x.population.eligibleAssets=eligible;x.population.affectedAssets=affected;return x;};
const service=(eligible=10,affected=3)=>{const s=new ProvisionalConsumer();s.ingest(JSON.stringify(snapshot(eligible,affected)),actor);return s;};
const report=(s,opts={})=>previewAggregate(s,{tenantId:'tenant-a',actor,nowUtc:'2026-04-03T00:00:00Z',
 thresholdSeconds:172800,policy:TEST_POLICY,...opts});
const fail=(code,fn)=>assert.throws(fn,e=>e.code===code);
test('JR-014 normal 6/12 yields 50%, cutoff 86400s and approved method label',()=>{
 const r=report(service(12,6));assert.equal(r.status,'SYNTHETIC_AGGREGATE_PREVIEW');
 assert.deepEqual([r.population.eligibleAssets,r.population.affectedAssets,r.population.unaffectedAssets],[12,6,6]);
 assert.equal(r.population.affectedPercent,50);assert.equal(r.sourceAgeSeconds,86400);
 assert.equal(r.sourceCutoffUtc,'2026-04-02T00:00:00Z');assert.equal(r.population.units,'distinct assets');
 assert.equal(r.complianceAssertion,null);assert.equal(r.riskConclusion,null);assert.equal(r.population.excludedCount,null);
});
test('JR-015 original 3/10 is suppressed despite denominator 10',()=>{const r=report(service());assert.equal(r.status,'COHORT_SUPPRESSED');assert.equal(r.data,null);});
test('JR-015 tiny total, complement and zero denominator suppressed',()=>{
 for(const [eligible,affected] of [[4,2],[10,6],[10,10],[0,0]]){const r=report(service(eligible,affected));assert.equal(r.status,'COHORT_SUPPRESSED');assert.equal(r.data,null);}
});
test('JR-015 absent privacy policy denied',()=>fail('PRIVACY_POLICY_NOT_APPROVED',()=>report(service(12,6),{policy:null})));
test('JR-015 no freshness threshold denied',()=>fail('FRESHNESS_POLICY_REQUIRED',()=>report(service(12,6),{thresholdSeconds:null})));
test('JR-015 stale and future source cutoffs withheld',()=>{
 const s=service(12,6);assert.equal(report(s,{nowUtc:'2026-06-01T00:00:00Z'}).status,'WITHHELD_UNVERIFIED_FRESHNESS');
 assert.equal(report(s,{nowUtc:'2026-04-01T00:00:00Z'}).status,'WITHHELD_UNVERIFIED_FRESHNESS');
});
test('JR-015 no source has null data',()=>{const r=report(new ProvisionalConsumer());assert.equal(r.status,'NO_SOURCE');assert.equal(r.data,null);});
test('JR-015 cross-tenant and unauthenticated mock actors denied',()=>{
 const s=service(12,6);
 fail('MOCK_AUTH_REQUIRED',()=>report(s,{actor:{tenantId:'tenant-b',roles:['mock-leader']}}));
 fail('MOCK_AUTH_REQUIRED',()=>report(s,{actor:null}));
 fail('MOCK_AUTH_REQUIRED',()=>report(s,{actor:{tenantId:'tenant-a',roles:['mock-importer']}}));
});
test('JR-015 exports, identifiers and retention are disabled',()=>{
 fail('EXPORT_NOT_AUTHORIZED',previewDetailedExport);
 fail('SENSITIVE_IDENTIFIERS_FORBIDDEN',previewAssetIdentifiers);
 fail('RETENTION_POLICY_NOT_APPROVED',configureRetention);
});
test('JR-015 injected asset and email never appear in whitelisted response',()=>{
 const s=service(12,6),original=s.report.bind(s);
 s.report=(...args)=>({...original(...args),assetName:'secret-host',clientEmail:'secret@example.invalid'});
 const r=JSON.stringify(report(s));assert.equal(r.includes('secret-host'),false);
 assert.equal(r.includes('secret@example.invalid'),false);
});
test('JR-012 demo min group is not an approved real policy',()=>{assert.equal(TEST_MIN_GROUP,5);assert.equal(TEST_POLICY,'preview-privacy-v0');});

import {candidateMapping,mockReviewMapping,mappingPreview,validateControl,issueCertification,
  COMPLIANCE_PREVIEW_VERSION} from './compliance.mjs';
const candidateInput=JSON.parse(readFileSync(new URL('./fixtures/mapping.synthetic.json',import.meta.url),'utf8'));
const reviewer={tenantId:'tenant-a',id:'reviewer-1',roles:['mock-compliance-reviewer']};
const reviewInput={reviewerId:'reviewer-1',reviewedAtUtc:'2026-04-03T00:00:00Z',
 frameworkVersionConfirmed:'draft-v0',limitations:'MAPPING_ONLY_NO_CONTROL_TEST'};
const candidateWith=(changes={})=>candidateMapping({...candidateInput,...changes});
test('JR-019 candidate displays version/source cutoff, never certification',()=>{
 const v=mappingPreview(candidateWith());
 assert.equal(v.status,'CANDIDATE_MAPPING_ONLY');
 assert.equal(v.frameworkVersion,'draft-v0');assert.equal(v.sourceCutoffUtc,'2026-04-02T00:00:00Z');
 assert.equal(v.certification,'NOT_ASSESSED');assert.equal(v.complianceAssertion,null);
});
test('JR-019 mock review preserves original candidate, only review statement allowed',()=>{
 const original=candidateWith();const reviewed=mockReviewMapping(original,reviewInput,reviewer);
 assert.equal(original.state,'candidate');assert.equal(Object.isFrozen(original),true);
 assert.equal(reviewed.state,'reviewed');assert.equal(Object.isFrozen(reviewed),true);
 const display=mappingPreview(reviewed);assert.equal(display.status,'REVIEWED_MAPPING_ONLY');
 assert.equal(display.complianceAssertion,null);assert.equal(display.certification,'NOT_ASSESSED');
});
test('JR-020 missing framework version and injected certification field rejected',()=>{
 fail('INVALID_MAPPING_ID',()=>candidateWith({frameworkVersion:''}));
 fail('UNKNOWN_MAPPING_FIELDS',()=>candidateMapping({...candidateInput,certified:true}));
});
test('JR-020 traversal, raw email and duplicate evidence references rejected',()=>{
 fail('UNSAFE_EVIDENCE_REFERENCE',()=>candidateWith({evidenceRefs:['../../secret']}));
 fail('UNSAFE_EVIDENCE_REFERENCE',()=>candidateWith({evidenceRefs:['user@example.invalid']}));
 fail('UNSAFE_EVIDENCE_REFERENCE',()=>candidateWith({evidenceRefs:['SYN-ref1','SYN-ref1']}));
});
test('JR-020 invalid UTC date or source cutoff rejected',()=>{
 fail('INVALID_REVIEW_TIME',()=>candidateWith({sourceCutoffUtc:'2026-02-30T00:00:00Z'}));
 fail('INVALID_REVIEW_TIME',()=>candidateWith({sourceCutoffUtc:'2026-04-02T07:00:00+07:00'}));
});
test('JR-020 reviewer spoof, wrong tenant and missing role denied',()=>{
 const c=candidateWith();
 fail('REVIEWER_DENIED',()=>mockReviewMapping(c,reviewInput,{...reviewer,tenantId:'tenant-b'}));
 fail('REVIEWER_DENIED',()=>mockReviewMapping(c,reviewInput,{...reviewer,id:'another'}));
 fail('REVIEWER_DENIED',()=>mockReviewMapping(c,reviewInput,{...reviewer,roles:[]}));
});
test('JR-020 missing limitation and framework revision mismatch denied',()=>{
 const c=candidateWith();
 fail('LIMITATIONS_REQUIRED',()=>mockReviewMapping(c,{...reviewInput,limitations:''},reviewer));
 fail('FRAMEWORK_VERSION_MISMATCH',()=>mockReviewMapping(c,{...reviewInput,frameworkVersionConfirmed:'v2'},reviewer));
 fail('INVALID_REVIEW_TIME',()=>mockReviewMapping(c,{...reviewInput,reviewedAtUtc:'2026-02-30T00:00:00Z'},reviewer));
});
test('JR-020 fabricated reviewed mapping lacks in-process provenance',()=>{
 const fake={...candidateInput,state:'reviewed'};
 fail('UNTRUSTED_MAPPING',()=>mappingPreview(fake));
 fail('UNREVIEWABLE_MAPPING',()=>mockReviewMapping(fake,reviewInput,reviewer));
});
test('JR-020 validated/control-test/attestation always denied',()=>{
 const c=candidateWith();
 fail('ACTUAL_CONTROL_TEST_REQUIRED',()=>validateControl(c,{evidence:'forged'}));
 fail('CERTIFICATION_FORBIDDEN',()=>issueCertification(c));
});
test('JR-020 review replay rejected, cannot mutate source candidate',()=>{
 const c=candidateWith(),r=mockReviewMapping(c,reviewInput,reviewer);
 fail('UNREVIEWABLE_MAPPING',()=>mockReviewMapping(r,reviewInput,reviewer));
 assert.equal(c.state,'candidate');assert.equal(c.review,null);
});
test('JR-017 version is synthetic, never approved framework edition',()=>{
 assert.equal(COMPLIANCE_PREVIEW_VERSION,'synthetic-review-v0');
});
