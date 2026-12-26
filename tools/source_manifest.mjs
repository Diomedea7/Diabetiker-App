import fs from 'node:fs';
import crypto from 'node:crypto';
const sources=[
 {file:'usda-sr-legacy.zip',url:'https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_csv_2018-04.zip',title:'USDA FoodData Central, SR Legacy, April 2018',license:'CC0-1.0',licenseUrl:'https://fdc.nal.usda.gov/api-guide/'},
 {file:'peach-gi.csv',url:'https://pcospeach.app/pcos-glycemic-index/pcos-glycemic-index.csv',title:'Peach PCOS glycemic index table, 2026-10-07',license:'CC-BY-4.0',licenseUrl:'https://pcospeach.app/pcos-glycemic-index/'},
];
const registry=JSON.parse(fs.readFileSync('data/gi-sources.json','utf8'));
for(const source of registry.filter(s=>s.rawFile))sources.push({file:source.rawFile,url:source.url,downloadUrl:source.downloadUrl,title:source.citation,license:source.license,licenseUrl:source.licenseUrl});
for(const source of sources)source.sha256=crypto.createHash('sha256').update(fs.readFileSync(`data/raw/${source.file}`)).digest('hex');
fs.writeFileSync('data/source-manifest.json',JSON.stringify({retrieved:'2026-12-26',sources},null,2)+'\n');
console.log('Saved source URLs, licences and SHA-256 integrity checksums.');
