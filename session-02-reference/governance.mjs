// JR-013–015. Synthetic-only privacy preview, NOT server authentication.
export const TEST_POLICY = 'preview-privacy-v0';
export const TEST_MIN_GROUP = 5; // illustrative, not an approved policy
export class PreviewError extends Error { constructor(code) {super(code);this.code=code;} }
function demand(ok,code){if(!ok)throw new PreviewError(code);}
function withheld(status){return {status,compatibility:'PROVISIONAL_SYNTHETIC_ONLY',data:null,complianceAssertion:null,riskConclusion:null};}
export function previewAggregate(service,{tenantId,actor,nowUtc,thresholdSeconds,policy}={}){
 demand(policy===TEST_POLICY,'PRIVACY_POLICY_NOT_APPROVED');
 demand(Number.isSafeInteger(thresholdSeconds)&&thresholdSeconds>=0,'FRESHNESS_POLICY_REQUIRED');
 demand(typeof tenantId==='string'&&/^[A-Za-z0-9_-]{1,64}$/.test(tenantId),'INVALID_TENANT');
 demand(actor&&actor.tenantId===tenantId&&Array.isArray(actor.roles)&&actor.roles.includes('mock-leader'),'MOCK_AUTH_REQUIRED');
 demand(service&&typeof service.report==='function','INVALID_CONSUMER');
 const r=service.report(tenantId,actor,nowUtc,thresholdSeconds);
 demand(r?.compatibility==='PROVISIONAL_SYNTHETIC_ONLY','UNSUPPORTED_SOURCE');
 if(r.status==='NO_APPROVED_SOURCE'&&r.data===null)return withheld('NO_SOURCE');
 demand(r.status==='PREVIEW_ONLY','UNSUPPORTED_SOURCE');
 if(r.freshness!=='WITHIN_PROVISIONAL_THRESHOLD')return withheld('WITHHELD_UNVERIFIED_FRESHNESS');
 const p=r.population;
 demand(p&&[p.eligibleAssets,p.affectedAssets,p.excludedAssets].every(n=>Number.isSafeInteger(n)&&n>=0)
   &&p.affectedAssets<=p.eligibleAssets&&p.methodId==='distinct-eligible-assets-v0','UNAPPROVED_METRIC');
 const unaffected=p.eligibleAssets-p.affectedAssets;
 if(Math.min(p.eligibleAssets,p.affectedAssets,unaffected)<TEST_MIN_GROUP)return withheld('COHORT_SUPPRESSED');
 return {status:'SYNTHETIC_AGGREGATE_PREVIEW',compatibility:'PROVISIONAL_SYNTHETIC_ONLY',
  sourceCutoffUtc:r.sourceCutoffUtc,reportingWindow:{startUtc:r.reportingWindow.startUtc,endUtc:r.reportingWindow.endUtc},
  sourceAgeSeconds:r.sourceAgeSeconds,
  population:{eligibleAssets:p.eligibleAssets,affectedAssets:p.affectedAssets,unaffectedAssets:unaffected,
   affectedPercent:p.affectedAssets/p.eligibleAssets*100,methodId:p.methodId,units:'distinct assets',excludedCount:null},
  completeness:'UNVERIFIED_SYNTHETIC',minimumGroupPolicy:'TEST_ONLY_NOT_APPROVED',
  complianceAssertion:null,riskConclusion:null};
}
export function previewDetailedExport(){throw new PreviewError('EXPORT_NOT_AUTHORIZED');}
export function previewAssetIdentifiers(){throw new PreviewError('SENSITIVE_IDENTIFIERS_FORBIDDEN');}
export function configureRetention(){throw new PreviewError('RETENTION_POLICY_NOT_APPROVED');}
