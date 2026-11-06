// Synthetic known-value example, never use as real tenant/producer evidence.
import {readFileSync} from 'node:fs';
import {ProvisionalConsumer} from '../session-01-reference/consumer.mjs';
import {previewAggregate,TEST_POLICY} from './governance.mjs';
const fixture=JSON.parse(readFileSync(new URL('../session-01-reference/fixtures/valid.synthetic.json',import.meta.url),'utf8'));
fixture.population.eligibleAssets=12;
fixture.population.affectedAssets=6;
const actor={tenantId:'tenant-a',roles:['mock-importer','mock-leader']};
const service=new ProvisionalConsumer();
service.ingest(JSON.stringify(fixture),actor);
const output=previewAggregate(service,{tenantId:'tenant-a',actor,nowUtc:'2026-04-03T00:00:00Z',
 thresholdSeconds:172800,policy:TEST_POLICY});
console.log(JSON.stringify(output,null,2));
