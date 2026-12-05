"""Dump the shapes and paths of a diagram: diagdump.py "<diagram name>" [--raw <shape element name>]"""
import re
import sys

import mdxmi

m = mdxmi.Model()
names = {}
for line in m.lines:
    mm = re.search(r"xmi:id='([^']+)' name='([^']*)'", line)
    if mm:
        names[mm.group(1)] = mm.group(2)

dname = sys.argv[1]
start = m.find_line(r"<mdElement elementClass='Diagram' xmi:id='[^']+' name='%s'" % re.escape(dname))
end = m.block_end(start)
print('diagram %r lines %d-%d: %s' % (dname, start + 1, end + 1, m.lines[start].strip()[:200]))
raw = sys.argv[3] if len(sys.argv) > 3 and sys.argv[2] == '--raw' else None
i = start + 1
while i < end:
    line = m.lines[i]
    mm = re.match(r"\s*<mdElement elementClass='(\w+)' xmi:id='([^']+)'", line)
    if mm:
        e = m.block_end(i)
        block = m.lines[i:e + 1]
        eid = [re.search(r"<elementID xmi:idref='([^']+)'", l) for l in block[:3]]
        eid = [x.group(1) for x in eid if x]
        geo = [re.search(r"<geometry>([^<]*)</geometry>", l) for l in block]
        geo = [g.group(1) for g in geo if g]
        ends = re.findall(r"<link(?:First|Second)EndID xmi:idref='([^']+)'", '\n'.join(block))
        label = names.get(eid[0], eid[0]) if eid else ''
        if mm.group(1) in ('Class', 'Association', 'Dependency', 'Generalization', 'Package', 'Note', 'TextBox'):
            print('%6d %-12s %-34s shape=%s geo=%s %s' % (i + 1, mm.group(1), label[:34], mm.group(2)[-12:], geo[0] if geo else '',
                                                        ('ends=' + ','.join(x[-12:] for x in ends)) if ends else ''))
        if raw and label == raw:
            print('\n'.join(block))
        if mm.group(1) in ('Class', 'Association', 'Dependency', 'Generalization'):
            i = e + 1
            continue
    i += 1
