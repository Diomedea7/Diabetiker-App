import fs from 'node:fs';

export function readCsv(file) {
  const text = fs.readFileSync(file, 'utf8').replace(/^\uFEFF/, '');
  const rows = [];
  let row = [], value = '', quoted = false;
  for (let i = 0; i < text.length; i++) {
    const c = text[i];
    if (c === '"') {
      if (quoted && text[i + 1] === '"') { value += '"'; i++; }
      else quoted = !quoted;
    } else if (c === ',' && !quoted) { row.push(value); value = ''; }
    else if (c === '\n' && !quoted) { row.push(value.replace(/\r$/, '')); rows.push(row); row = []; value = ''; }
    else value += c;
  }
  if (row.length || value) { row.push(value.replace(/\r$/, '')); rows.push(row); }
  const keys = rows.shift();
  return rows.filter(r => r.some(Boolean)).map(r => Object.fromEntries(keys.map((k, i) => [k, r[i] ?? ''])));
}

export function findFile(root, name) {
  for (const entry of fs.readdirSync(root, { withFileTypes: true })) {
    if (entry.name === name && entry.isFile()) return `${root}/${name}`;
    if (entry.isDirectory()) { const nested = findFile(`${root}/${entry.name}`, name); if (nested) return nested; }
  }
}
