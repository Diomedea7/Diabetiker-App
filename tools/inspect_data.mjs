import {readCsv, findFile} from './csv.mjs';
const gi = readCsv('data/raw/peach-gi.csv');
console.log('GI rows:', gi.length, '\nHeaders:', Object.keys(gi[0]), '\nExamples:', gi.slice(0, 3));
for (const name of ['food.csv', 'food_nutrient.csv', 'nutrient.csv', 'sr_legacy_food.csv']) {
  const path = findFile('data/raw/usda', name);
  if (path) { const rows = readCsv(path); console.log(name, rows.length, rows.slice(0, 2)); }
}
