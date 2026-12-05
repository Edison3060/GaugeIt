// JR-018–020. Illustrative mapping review, NOT certification or control-test validation.
export const COMPLIANCE_PREVIEW_VERSION='synthetic-review-v0';
export class ReviewError extends Error {constructor(code){super(code);this.code=code;}}
const ID=/^[A-Za-z0-9_-]{1,64}$/;
const REF=/^SYN-[A-Za-z0-9_-]{1,40}$/;
const UTC=/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z$/;
const branded=new WeakSet(); // In-process mock provenance, NOT cryptographic signing.
function requireReview(ok,code){if(!ok)throw new ReviewError(code);}
function ownKeys(obj,keys){
 return obj!==null&&typeof obj==='object'&&!Array.isArray(obj)
  &&Object.keys(obj).length===keys.length&&keys.every(key=>Object.hasOwn(obj,key));
}
function checkedUtc(value){
 requireReview(typeof value==='string'&&UTC.test(value),'INVALID_REVIEW_TIME');
 const date=new Date(value);
 requireReview(Number.isFinite(date.getTime())&&date.toISOString().slice(0,19)+'Z'===value,'INVALID_REVIEW_TIME');
}
export function candidateMapping(input){
 requireReview(ownKeys(input,['tenantId','snapshotId','frameworkId','frameworkVersion','controlId','sourceCutoffUtc','evidenceRefs']),'UNKNOWN_MAPPING_FIELDS');
 requireReview(['tenantId','snapshotId','frameworkId','frameworkVersion','controlId'].every(k=>typeof input[k]==='string'&&ID.test(input[k])),'INVALID_MAPPING_ID');
 checkedUtc(input.sourceCutoffUtc);
 requireReview(Array.isArray(input.evidenceRefs)&&input.evidenceRefs.length<=3
  &&input.evidenceRefs.every(ref=>typeof ref==='string'&&REF.test(ref))
  &&new Set(input.evidenceRefs).size===input.evidenceRefs.length,'UNSAFE_EVIDENCE_REFERENCE');
 const created=Object.freeze({state:'candidate',compatibility:'PROVISIONAL_SYNTHETIC_ONLY',
  tenantId:input.tenantId,snapshotId:input.snapshotId,frameworkId:input.frameworkId,
  frameworkVersion:input.frameworkVersion,controlId:input.controlId,
  sourceCutoffUtc:input.sourceCutoffUtc,
  evidenceRefs:Object.freeze([...input.evidenceRefs]),review:null});
 branded.add(created);
 return created;
}
export function mockReviewMapping(candidate,review,actor){
 requireReview(candidate&&branded.has(candidate)&&candidate.state==='candidate','UNREVIEWABLE_MAPPING');
 requireReview(ownKeys(review,['reviewerId','reviewedAtUtc','frameworkVersionConfirmed','limitations']),'INVALID_REVIEW');
 requireReview(actor&&actor.tenantId===candidate.tenantId
  &&actor.id===review.reviewerId&&Array.isArray(actor.roles)
  &&actor.roles.includes('mock-compliance-reviewer'),'REVIEWER_DENIED');
 requireReview(typeof review.reviewerId==='string'&&ID.test(review.reviewerId),'INVALID_REVIEW');
 checkedUtc(review.reviewedAtUtc);
 requireReview(review.frameworkVersionConfirmed===candidate.frameworkVersion,'FRAMEWORK_VERSION_MISMATCH');
 requireReview(review.limitations==='MAPPING_ONLY_NO_CONTROL_TEST','LIMITATIONS_REQUIRED');
 const updated=Object.freeze({...candidate,state:'reviewed',review:Object.freeze({...review})});
 branded.add(updated);
 return updated;
}
export function mappingPreview(mapping){
 requireReview(mapping&&branded.has(mapping),'UNTRUSTED_MAPPING');
 requireReview(mapping.state==='candidate'||mapping.state==='reviewed','ACTUAL_CONTROL_TEST_REQUIRED');
 return {status:mapping.state==='reviewed'?'REVIEWED_MAPPING_ONLY':'CANDIDATE_MAPPING_ONLY',
  compatibility:'PROVISIONAL_SYNTHETIC_ONLY',frameworkId:mapping.frameworkId,
  frameworkVersion:mapping.frameworkVersion,controlId:mapping.controlId,
  sourceCutoffUtc:mapping.sourceCutoffUtc,reviewState:mapping.state,
  evidenceStatus:'SYNTHETIC_UNVERIFIED',limitations:'MAPPING_ONLY_NO_CONTROL_TEST',
  certification:'NOT_ASSESSED',complianceAssertion:null,riskConclusion:null};
}
export function validateControl(){throw new ReviewError('ACTUAL_CONTROL_TEST_REQUIRED');}
export function issueCertification(){throw new ReviewError('CERTIFICATION_FORBIDDEN');}
