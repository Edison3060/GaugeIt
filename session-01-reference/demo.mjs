import {readFileSync} from 'node:fs';
import {ProvisionalConsumer} from './consumer.mjs';
const fixture = readFileSync(new URL('./fixtures/valid.synthetic.json', import.meta.url), 'utf8');
const service = new ProvisionalConsumer();
const actor = {tenantId:'tenant-a',roles:['mock-importer','mock-leader']};
service.ingest(fixture,actor);
console.log(JSON.stringify(service.report('tenant-a',actor,'2026-04-03T00:00:00Z',172800),null,2));
