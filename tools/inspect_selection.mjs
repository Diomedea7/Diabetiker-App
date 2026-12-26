import fs from 'node:fs';
import {selections} from '../data/selection.mjs';
const usda=JSON.parse(fs.readFileSync('data/cache/usda.json','utf8'));
for (const s of selections) {
 const regex=new RegExp(s.pattern,'i');
 const exact=usda.filter(r=>regex.test(r.description));
 if(exact.some(r=>['1003','1004','1005','1008','1079'].every(n=>r.nutrients[n]!==undefined)))continue;
 const prefix=s.pattern.replace(/^\^/,'').split(',').slice(0,2).join(',');
 const simple=prefix.replace(/[.*$]/g,'').trim();
 const candidates=exact.length?exact:usda.filter(r=>r.description.toLowerCase().startsWith(simple.toLowerCase()));
 console.log('\n'+s.nameEn+' ['+s.pattern+']');
 console.log(candidates.slice(0,20).map(f=>`${f.fdc_id}\t${f.description}\t${['1003','1004','1005','1008','1079'].filter(n=>f.nutrients[n]===undefined).join(',')}`).join('\n'));
}
