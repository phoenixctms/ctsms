"""Semantic report of model members: type, multiplicity and association ends of attributes, parameter types of operations.

usage: py report.py Department.modifiedUser Job.findPending() ...

A structural check (mdxmi.Model.check) only proves that ids resolve; run this after every edit to see that types,
multiplicities and association ends are what was intended.
"""
import re
import sys

import mdxmi
import mdcopy  # noqa: F401 (find_attr, find_op)

m = mdxmi.Model()
names = {}
for line in m.lines:
    mm = re.search(r"xmi:id='([^']+)' name='([^']*)'", line)
    if mm:
        names[mm.group(1)] = mm.group(2)


def _type_of(lines):
    t = re.search(r"(?<![\w:])type='([^']+)'", lines[0])
    if t:
        return names.get(t.group(1), t.group(1))
    path = [re.search(r"referentPath='([^']+)'", l) for l in lines]
    path = [p.group(1) for p in path if p]
    return path[0] if path else '?'


def describe_attr(cls, attr):
    s, e = m.find_attr(cls, attr)
    head = m.lines[s]
    block = '\n'.join(m.lines[s:e + 1])
    lower = re.search(r"<lowerValue [^>]*?(?:value='([^']*)')?/>", block)
    upper = re.search(r"<upperValue [^>]*value='([^']*)'", block)
    result = '%s.%s : %s [%s..%s]' % (cls, attr, _type_of(m.lines[s:e + 1]), (lower.group(1) or '0') if lower else '?',
                                      upper.group(1) if upper else '?')
    assoc = re.search(r"association='([^']+)'", head)
    if assoc:
        a = m.find_line(r"<packagedElement xmi:type='uml:Association' xmi:id='%s'" % assoc.group(1))
        ae = m.block_end(a)
        ends = [l for l in m.lines[a:ae + 1] if '<ownedEnd ' in l]
        members = re.findall(r"memberEnd xmi:idref='([^']+)'", '\n'.join(m.lines[a:ae + 1]))
        own_id = re.search(r"xmi:id='([^']+)'", head).group(1)
        if not ends:
            result += '  | two-way association'
        else:
            other = re.search(r"(?<![\w:])type='([^']+)'", ends[0]).group(1)
            result += '  | one-way, other end owned by the association, type %s; memberEnds ok: %s' % (
                names.get(other, other), own_id in members and len(members) == 2)
    return result


def describe_op(cls, op):
    out = []
    start = m.find_element('Class', cls)
    for s, e in m.children(start, 'ownedOperation'):
        if " name='%s'" % op not in m.lines[s]:
            continue
        parts = []
        for ps, pe in m.children(s, 'ownedParameter'):
            pname = re.search(r" name='([^']*)'", m.lines[ps]).group(1)
            many = "value='*'" in '\n'.join(m.lines[ps:pe + 1])
            parts.append('%s:%s%s' % (pname, _type_of(m.lines[ps:pe + 1]), '[*]' if many else ''))
        out.append('%s.%s(%s)' % (cls, op, ', '.join(parts)))
    return '\n'.join(out) or '%s.%s(): not found' % (cls, op)


for arg in sys.argv[1:]:
    cls, member = arg.split('.', 1)
    print(describe_op(cls, member[:-2]) if member.endswith('()') else describe_attr(cls, member))
