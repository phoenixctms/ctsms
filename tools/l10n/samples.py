"""samples.py <lang> <n> [seed]: random changed keys, EN / old (HEAD) / new."""
import os, random, subprocess, sys
from common import *
from props import parse_text

sys.stdout.reconfigure(encoding='utf-8')
lang, n = sys.argv[1], int(sys.argv[2])
random.seed(int(sys.argv[3]) if len(sys.argv) > 3 else 7)
rows = []
for st in families():
    _, B = load(st)
    if not B:
        continue
    _, NEW = load(st, lang)
    try:
        old = subprocess.check_output(['git', 'show', 'HEAD:' + st.replace('\\', '/') + '_' + lang + '.properties'], cwd=REPO, stderr=subprocess.DEVNULL).decode('utf-8')
        _, OLD = parse_text(old)
    except subprocess.CalledProcessError:
        OLD = {}
    for k, en in B.items():
        if NEW.get(k) != OLD.get(k) and len(en) < 140:
            rows.append((short(st), k, en, OLD.get(k, '<missing>'), NEW.get(k)))
print(len(rows), 'changed (short values)')
for r in random.sample(rows, min(n, len(rows))):
    print('%s|%s\n  EN : %s\n  old: %s\n  new: %s' % r)
