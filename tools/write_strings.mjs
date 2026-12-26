import fs from 'node:fs';
import assert from 'node:assert/strict';
const strings = JSON.parse(fs.readFileSync('data/ui-strings.json', 'utf8'));
assert.deepEqual(Object.keys(strings.en), Object.keys(strings.de), 'Translation keys differ');
const escape = s => s.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/'/g,"\\'").replace(/\n/g,'\\n');
for (const [dir,language] of [['values','en'],['values-de','de']]) {
 fs.mkdirSync(`app/src/main/res/${dir}`,{recursive:true});
 fs.writeFileSync(`app/src/main/res/${dir}/strings.xml`, `<?xml version="1.0" encoding="utf-8"?>\n<resources>\n${Object.entries(strings[language]).map(([k,v])=>`    <string name="${k}">${escape(v)}</string>`).join('\n')}\n</resources>\n`);
}
console.log(`Wrote ${Object.keys(strings.en).length} strings in English and German.`);
