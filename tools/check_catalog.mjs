import fs from 'node:fs';
import assert from 'node:assert/strict';
const root=JSON.parse(fs.readFileSync('app/src/main/assets/foods.json','utf8'));
const foods=root.foods;
const sourceMap=new Map(JSON.parse(fs.readFileSync('app/src/main/assets/gi_sources.json','utf8')).map(s=>[s.id,s]));
assert.equal(foods.length,300);
assert.equal(new Set(foods.map(f=>f.id)).size,300);
assert.equal(new Set(foods.map(f=>f.category)).size,12);
for(const food of foods){
 assert.ok(food.nameDe && food.nameEn && food.sourceDescription && food.fdcId);
 for(const field of ['kcal','carbsTotal','carbsAvailable','fiber','protein','fat']) assert.ok(Number.isFinite(food[field])&&food[field]>=0,`${food.id}: ${field}`);
 assert.ok(Math.abs(food.carbsAvailable-Math.max(0,food.carbsTotal-food.fiber))<0.011,food.id);
 assert.ok(food.portionG>0 && food.portionG<=1000,food.id);
 if(food.gi!==null){
   assert.ok(Number.isFinite(food.gi)&&food.gi>=0 && food.gi<=150,food.id);
   assert.ok(food.giSourceFood && food.giSourceNote && food.giSourceUrl.startsWith('https://'),food.id);
   assert.ok(sourceMap.get(food.giSourceId)?.commercialReuse,food.id);
   if(food.category==='grains') assert.notEqual(food.preparation,'raw',food.id);
 }
}
const apple=foods.find(f=>f.fdcId===171688);
assert.equal(apple.kcal,52);
assert.equal(apple.carbsTotal,13.81);
assert.equal(apple.fiber,2.4);
assert.equal(apple.carbsAvailable,11.41);
assert.equal(apple.gi,36);
const rawPotato=foods.find(f=>f.nameEn==='Potato, raw');
assert.equal(rawPotato.gi,null);
assert.ok(foods.filter(f=>f.preparation==='prepared').length>=60);
console.log(`PASS: ${foods.length} unique foods, 12 categories, ${foods.filter(f=>f.gi!==null).length} attributed GI references; nutrition and portion checks passed.`);
