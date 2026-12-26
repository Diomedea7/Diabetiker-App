import fs from 'node:fs';
for (const file of ['usda-downloads.html', 'peach-gi.html']) {
  const html = fs.readFileSync(`data/raw/${file}`, 'utf8');
  const links = [...html.matchAll(/href=["']([^"']+)["']/g)].map(m => m[1]);
  console.log(file, links.filter(x => /csv|legacy|license|source|method|download/i.test(x)).slice(0, 40));
  if (file.startsWith('peach')) {
    const i = html.indexOf('Where these numbers');
    console.log(html.slice(i, i + 6500).replace(/<[^>]*>/g, ' ').replace(/\s+/g, ' '));
  }
}
