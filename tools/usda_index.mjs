import fs from 'node:fs';
import {readCsv, findFile} from './csv.mjs';
fs.mkdirSync('data/cache', {recursive:true});
const foods = readCsv(findFile('data/raw/usda','food.csv'));
const required = new Set(['1003','1004','1005','1008','1079']);
const nutrients = new Map();
for (const row of readCsv(findFile('data/raw/usda','food_nutrient.csv'))) {
  if (!required.has(row.nutrient_id)) continue;
  if (!nutrients.has(row.fdc_id)) nutrients.set(row.fdc_id, {});
  nutrients.get(row.fdc_id)[row.nutrient_id] = Number(row.amount);
}
const index = foods.map(f => ({...f,nutrients:nutrients.get(f.fdc_id)||{}}));
fs.writeFileSync('data/cache/usda.json', JSON.stringify(index));
fs.writeFileSync('data/usda-index.tsv', index.map(f=>`${f.fdc_id}\t${f.description}`).join('\n'));
console.log(`Indexed ${index.length} foods with energy, carbohydrate, fiber, protein and fat.`);
const gi = readCsv('data/raw/peach-gi.csv');
fs.writeFileSync('data/gi-index.tsv', gi.map(r=>`${r.slug}\t${r.food}\t${r.glycemic_index}`).join('\n'));
