#!/usr/bin/env python3
"""Lists what is in use of Hibernate's legacy criteria API (org.hibernate.Criteria, org.hibernate.criterion), which is gone in Hibernate 6.

  tools/legacy-criteria/inventory.py            tables of the classes, methods and constants, with the files of the rare ones
  tools/legacy-criteria/inventory.py --files    the files that still use it

Reads the sources and the templates of the generated code as text, comments are left out. The methods of a criteria are found by the name of the variable (...Criteria, subQuery)
or by the call before (createCriteria(...).add), so their counts are close, not exact.
"""
import os
import re
import sys
from collections import defaultdict

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
DIRS = ["core/src/main/java", "core/src/exec/java", "core/src/test/java", "web/src/main/java", "common/src/main/java", "mda/src/main/config/mycartridges"]
RARE = 6

LEGACY = re.compile(r"org\.hibernate\.(criterion\b|Criteria\b|internal\.CriteriaImpl|loader\.criteria)|\$\{?hibernateUtils\.(criterionPackage|restrictionClass|disjunctionClassName)"
                    r"|\$\{?hibernateUtils\.basePackage\}?\.Criteria\b")
STATIC = re.compile(r"\b(Restrictions|Projections|Order|Subqueries|Property|DetachedCriteria|CriteriaSpecification|MatchMode|Example)\.([A-Za-z_]+)")
TEMPLATE = re.compile(r"\$\{hibernateUtils\.(?:restrictionClass|disjunctionClassName)\}\s*\.(\w+)")
METHODS = ("add addOrder createCriteria createAlias getAlias setProjection setResultTransformer setFirstResult setMaxResults setCacheable setFetchMode setLockMode setFetchSize "
           "setComment setReadOnly setFlushMode setTimeout setCacheMode setCacheRegion list uniqueResult scroll getExecutableCriteria").split()
CALL = re.compile(r"(?:\b\w*[cC]rit(?:e)?ria\w*|\bsubQuery|\b\w+SubQuery|\blastId|\)|\bgetSession\(\))\s*\.(" + "|".join(METHODS) + r")\(")
JOIN = re.compile(r"\.create(?:Criteria|Alias)\(([^;]*?)\)")
TYPES = re.compile(r"StandardBasicTypes\.(\w+)")
INTERNALS = re.compile(r"\b(CriteriaImpl|CriteriaQueryTranslator|CriteriaJoinWalker|CriteriaQuery|AbstractEntityPersister|SessionFactoryImplementor|QueryTranslatorFactory|QueryTranslator"
                       r"|ASTQueryTranslatorFactory|ClassMetadata|SQLQuery|EntityType|ComponentType|AssociationType)\b")


def without_comments(text):
    text = re.sub(r"/\*.*?\*/", " ", text, flags=re.S)
    return re.sub(r"(?m)(^|[^:\"'])//.*$", r"\1", text)


def sources():
    for directory in DIRS:
        for folder, _, names in os.walk(os.path.join(ROOT, directory)):
            for name in sorted(names):
                if name.endswith((".java", ".vsl", ".vm")):
                    path = os.path.join(folder, name)
                    with open(path, encoding="utf-8") as f:
                        yield os.path.relpath(path, ROOT).replace(os.sep, "/"), without_comments(f.read())


def main():
    used = defaultdict(lambda: defaultdict(lambda: defaultdict(int)))  # group -> item -> file -> count
    files = []
    for path, text in sources():
        if not LEGACY.search(text):
            continue
        files.append(path)
        name = path.rsplit("/", 1)[1].rsplit(".", 1)[0]
        for match in STATIC.finditer(text):
            used[match.group(1)][match.group(2)][name] += 1
        for match in TEMPLATE.finditer(text):
            used["Restrictions"][match.group(1)][name] += 1
        for match in CALL.finditer(text):
            used["Criteria, DetachedCriteria"][match.group(1)][name] += 1
        for match in JOIN.finditer(text):
            arguments = match.group(1)
            if "Restrictions." in arguments:
                used["Criteria, DetachedCriteria"]["join with a condition"][name] += 1
        for match in TYPES.finditer(text):
            used["StandardBasicTypes"][match.group(1)][name] += 1
        for match in INTERNALS.finditer(re.sub(r"(?m)^import .*$", "", text)):
            used["internals"][match.group(1)][name] += 1
    if "--files" in sys.argv:
        print("\n".join(files))
        return
    print("%d files" % len(files))
    for group in sorted(used):
        print("\n### %s\n\n| | uses | files | |\n| --- | --- | --- | --- |" % group)
        for item, by_file in sorted(used[group].items(), key=lambda entry: -sum(entry[1].values())):
            names = ", ".join(sorted(by_file)) if len(by_file) <= RARE else ""
            print("| %s | %d | %d | %s |" % (item, sum(by_file.values()), len(by_file), names))


if __name__ == "__main__":
    main()
