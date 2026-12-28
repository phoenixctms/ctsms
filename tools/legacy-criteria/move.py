#!/usr/bin/env python3
"""Moves DAOs from the criteria API of Hibernate to the one of org.phoenixctms.ctsms.query.criteria.

usage: python move.py <DaoImpl.java> ...

Changes the imports, the fully qualified names, and this.getSession().createCriteria(...) to this.createCriteria(...). What the new package has no
counterpart for is left to the compiler, and printed.
"""
import re
import sys

NEW = 'org.phoenixctms.ctsms.query.criteria.'
HELPERS = ('CategoryCriterion', 'CriteriaUtil', 'L10nOrder', 'SQLProjection', 'SqlOrder', 'SubCriteriaMap')


def move(source):
    source = source.replace('import org.hibernate.Criteria;', 'import ' + NEW + 'Criteria;')
    source = source.replace('import org.hibernate.criterion.', 'import ' + NEW)
    for helper in HELPERS:
        source = re.sub(r'\borg\.phoenixctms\.ctsms\.query\.' + helper + r'\b', NEW + helper, source)
    source = re.sub(r'(this\.)?getSession\(\)\.createCriteria\(', 'this.createCriteria(', source)
    head, body = re.split(r'(?=^public )', source, maxsplit=1, flags=re.M)
    for name, legacy in (('Criteria', 'org.hibernate.Criteria'), ('Criterion', 'org.hibernate.criterion.Criterion')):
        if not re.search(re.escape(legacy) + r'\b', body):
            continue
        qualified = NEW + name
        statement = 'import ' + qualified + ';\n'
        # the package of the DAOs has classes of these names too
        if statement in head or not re.search(r'(?<![\w.])' + name + r'\b', body):
            body = re.sub(re.escape(legacy) + r'\b', name, body)
            if statement not in head:
                head = re.sub(r'(?=^import org\.)', statement, head, count=1, flags=re.M)
        else:
            body = re.sub(re.escape(legacy) + r'\b', qualified, body)
    body = body.replace('org.hibernate.criterion.', NEW)
    head = re.sub(r'(?:^import [^\n]+;\n)+', lambda group: ''.join(sorted(group.group(0).splitlines(True), key=lambda line: line.rstrip(';\n'))), head, flags=re.M)
    return head + body


for path in sys.argv[1:]:
    with open(path, encoding='utf-8', newline='') as f:
        content = f.read()
    newline = '\r\n' if '\r\n' in content else '\n'
    moved = move(content.replace('\r\n', '\n'))
    with open(path, 'w', encoding='utf-8', newline='') as f:
        f.write(moved.replace('\n', newline))
    for number, line in enumerate(moved.splitlines(), 1):
        if re.search(r'getCriteriaQueryTranslator|sqlProjection|sqlGroupProjection|Property\.forName|org\.hibernate\.(internal|loader|transform)|SqlOrder|SQLProjection', line):
            print('%s:%d: %s' % (path, number, line.strip()))
