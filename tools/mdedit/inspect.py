"""Print the structure of a model class: attributes, operations, dependencies, associations, stereotypes."""
import re
import sys

import mdxmi

m = mdxmi.Model()
names = {}
for line in m.lines:
    mm = re.search(r"xmi:id='([^']+)' name='([^']*)'", line)
    if mm:
        names[mm.group(1)] = mm.group(2)


def name_of(i):
    return names.get(i, i)


for cls in sys.argv[1:]:
    start = m.find_element('Class', cls)
    cid = m.element_id(start)
    print('== %s %s (line %d)' % (cls, cid, start + 1))
    for s, e in m.children(start, 'ownedAttribute'):
        line = m.lines[s]
        t = re.search(r"(?<![\w:])type='([^']+)'", line)
        assoc = re.search(r"association='([^']+)'", line)
        href = None
        for l in m.lines[s:e + 1]:
            h = re.search(r"referentPath='([^']+)'", l)
            if h:
                href = h.group(1)
                break
        low = [re.search(r"value='([^']*)'", l) for l in m.lines[s:e + 1] if 'lowerValue' in l]
        print('  attr %-28s type=%-28s %s lower=%s' % (re.search(r"name='([^']*)'", line).group(1),
                                                  name_of(t.group(1)) if t else href, ('assoc=' + assoc.group(1)) if assoc else '',
                                                  low[0].group(1) if low and low[0] else ('default' if not low else '0')))
    for s, e in m.children(start, 'ownedOperation'):
        print('  op   %s (lines %d-%d)' % (re.search(r"name='([^']*)'", m.lines[s]).group(1), s + 1, e + 1))
    deps = []
    for i, line in enumerate(m.lines):
        if "<client xmi:idref='%s'/>" % cid in line:
            deps.append(name_of(re.search(r"idref='([^']+)'", m.lines[i - 1]).group(1)))
    print('  depends on: ' + ', '.join(deps))
    st = [re.match(r'\s*<([\w:]+)', l).group(1) + ' ' + l.strip()[:160] for l in m.lines if "base_Class='%s'" % cid in l]
    print('  stereotypes: ' + ' | '.join(st))
