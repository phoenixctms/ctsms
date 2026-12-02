"""List the diagrams that show the given classes (by presentation elements referring to their ids)."""
import re
import sys

import mdxmi

m = mdxmi.Model()
targets = {m.class_id(c): c for c in sys.argv[1:]}
diagram = None
found = {}
for line in m.lines:
    d = re.search(r"<mdElement elementClass='Diagram' xmi:id='[^']+' name='([^']*)'", line)
    if d:
        diagram = d.group(1)
        continue
    r = re.search(r"<elementID xmi:idref='([^']+)'/>", line)
    if r and r.group(1) in targets and diagram:
        found.setdefault(targets[r.group(1)], set()).add(diagram)
for c in sys.argv[1:]:
    print('%-14s %s' % (c, ', '.join(sorted(found.get(c, ['(no diagram)'])))))
