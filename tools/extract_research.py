from pathlib import Path
import xml.etree.ElementTree as ET
import json, re, sys
sys.stdout.reconfigure(encoding='utf-8')

def flat(element):
    return re.sub(r'\s+', ' ', ''.join(element.itertext())).strip()

for path in Path('data/raw/research').glob('*bioc.xml'):
    root = ET.parse(path).getroot()
    tables=[]
    metadata={}
    title=''
    passages=[]
    references=[]
    for passage in root.findall('.//passage'):
        infons = {x.attrib.get('key'):x.text for x in passage.findall('infon')}
        if infons.get('type')=='front':
            metadata={k:v for k,v in infons.items() if k!='xml'}
            title=passage.findtext('text') or ''
        if infons.get('section_type') not in ('TABLE','REF'):
            passages.append(passage.findtext('text') or '')
        if infons.get('section_type')=='REF':
            references.append({'id':infons.get('id'), 'text':passage.findtext('text'),'metadata':infons})
        if infons.get('type')=='table' and infons.get('xml'):
            xml=ET.fromstring(infons['xml'])
            rows=[]
            for row in xml.findall('.//tr'):
                cells=row.findall('td')
                if cells: rows.append([flat(cell) for cell in cells])
            headers=[[flat(cell) for cell in row.findall('th')] for row in xml.findall('.//tr') if row.findall('th')]
            tables.append({'id':infons.get('id'),'rows':rows,'headers':headers})
    out={'metadata':metadata,'title':title,'tables':tables,'references':references,'passages':passages}
    destination=Path(f'data/cache/{path.stem}.json')
    destination.write_text(json.dumps(out,ensure_ascii=False,indent=2),encoding='utf8')
    print(path.name,[(table['id'],len(table['rows'])) for table in tables])
    if '--henry-rows' in sys.argv and path.name.startswith('henry'):
        rows=tables[0]['rows']
        terms=r'fruit|juice|milk|yog|bean|carrot|broccoli|cabbage|cauliflower|millet|waffle|bread|tortilla|potato|grape|berry|fig|mandarin|litch|melon|coconut water|tofu|almond|pea[nuts]'
        for row in rows:
            if len(row)>4 and re.search(terms,row[3],re.I) and not re.search(r'rice|cake|fried|porridge|roti|chapati|cookie|biscuits|bun|pancake|plus|\+|noodle|breaded|with|roll|mix|and',row[3],re.I):
                print(' | '.join(row))
