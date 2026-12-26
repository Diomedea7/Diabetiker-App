import fs from 'node:fs';
import assert from 'node:assert/strict';
const additions=JSON.parse(fs.readFileSync('data/gi-additions.json','utf8'));
const sources=JSON.parse(fs.readFileSync('data/gi-sources.json','utf8'));
const foods=JSON.parse(fs.readFileSync('app/src/main/assets/foods.json','utf8')).foods;
const load=name=>JSON.parse(fs.readFileSync(`data/cache/${name}-bioc.json`,'utf8'));
const papers={henry2021:load('henry-2021'),camps2021:load('pasta-2021-alt'),chen2011:load('fruits-2011'),visuthranukul2022:load('juices-2022')};
const evidence=[];
for(const addition of additions){
 const paper=papers[addition.sourceId];
 const source=sources.find(s=>s.id===addition.sourceId);
 assert.ok(source?.commercialReuse);
 assert.match(paper.metadata.license,/Creative Commons Attribution/);
 assert.doesNotMatch(paper.metadata.license,/NonCommercial|non-commercial|by-nc/i);
 let table,row,value;
 if(addition.sourceId==='henry2021'){
  table=paper.tables.find(t=>t.id==='Tab1');
  const index=addition.locator.match(/row (\d+)/)[1];
  row=table.rows.find(r=>r[0]===index);
  assert.ok(row,'Missing Henry table row');
  assert.match(row[9],/^Glucose\//i);
  assert.match(row[8],/Healthy participants/i);
  value=Number(row[4]);
 }else if(addition.sourceId==='camps2021'){
  table=paper.tables.find(t=>t.id.endsWith('t004'));
  row=table.rows.find(r=>r[0]==='Wholegrain Spaghetti');
  assert.match(table.headers[0][1],/GI \(Mean/);
  value=parseFloat(row[1]);
 }else if(addition.sourceId==='chen2011'){
  table=paper.tables.find(t=>t.id==='T3');
  row=table.rows.find(r=>r[0]==='Lychees');
  assert.match(table.headers[0][1],/Healthy subjects \(n = 20\)/);
  value=parseFloat(row[1]);
  assert.equal(source.license,'CC BY (version unspecified)');
  assert.match(paper.metadata.license,/unrestricted use/);
 }else{
  table=paper.tables.find(t=>t.id==='Tab2');
  row=table.rows.find(r=>r[0]==='Florida orange juice');
  value=parseFloat(row[1]);
 }
 assert.equal(addition.gi,value,addition.locator);
 const food=foods.find(f=>f.fdcId===addition.fdcId);
 assert.equal(food.gi,value);
 assert.equal(food.giSourceId,source.id);
 assert.ok(food.giMatchNoteDe&&food.giMatchNoteEn);
 assert.equal(addition.reference,'glucose');
 evidence.push({fdcId:addition.fdcId,nameDe:food.nameDe,gi:value,sourceId:source.id,doi:paper.metadata['article-id_doi'],locator:addition.locator,
  sourceRow:row,sourceHeaders:table.headers,license:source.license,licenseNotice:paper.metadata.license,match:addition.match,limitationDe:addition.matchNoteDe});
}
assert.equal(evidence.length,7);
assert.equal(foods.filter(f=>f.giSourceId==='peach').length,74);
assert.equal(foods.filter(f=>f.gi!==null).length,81);
for(const id of [169756,169703,169702,170026])assert.equal(foods.find(f=>f.fdcId===id).gi,null);
fs.writeFileSync('data/gi-evidence.json',JSON.stringify({checked:'2026-12-26',added:evidence},null,2)+'\n');
console.log('PASS: 7 additions match published table rows and licence notices; 74 existing references retained; raw/dry variants remain unassigned.');
