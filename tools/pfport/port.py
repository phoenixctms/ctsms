#!/usr/bin/env python3
"""Ports the web module from PrimeFaces 3.3.1 on javax to PrimeFaces 17 on Jakarta Faces 4, in place.

usage: port.py [--check] [root of the source tree]
Run it again after every merge from master: every rule only matches the old form, so a ported tree is not changed.
--check changes nothing and ends with exit code 1 when a rule would still change something.
The rules are in rules_java.py, rules_views.py and rules_web.py; README.md says what was done by hand."""
import collections
import pathlib
import sys

import rules_java
import rules_texts
import rules_views
import rules_web


class Report:
    """ counts what each rule changed """

    def __init__(self):
        self.count = collections.Counter()
        self.files = collections.defaultdict(set)
        self.file = None

    def add(self, rule, n=1):
        if n:
            self.count[rule] += n
            self.files[rule].add(self.file)

    def print(self):
        for rule in sorted(self.count):
            print('%6d in %4d files  %s' % (self.count[rule], len(self.files[rule]), rule))


def read(path):
    return path.read_bytes().decode('utf-8')


def main():
    args = [a for a in sys.argv[1:] if a != '--check']
    check = '--check' in sys.argv
    root = pathlib.Path(args[0]) if args else pathlib.Path(__file__).resolve().parents[2]
    web = root / 'web' / 'src'
    report = Report()
    changed = []
    for folder, pattern, rules in ((web / 'main/java', '*.java', rules_java), (web / 'test/java', '*.java', rules_java),
            (web / 'main/webapp', '*', rules_views), (web / 'main/webapp', '*', rules_web),
            (web / 'main/resources', '*.properties', rules_texts)):
        for path in sorted(folder.rglob(pattern)):
            name = path.relative_to(folder).as_posix()
            if not path.is_file() or not rules.wanted(name):
                continue
            report.file = path.relative_to(root).as_posix()
            # the files have line ends of both kinds; the rules see and write \n only, the kind of the file is kept
            old = read(path)
            crlf = old.count('\r\n') * 2 > old.count('\n')
            text = old.replace('\r\n', '\n')
            new = rules.port(name, text, report)
            if new != text:
                changed.append(report.file)
                if not check:
                    path.write_bytes((new.replace('\n', '\r\n') if crlf else new).encode('utf-8'))
    report.print()
    print('%d files %s' % (len(changed), 'would change' if check else 'changed'))
    if check and changed:
        print('\n'.join(changed))
        sys.exit(1)


if __name__ == '__main__':
    main()
