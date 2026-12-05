"""Small helpers to add elements to a MagicDraw 17 project saved as XMI 2.1 (ctsms.xml).

The file is edited as text (line based), so everything not touched stays byte-identical.
New ids follow MagicDraw's pattern _17_0_1_90a0291_<millis>_<random>_<counter>.
"""
import os
import random
import re
import time

ID_PREFIX = '_17_0_1_90a0291_'
# the MagicDraw project of this repository, or CTSMS_MODEL
DEFAULT_MODEL = os.environ.get('CTSMS_MODEL') or os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'mda', 'src', 'main', 'uml', 'ctsms.xml')
ID_ATTR_RE = re.compile(r"xmi:id='([^']+)'")
# attribute values that refer to other elements in this file
REF_ATTRS = ('xmi:idref', 'base_Class', 'base_Property', 'base_Operation', 'base_Element', 'base_Dependency', 'base_Package',
             'base_Association', 'base_Parameter', 'general', 'type', 'association', 'memberEnd', 'client', 'supplier',
             'redefinedProperty', 'raisedException', 'classifier', 'importedElement', 'importedPackage', 'owningAssociation')


class Model:

    def __init__(self, path=None):
        self.path = os.path.normpath(path or DEFAULT_MODEL)
        with open(self.path, encoding='utf-8', newline='') as f:
            self.text = f.read()
        self.newline = '\r\n' if '\r\n' in self.text[:5000] else '\n'
        self.lines = self.text.split(self.newline)
        self.ids = set(ID_ATTR_RE.findall(self.text))
        self.counter = random.randint(20000, 30000)
        self.millis = int(time.time() * 1000)
        self.log = []

    # ---------- ids ----------
    def new_id(self):
        while True:
            self.counter += 1
            self.millis += random.randint(1, 50)
            new = '%s%d_%d_%d' % (ID_PREFIX, self.millis, random.randint(100000, 999999), self.counter)
            if new not in self.ids:
                self.ids.add(new)
                return new

    def renew_ids(self, block_lines):
        """Give every xmi:id in a copied block a new id (references inside the block follow)."""
        text = '\n'.join(block_lines)
        mapping = {}
        for old in ID_ATTR_RE.findall(text):
            mapping[old] = self.new_id()
        for old, new in mapping.items():
            text = text.replace("'" + old + "'", "'" + new + "'")
        return text.split('\n'), mapping

    # ---------- finding ----------
    def find_line(self, pattern, start=0):
        rx = re.compile(pattern)
        for i in range(start, len(self.lines)):
            if rx.search(self.lines[i]):
                return i
        raise KeyError(pattern)

    def find_element(self, xmi_type, name, start=0):
        return self.find_line(r"<packagedElement xmi:type='uml:%s' xmi:id='[^']+' name='%s'[ >]" % (xmi_type, re.escape(name)), start)

    def find_enumeration(self, name):
        """The class with the Enumeration stereotype of that name: an entity can have the same name (e.g. CriterionRestriction)."""
        # the current lines (an enumeration added in this edit counts too)
        enum_ids = set(re.findall(r":Enumeration [^>]*base_Class='([^']+)'", '\n'.join(self.lines)))
        rx = re.compile(r"<packagedElement xmi:type='uml:Class' xmi:id='([^']+)' name='%s'[ >]" % re.escape(name))
        found = [i for i, line in enumerate(self.lines) if rx.search(line) and rx.search(line).group(1) in enum_ids]
        if not found:
            raise KeyError('no enumeration %s' % name)
        if len(found) > 1:
            raise ValueError('enumeration %s exists %d times' % (name, len(found)))
        return found[0]

    def ensure_open(self, start):
        """Expands a self-closing element (<packagedElement .../>) into an opening and a closing line, so members can be
        inserted into it. Returns start."""
        line = self.lines[start]
        if line.rstrip().endswith('/>'):
            tag = re.match(r'\s*<([\w:]+)', line).group(1)
            self.lines[start] = line.rstrip()[:-2].rstrip() + '>'
            self.insert(start + 1, ['\t' * self.indent(line) + '</%s>' % tag])
        return start

    def element_id(self, line_index):
        return ID_ATTR_RE.search(self.lines[line_index]).group(1)

    @staticmethod
    def indent(line):
        return len(line) - len(line.lstrip('\t'))

    def block_end(self, start):
        """Index of the closing line of the element opened at start (same indentation)."""
        line = self.lines[start]
        if line.rstrip().endswith('/>'):
            return start
        ind = self.indent(line)
        tag = re.match(r'\s*<([\w:]+)', line).group(1)
        for i in range(start + 1, len(self.lines)):
            if self.indent(self.lines[i]) == ind and self.lines[i].strip() == '</%s>' % tag:
                return i
        raise ValueError('no end for line %d' % start)

    def children(self, start, tag):
        """(start, end) of the direct children with the given tag."""
        end = self.block_end(start)
        child_indent = self.indent(self.lines[start]) + 1
        result = []
        i = start + 1
        while i < end:
            line = self.lines[i]
            if self.indent(line) == child_indent and line.lstrip().startswith('<' + tag + ' '):
                e = self.block_end(i)
                result.append((i, e))
                i = e + 1
            else:
                i += 1
        return result

    # ---------- editing ----------
    def insert(self, index, new_lines):
        self.lines[index:index] = new_lines

    def add_enum_literal(self, enum_name, literal, value=None):
        start = self.find_enumeration(enum_name)
        attrs = self.children(start, 'ownedAttribute')
        if any("name='%s'" % literal in self.lines[s] for s, _ in attrs):
            self.log.append('exists: %s.%s' % (enum_name, literal))
            return
        s, e = attrs[-1]
        block, _ = self.renew_ids(self.lines[s:e + 1])
        block[0] = re.sub(r"name='[^']*'", "name='%s'" % literal, block[0], count=1)
        has_value = any('<defaultValue' in l for l in block)
        if has_value:
            if value is None:
                raise ValueError('%s needs a value like its other literals' % enum_name)
            block = [re.sub(r"(<defaultValue [^>]*value=')[^']*'", r"\g<1>%s'" % value, l) for l in block]
        elif value is not None:
            raise ValueError('%s literals have no value' % enum_name)
        self.insert(e + 1, block)
        self.log.append('added literal %s.%s%s' % (enum_name, literal, (' = ' + value) if value else ''))

    def class_id(self, name, xmi_type='Class'):
        return self.element_id(self.find_element(xmi_type, name))

    def has_dependency(self, client_id, supplier_id):
        rx = re.compile(r"<supplier xmi:idref='%s'/>" % supplier_id)
        for i, line in enumerate(self.lines):
            if rx.search(line) and i + 1 < len(self.lines) and "<client xmi:idref='%s'/>" % client_id in self.lines[i + 1]:
                return True
        return False

    def add_dependency(self, client_name, supplier_name, supplier_id=None):
        """Dependency client -> supplier. supplier_id: for supplier names that exist twice (take it from another dependency)."""
        client_line = self.find_element('Class', client_name)
        client_id = self.element_id(client_line)
        supplier_id = supplier_id or self.class_id(supplier_name)
        if self.has_dependency(client_id, supplier_id):
            self.log.append('exists: dependency %s -> %s' % (client_name, supplier_name))
            return
        # insert after the last dependency of this client, or after the client itself, in the same package
        last = None
        for i, line in enumerate(self.lines):
            if "<client xmi:idref='%s'/>" % client_id in line:
                last = i
        if last is None:
            dep_end = self.block_end(client_line)
        else:
            dep_end = last + 1  # </packagedElement> of that dependency
        ind = '\t' * self.indent(self.lines[dep_end])
        block = [
            "%s<packagedElement xmi:type='uml:Dependency' xmi:id='%s' visibility='public'>" % (ind, self.new_id()),
            "%s\t<supplier xmi:idref='%s'/>" % (ind, supplier_id),
            "%s\t<client xmi:idref='%s'/>" % (ind, client_id),
            "%s</packagedElement>" % ind,
        ]
        self.insert(dep_end + 1, block)
        self.log.append('added dependency %s -> %s' % (client_name, supplier_name))

    # ---------- checks and saving ----------
    def check(self):
        """Well-formedness (raises), the set of duplicate ids and the set of (attribute, id) references to missing ids.

        The model has duplicate ids of its own (profiles mounted twice): compare the duplicate set before and after an edit.
        """
        import xml.etree.ElementTree as ET
        from collections import Counter
        text = self.newline.join(self.lines)
        ET.fromstring(text.encode('utf-8'))
        ids = ID_ATTR_RE.findall(text)
        dup = set(x for x, n in Counter(ids).items() if n > 1)
        idset = set(ids)
        missing = set()
        for attr in REF_ATTRS:
            # (?<![\w:]) so that type= does not also match xmi:type=
            for value in re.findall(r"(?<![\w:])%s='([^']+)'" % re.escape(attr), text):
                for ref in value.split():
                    if ref.startswith('_') and ref not in idset:
                        missing.add((attr, ref))
        return dup, missing

    def save(self, path=None):
        with open(path or self.path, 'w', encoding='utf-8', newline='') as f:
            f.write(self.newline.join(self.lines))
