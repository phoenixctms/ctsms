#!/usr/bin/env python3
"""Coverage of the DAO finders from the JaCoCo report of the finder tests.

coverage.py                 the classes with a covered finder, and those of the queries (CriteriaUtil, QueryUtil, the parser)
coverage.py ProbandDaoImpl  the lines of a class with branches that were not taken
"""
import os
import re
import sys
import xml.etree.ElementTree as ET

CORE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "core")
REPORT = os.path.join(CORE, "target", "finder-coverage", "jacoco.xml")


def counter(elements, kind):
    missed = covered = 0
    for element in elements:
        for c in element.findall("counter"):
            if c.get("type") == kind:
                missed += int(c.get("missed"))
                covered += int(c.get("covered"))
    return covered, missed + covered


def percent(value):
    covered, total = value
    return "%4d/%-4d %5.1f%%" % (covered, total, 100.0 * covered / total) if total else "   0/0         "


def main():
    root = ET.parse(REPORT).getroot()
    if len(sys.argv) > 1:
        source = sys.argv[1] + ".java"
        for file in root.iter("sourcefile"):
            if file.get("name") == source:
                package = next(p for p in root.iter("package") if file in list(p)).get("name")
                with open(os.path.join(CORE, "src", "main", "java", package, source), encoding="utf-8") as f:
                    text = f.read().split("\n")
                for line in file.findall("line"):
                    if int(line.get("mb")) or int(line.get("mi")) and not int(line.get("ci")):
                        nr = int(line.get("nr"))
                        print("%5d  branches %s/%d  %s" % (nr, line.get("cb"), int(line.get("cb")) + int(line.get("mb")), text[nr - 1].strip()))
        return
    print("%-34s %-19s %-19s %s" % ("", "finders", "branches (finders)", "branches (class)"))
    total = [0, 0]
    for cls in sorted(root.iter("class"), key=lambda c: c.get("name")):
        name = cls.get("name").split("/")[-1]
        if re.match(r".*DaoImpl$", name):
            finders = [m for m in cls.findall("method") if re.match(r"handle(Find|Get|Is|Has)[^$]*$", m.get("name"))]
            covered, count = counter(finders, "METHOD")
            total[0] += covered
            total[1] += count
            if covered:
                print("%-34s %s %s %s" % (name, percent((covered, count)), percent(counter(finders, "BRANCH")), percent(counter([cls], "BRANCH"))))
        elif "/query/" in cls.get("name") and "$" not in name:
            print("%-34s %s %s %s" % (name, percent(counter([cls], "METHOD")), " " * 18, percent(counter([cls], "BRANCH"))))
    print("%-34s %s" % ("finders of all DAOs", percent(total)))


main()
