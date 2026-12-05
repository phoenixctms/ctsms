"""checkpart.py <lang> <partNN> : validate work/<lang>/<partNN>.out against <partNN>.txt; prints problems, exit 1 if any."""
import os, re, sys
from common import *
from collect import check, dec, fix_ws

sys.stdout.reconfigure(encoding='utf-8')
lang, part = sys.argv[1], sys.argv[2]
wd = work_dir(lang)
blocks = {}
order = []
for block in open(os.path.join(wd, part + '.txt'), encoding='utf-8').read().split('\n\n'):
    m = re.match(r'#(\d+) \[([^|]+)\|([^\]]+)\]', block)
    if m:
        f = {}
        for line in block.split('\n')[1:]:
            if line[:4] in ('EN: ', 'DE: ') or line.startswith('CUR: '):
                a, b = line.split(': ', 1)
                f[a] = dec(b)
        blocks[m.group(1)] = (m.group(3), f, ' MF' in block.split('\n')[0])
        order.append(m.group(1))
outp = os.path.join(wd, part + '.out')
if not os.path.exists(outp):
    print('no output file', outp); sys.exit(1)
res = {}
problems = []
for n, line in enumerate(open(outp, encoding='utf-8').read().split('\n'), 1):
    line = line.rstrip('\r')
    if not line.strip():
        continue
    m = re.match(r'#(\d+)(?: (.*))?$', line)
    if not m or m.group(1) not in blocks:
        problems.append('line %d is not "#<id> <translation>" for an id of this part: %s' % (n, line[:80]))
        continue
    if m.group(1) in res:
        problems.append('#%s appears twice' % m.group(1))
    res[m.group(1)] = (m.group(2) or '').rstrip()
for iid in order:
    k, f, mf = blocks[iid]
    if iid not in res:
        problems.append('#%s missing' % iid); continue
    tr = res[iid]
    if tr == '=':
        if 'CUR' not in f:
            problems.append('#%s: "=" but there is no CUR' % iid); continue
        tr = f['CUR']
    else:
        tr = fix_ws(f['EN'], dec(tr))
    e = check(f['EN'], tr, mf)
    if e:
        problems.append('#%s [%s]: %s' % (iid, k, '; '.join(e)))
for p in problems:
    print(p)
print('%s %s: %d items, %d problems' % (lang, part, len(order), len(problems)))
sys.exit(1 if problems else 0)
