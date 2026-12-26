from pathlib import Path
import xml.etree.ElementTree as ET
import re
import sys
sys.stdout.reconfigure(encoding='utf-8')

folder = Path('data/raw/research')
for path in folder.glob('*bioc.xml'):
    root = ET.parse(path).getroot()
    print('\nFILE', path.name)
    for passage in root.findall('.//passage'):
        text = passage.findtext('text') or ''
        kind = {x.attrib.get('key'): x.text for x in passage.findall('infon')}
        if any(s in str(kind).lower() for s in ['table', 'licen', 'title']):
            print({k:(str(v)[:200] if len(str(v))<1000 else f'[length={len(str(v))}]') for k,v in kind.items()}, text[:300])
    text = '\n'.join(root.itertext())
    for term in ['Grapefruit', 'Milk', 'Soybean', 'lychee', 'Millet', 'pineapple juice', 'creativecommons']:
        matches = list(re.finditer(re.escape(term), text, flags=re.I))
        print('\nTERM', term, 'matches',len(matches))
        for match in matches[:5]: print(text[max(0,match.start()-120):match.start()+400].replace('\n',' '))
    Path('data/cache').mkdir(exist_ok=True,parents=True)
    Path(f'data/cache/{path.stem}.txt').write_text(text, encoding='utf8')
