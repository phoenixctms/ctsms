"""extract.py <lang> [budget_chars]
Writes work/<lang>/partNN.txt (bundle items) and work/<lang>/items.json (id -> (stem, key)).
Items whose English has no letters are copied verbatim (not extracted).
The files of an earlier extraction are moved to work/<lang>/previous: the ids count the current texts, so an old result
belongs to another text after a key was added."""
import json, os, re, shutil, sys
from common import *

lang = sys.argv[1]
budget = int(sys.argv[2]) if len(sys.argv) > 2 else 45000
flt_en = re.compile(sys.argv[3], re.I) if len(sys.argv) > 3 else None
flt_cur = re.compile(sys.argv[4], re.I) if len(sys.argv) > 4 else None
prefix = sys.argv[5] if len(sys.argv) > 5 else 'part'
wd = work_dir(lang)
os.makedirs(wd, exist_ok=True)


def enc(v):
    return v.replace('\r', '').replace('\n', '\\n')


items = {}
parts = []
cur_part = []
size = 0
iid = 0
for st in families():
    order, B = load(st)
    if not B or st in TEMPLATE_BUNDLES:
        continue  # template bundles: build.py names the language's own templates
    _, DE = load(st, 'de')
    _, CUR = load(st, lang)
    fam_items = []
    for k in order:
        en = B[k]
        if not is_text(k, en):
            continue  # nothing to translate, or data that keeps the English value
        iid += 1
        if flt_en and not (flt_en.search(en) or (flt_cur and flt_cur.search(CUR.get(k, '')))):
            continue
        mf = is_msgformat(en) or "''" in en
        block = '#%d [%s|%s]%s\nEN: %s\n' % (iid, short(st), k, ' MF' if mf else '', enc(en))
        de = DE.get(k)
        if de is not None and lang != 'de':
            block += 'DE: %s\n' % enc(de)
        c = CUR.get(k)
        if c is not None and c.strip():
            block += 'CUR: %s\n' % enc(c)
        items[iid] = [st, k]
        fam_items.append(block)
    for block in fam_items:
        if size + len(block) > budget and cur_part:
            parts.append(cur_part)
            cur_part = []
            size = 0
        cur_part.append(block)
        size += len(block)
if cur_part:
    parts.append(cur_part)
old = r'(%s\d+\.(txt|out)%s)$' % (re.escape(prefix), '' if flt_en else r'|fix\d+\.(txt|out)|result\.json|errors\.txt')
old = [f for f in os.listdir(wd) if re.match(old, f)]
if old:
    previous = os.path.join(wd, 'previous')
    shutil.rmtree(previous, ignore_errors=True)
    os.makedirs(previous)
    for f in old:
        shutil.move(os.path.join(wd, f), os.path.join(previous, f))
for i, p in enumerate(parts, 1):
    with open(os.path.join(wd, prefix + '%02d.txt' % i), 'w', encoding='utf-8', newline='\n') as f:
        f.write('\n'.join(p))
if not flt_en:
    json.dump(items, open(os.path.join(wd, 'items.json'), 'w'))
print(lang, len(items), 'items', len(parts), 'parts', [sum(len(b) for b in p) for p in parts])
