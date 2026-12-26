import fs from 'node:fs';
import crypto from 'node:crypto';
import {readCsv} from './csv.mjs';
import {selections} from '../data/selection.mjs';
const usda = JSON.parse(fs.readFileSync('data/cache/usda.json','utf8'));
const giBySlug = new Map(readCsv('data/raw/peach-gi.csv').map(r=>[r.slug,r]));
const giSources = JSON.parse(fs.readFileSync('data/gi-sources.json','utf8'));
const sourceById = new Map(giSources.map(source=>[source.id,source]));
const additions = JSON.parse(fs.readFileSync('data/gi-additions.json','utf8'));
const additionByFdcId = new Map(additions.map(row=>[row.fdcId,row]));
if(additionByFdcId.size!==additions.length) throw Error('Duplicate GI additions');
let appliedAdditions=0;
let failures=0;
const audit=[], foods=[];
const counts={};
for (const selection of selections) {
  counts[selection.category]=(counts[selection.category]||0)+1;
  const regex=new RegExp(selection.pattern,'i');
  const matches=usda.filter(r=>regex.test(r.description) && ['1003','1004','1005','1008','1079'].every(n=>r.nutrients[n]!==undefined))
    .sort((a,b)=>a.description.length-b.description.length||Number(a.fdc_id)-Number(b.fdc_id));
  if (!matches.length) {console.error('NO MATCH:',selection.nameEn,'::',selection.pattern);failures++;continue;}
  const source=matches[0], n=source.nutrients;
  const giRow=giBySlug.get(selection.giSlug);
  const addition=additionByFdcId.get(Number(source.fdc_id));
  if(addition && giRow) throw Error(`An addition would overwrite an existing GI: ${source.fdc_id}`);
  const giSourceId=giRow?'peach':addition?.sourceId||'';
  const giSource=sourceById.get(giSourceId);
  if(giSourceId && (!giSource || !giSource.commercialReuse)) throw Error(`GI source is not cleared for reuse: ${giSourceId}`);
  if(addition){
    if(addition.reference!=='glucose') throw Error(`Unsupported reference scale: ${source.fdc_id}`);
    appliedAdditions++;
  }
  if (selection.giSlug && (!giRow || !Number.isFinite(Number(giRow.glycemic_index)) || giRow.glycemic_index==='')) {
    console.error('INVALID GI:',selection.giSlug);failures++;continue;
  }
  const round=x=>Math.round(x*100)/100;
  const food={
    id:`usda-${source.fdc_id}`,nameDe:selection.nameDe,nameEn:selection.nameEn,category:selection.category,
    preparation:selection.preparation,portionG:selection.portionG,
    kcal:n['1008'],carbsTotal:n['1005'],carbsAvailable:round(Math.max(0,n['1005']-n['1079'])),
    fiber:n['1079'],protein:n['1003'],fat:n['1004'],
    gi:giRow?Number(giRow.glycemic_index):addition?.gi??null,
    giSourceFood:giRow?.food||addition?.sourceFood||'',
    giSourceNote:giRow?.source_note||addition?.sourceNote||'',
    giSourceUrl:giRow?.page_url||giSource?.url||'',
    giSourceId,giMatchNoteDe:addition?.matchNoteDe||'',giMatchNoteEn:addition?.matchNoteEn||'',
    fdcId:Number(source.fdc_id),sourceDescription:source.description,
    generalInfoDe:'',generalInfoEn:'',diabetesInfoDe:'',diabetesInfoEn:'',
    preparationInfoDe:'',preparationInfoEn:'',practicalTipsDe:'',practicalTipsEn:'',
  };
  foods.push(food);
  audit.push([food.id,food.category,food.nameDe,food.nameEn,source.description,food.portionG,food.gi??'',selection.giSlug,matches.length,giSourceId,addition?.locator||'',addition?.match||''].join('\t'));
}
console.log('Counts:',counts,'Total',selections.length,'Matched',foods.length,'With GI',foods.filter(f=>f.gi!==null).length);
fs.writeFileSync('data/catalog-audit.tsv','id\tcategory\tname_de\tname_en\tusda_description\tportion_g\tgi\tgi_slug\tmatch_count\tgi_source_id\tgi_locator\tgi_match\n'+audit.join('\n')+'\n');
if (failures) {process.exitCode=1;}
else {
  if(new Set(foods.map(f=>f.id)).size!==foods.length) throw Error('Duplicate USDA food ids');
  if(appliedAdditions!==additions.length) throw Error('Unmatched GI additions');
  fs.mkdirSync('app/src/main/assets',{recursive:true});
  const revision='2026-12-26-'+crypto.createHash('sha256').update(JSON.stringify(foods)).digest('hex').slice(0,12);
  fs.writeFileSync('app/src/main/assets/foods.json',JSON.stringify({revision,nutrientSource:'USDA FoodData Central, SR Legacy, April 2018, CC0 1.0',giSource:'Attributed GI sources: see gi_sources.json; studies and published reference tables',foods},null,2)+'\n');
  fs.writeFileSync('app/src/main/assets/gi_sources.json',JSON.stringify(giSources,null,2)+'\n');
}
