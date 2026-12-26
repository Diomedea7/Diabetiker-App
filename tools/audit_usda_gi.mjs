import fs from 'node:fs';
import path from 'node:path';
import {readCsv} from './csv.mjs';
const folder=process.argv[2]||'_sources/FoodData_Central_csv_2026-10-29';
const pattern=/glyc(?:ae|e)mic|glyk(?:ä|ae)m/i;
const tables={};
for(const name of ['nutrient.csv','food_attribute_type.csv','food_component.csv','lab_method.csv']){
 const rows=readCsv(path.join(folder,name));
 const matches=rows.filter(row=>pattern.test(Object.values(row).join(' ')));
 tables[name]={rows:rows.length,columns:Object.keys(rows[0]),giLabelMatches:matches.length,matches};
}
if(tables['nutrient.csv'].giLabelMatches!==0)throw Error('Possible GI nutrient found: inspect before continuing.');
const result={checked:'2026-12-26',dataset:path.normalize(folder),tables,
 conclusionDe:'In diesem Download ist kein GI-/GL-Nährstoff definiert. food_nutrient.csv verweist mit nutrient_id auf nutrient.csv; damit liefert die Nährwerttabelle keinen numerischen GI. Bezeichnungen wie low glycemic in food.csv sind Produktnamen und kein GI-Datenfeld. Der GI lässt sich nicht aus kcal, Kohlenhydraten, Eiweiß und Fett verlässlich berechnen.',
 note:'This audit reads the nutrient/component dictionaries and attribute types. It does not interpret marketing descriptions as measured values, or assume zero for missing GI.'};
fs.writeFileSync('data/usda-gi-audit.json',JSON.stringify(result,null,2)+'\n');
console.log(`USDA audit: ${tables['nutrient.csv'].rows} nutrient definitions; 0 GI labels. No numerical GI field in the downloaded nutrient schema.`);
