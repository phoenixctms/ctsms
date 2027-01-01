#!/usr/bin/env python3
"""Checks the tags and attributes of the views against the tag libraries of the PrimeFaces jars.

Facelets ignores an attribute a component does not know without any message, so an attribute PrimeFaces has renamed or
removed is lost silently. usage: checkviews.py <web/src/main/webapp> <primefaces.jar> <primefaces-extensions.jar>
Exit code 1 when a tag or an attribute is unknown."""
import collections
import pathlib
import re
import sys
import xml.etree.ElementTree as ET
import zipfile

TAG = re.compile(r'<([a-z]+):([A-Za-z]+)((?:\s+[\w:.-]+\s*=\s*(?:"[^"]*"|\'[^\']*\'))*)\s*/?>')
ATTRIBUTE = re.compile(r'([\w:.-]+)\s*=\s*(?:"[^"]*"|\'[^\']*\')')
# attributes of every component or tag that Facelets itself handles
COMMON = {'id', 'rendered', 'binding', 'class'}

# read from the attribute map: by our data table (default order) and by PrimeFaces (label in messages)
OWN = {('dataTable', 'sortOrder'), ('rating', 'label'), ('textEditor', 'label')}


def library(jar):
    """ name of a tag -> names of its attributes """
    tags = {}
    with zipfile.ZipFile(jar) as z:
        for name in z.namelist():
            if name.endswith('.taglib.xml') and name.startswith('META-INF/'):
                root = ET.fromstring(z.read(name))
                for tag in root.iter():
                    if tag.tag.rpartition('}')[2] == 'tag':
                        names = [x for x in tag if x.tag.rpartition('}')[2] == 'tag-name']
                        attributes = {y.text.strip() for x in tag if x.tag.rpartition('}')[2] == 'attribute'
                                for y in x if y.tag.rpartition('}')[2] == 'name'}
                        tags[names[0].text.strip()] = attributes
    return tags


def main():
    webapp = pathlib.Path(sys.argv[1])
    libraries = {'p': library(sys.argv[2]), 'pe': library(sys.argv[3])}
    unknown = collections.defaultdict(set)
    count = collections.Counter()
    for f in sorted(webapp.rglob('*.xhtml')):
        text = re.sub(r'<!--.*?-->', '', f.read_text(encoding='utf-8'), flags=re.S)
        for prefix, tag, attributes in TAG.findall(text):
            if prefix not in libraries:
                continue
            if tag not in libraries[prefix]:
                problems = ['%s:%s' % (prefix, tag)]
            else:
                problems = ['%s:%s %s' % (prefix, tag, a) for a in ATTRIBUTE.findall(attributes)
                        if a not in libraries[prefix][tag] and a not in COMMON and (tag, a) not in OWN and ':' not in a]
            for problem in problems:
                count[problem] += 1
                unknown[problem].add(f.relative_to(webapp).as_posix())
    for problem, n in sorted(count.items()):
        files = sorted(unknown[problem])
        print('%5d in %3d files  %-50s %s' % (n, len(files), problem, files[0]))
    sys.exit(1 if count else 0)


if __name__ == '__main__':
    main()
