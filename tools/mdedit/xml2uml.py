"""Convert the MagicDraw 17 project (ctsms.xml) to the Eclipse UML2 XMI file read by AndroMDA (ctsms.uml).

This replaces MagicDraw's "Export > Eclipse UML2 (v2.x) XMI". The parts of ctsms.uml that come from
MagicDraw's own profiles and the AndroMDA profile modules (header, profile applications, the
"UML Standard Profile" and "datatype" packages, the *.profile.uml files) do not change with the model,
so they are taken over from the existing ctsms.uml. The user model (all packages of ctsms.xml) and the
stereotype applications are converted from ctsms.xml.

Usage: py xml2uml.py [ctsms.xml [ctsms.uml [out.uml]]]   (default: the model of this repository, written in place)
"""
import collections
import os
import re
import sys
import xml.etree.ElementTree as ET

XMI = 'http://schema.omg.org/spec/XMI/2.1'
CRLF = chr(13) + chr(10)
LF = chr(10)
X = '{%s}' % XMI
UML_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'mda', 'src', 'main', 'uml')

# xmi:type that EMF leaves out because it is the type of the containing feature
DEFAULT_TYPES = {
    'ownedAttribute': 'uml:Property', 'ownedEnd': 'uml:Property', 'ownedParameter': 'uml:Parameter',
    'ownedOperation': 'uml:Operation', 'ownedComment': 'uml:Comment', 'generalization': 'uml:Generalization',
    'ownedLiteral': 'uml:EnumerationLiteral', 'packageImport': 'uml:PackageImport', 'ownedRule': 'uml:Constraint',
    'interfaceRealization': 'uml:InterfaceRealization',
}
# references written by MagicDraw as child elements, by EMF as an attribute (ids separated by blanks)
REF_CHILDREN = ('memberEnd', 'client', 'supplier', 'annotatedElement', 'raisedException', 'redefinedProperty',
                'subsettedProperty', 'importedElement', 'constrainedElement')
# the top-level packages of ctsms.uml that are not the user model: MagicDraw's own profile and the AndroMDA datatype
# module. They are taken over from the existing ctsms.uml; every other package is the user model and comes from ctsms.xml
# (a package removed there is removed here too).
TEMPLATE_PACKAGES = ('UML Standard Profile', 'datatype')
UML_METAMODEL = 'http://www.omg.org/spec/UML/20090901/uml.xml#'
UML_PRIMITIVES = 'pathmap://UML_LIBRARIES/UMLPrimitiveTypes.library.uml#'
# features holding packageable elements (visibility defaults to public)
PACKAGEABLE = ('packagedElement', 'upperValue', 'lowerValue', 'defaultValue', 'specification')
# elements that are no NamedElement
UNNAMED = ('generalization', 'ownedComment', 'packageImport', 'interfaceRealization')
# MagicDraw profile prefix -> EMF profile prefix
PROFILE_PREFIX = {'andromda_common': 'andromdacommon', 'andromda_persistence': 'andromdapersistence',
                  'andromda_service': 'andromdaservice', 'MagicDraw_Profile': 'MagicDrawProfile',
                  'StandardProfileL2': 'Standard'}
# attribute order of the EMF serialization (feature order of the metaclasses)
ATTR_ORDER = ['xmi:type', 'xmi:id', 'name', 'visibility', 'clientDependency', 'viewpoint', 'isLeaf', 'isStatic', 'isAbstract',
              'type', 'isOrdered', 'isUnique', 'isQuery', 'direction', 'aggregation', 'association', 'isSubstitutable', 'general',
              'body', 'annotatedElement', 'memberEnd', 'supplier', 'client', 'value', 'href']


def local(tag):
    return tag.split('}', 1)[1] if tag.startswith('{') else tag


def esc(v):
    return (v.replace('&', '&amp;').replace('<', '&lt;').replace('"', '&quot;').replace('>', '&gt;')
            .replace('\n', '&#xA;').replace('\r', '&#xD;').replace('\t', '&#x9;'))


class Node:
    __slots__ = ('tag', 'attrs', 'children', 'text', 'keep_order')

    def __init__(self, tag, attrs=None, children=None, text=None, keep_order=False):
        self.tag = tag
        self.attrs = attrs or {}
        self.children = children or []
        self.text = text
        self.keep_order = keep_order

    def write(self, out, indent):
        keys = list(self.attrs)
        if not self.keep_order:
            keys.sort(key=lambda k: (ATTR_ORDER.index(k) if k in ATTR_ORDER else len(ATTR_ORDER), k))
        a = ''.join(' %s="%s"' % (k, esc(self.attrs[k])) for k in keys)
        pad = '  ' * indent
        if self.text is not None:
            out.append('%s<%s%s>%s</%s>' % (pad, self.tag, a, esc(self.text), self.tag))
        elif not self.children:
            out.append('%s<%s%s/>' % (pad, self.tag, a))
        else:
            out.append('%s<%s%s>' % (pad, self.tag, a))
            for c in self.children:
                c.write(out, indent + 1)
            out.append('%s</%s>' % (pad, self.tag))


class Converter:

    def __init__(self, xml_path):
        self.tree = ET.parse(xml_path)
        self.root = self.tree.getroot()
        self.model = [e for e in self.root if local(e.tag) == 'Model'][0]
        self.clients = collections.defaultdict(list)  # client id -> dependency ids
        self.nodes = {}

    def href_id(self, href):
        return href.split('#', 1)[1]

    def convert(self, e):
        tag = local(e.tag)
        attrs = {}
        for k, v in e.attrib.items():
            if k.startswith(X):
                k = 'xmi:' + k[len(X):]
            attrs[k] = v
        if attrs.get('xmi:type') == DEFAULT_TYPES.get(tag):
            del attrs['xmi:type']
        if tag in PACKAGEABLE and attrs.get('visibility') == 'public':
            del attrs['visibility']  # default of packageable elements
        if tag not in UNNAMED and 'name' not in attrs:
            attrs['name'] = ''  # EMF writes the empty name MagicDraw leaves out
        if attrs.get('xmi:type') == 'uml:Model' and 'viewpoint' not in attrs:
            attrs['viewpoint'] = ''
        children = []
        refs = collections.OrderedDict()
        for c in e:
            ctag = local(c.tag)
            if c.tag == X + 'Extension':
                for me in c:
                    if local(me.tag) == 'modelExtension':
                        children.extend(self.convert(x) for x in me)
                continue
            if ctag in REF_CHILDREN and (X + 'idref') in c.attrib:
                refs.setdefault(ctag, []).append(c.attrib[X + 'idref'])
                continue
            if 'href' in c.attrib:
                href = c.attrib['href']
                if ctag == 'type' and href.startswith(UML_METAMODEL):
                    # UML primitive type of MagicDraw's UML Standard Profile
                    children.append(Node('type', {'xmi:type': c.get(X + 'type'), 'href': UML_PRIMITIVES + href[len(UML_METAMODEL):]}))
                elif ctag in ('type', 'general') or ctag in REF_CHILDREN:
                    # element of a profile module (datatype package), part of ctsms.uml as well
                    if ctag in REF_CHILDREN:
                        refs.setdefault(ctag, []).append(self.href_id(href))
                    else:
                        attrs[ctag] = self.href_id(href)
                else:
                    raise ValueError('unsupported reference <%s href="%s"> in %s' % (ctag, href, attrs.get('xmi:id')))
                continue
            children.append(self.convert(c))
        for k, v in refs.items():
            attrs[k] = ' '.join(v)
        if tag == 'generalization' and 'isSubstitutable' not in attrs:
            attrs['isSubstitutable'] = 'true'
        if tag == 'ownedComment' and 'body' not in attrs:
            attrs['body'] = ''
        if attrs.get('xmi:type') == 'uml:Dependency':
            for client in refs.get('client', ()):
                self.clients[client].append(attrs['xmi:id'])
        node = Node(tag, attrs, children)
        if 'xmi:id' in attrs:
            self.nodes[attrs['xmi:id']] = node
        return node

    def finish(self):
        """derived references"""
        for client, deps in self.clients.items():
            self.nodes[client].attrs['clientDependency'] = ' '.join(deps)


def stereotype_application(e, prefixes):
    """<andromda_persistence:Entity xmi:id=.. base_Class=.. tag=../> -> <andromdapersistence:Entity .../>"""
    uri, name = e.tag[1:].split('}', 1)
    md_prefix = prefixes[uri]
    attrs = collections.OrderedDict()
    for k, v in e.attrib.items():
        attrs['xmi:' + k[len(X):] if k.startswith(X) else k] = v
    children = []
    for c in e:  # tagged values given as elements (several values, or written like that by MagicDraw)
        if c.tag == X + 'Extension':
            continue
        if len(c):
            raise ValueError('unsupported tagged value %s of %s' % (c.tag, attrs.get('xmi:id')))
        children.append(Node(local(c.tag), text=c.text or ''))
    return PROFILE_PREFIX.get(md_prefix, md_prefix.replace('_', '')), Node('%s:%s' % (PROFILE_PREFIX.get(md_prefix, md_prefix.replace('_', '')), name),
                                                                          attrs, children, keep_order=True)


def top_level_blocks(lines, start, end, indent):
    """[(first line, last line + 1, xmi:id)] of the elements starting with the given indent in lines[start:end]"""
    blocks = []
    pad = ' ' * indent
    i = start
    while i < end:
        line = lines[i]
        if not line.startswith(pad + '<') or line.startswith(pad + '</'):
            raise ValueError('unexpected line %d: %s' % (i + 1, line[:100]))
        m = re.match(r'\s*<([\w:]+)', line)
        tag = m.group(1)
        id_m = re.search(r' xmi:id="([^"]*)"', line)
        j = i + 1
        if not line.rstrip().endswith('/>'):
            while not lines[j].startswith(pad + '</' + tag + '>'):
                j += 1
            j += 1
        blocks.append((i, j, id_m.group(1) if id_m else None, tag, line))
        i = j
    return blocks


def check_references(lines):
    """every id reference of the written file must point to an element in it"""
    text = '\n'.join(lines)
    ids = set(re.findall(r' xmi:id="([^"]*)"', text))
    missing = collections.Counter()
    features = ('type', 'general', 'association', 'clientDependency') + REF_CHILDREN
    for attr, value in re.findall(r' (%s|base_\w+)="([^"]*)"' % '|'.join(features), text):
        for ref in value.split():
            if ref not in ids:
                missing[(attr, ref)] += 1
    if missing:
        raise ValueError('references to unknown elements: %s' % ', '.join('%s=%s' % k for k in sorted(missing)))


def main(argv):
    xml_path = argv[1] if len(argv) > 1 else os.path.join(UML_DIR, 'ctsms.xml')
    uml_path = argv[2] if len(argv) > 2 else os.path.join(UML_DIR, 'ctsms.uml')
    out_path = argv[3] if len(argv) > 3 else uml_path
    conv = Converter(xml_path)
    nodes = [conv.convert(e) for e in conv.model if local(e.tag) == 'packagedElement' and e.get(X + 'id')]
    conv.finish()

    # stereotype applications of the converted elements
    with open(xml_path, encoding='utf-8') as f:
        head = f.read(20000)
    prefixes = {uri: prefix for prefix, uri in re.findall(r"xmlns:(\w+)='([^']+)'", head)}
    applications = []
    for e in conv.root:
        if not e.tag.startswith('{') or e.tag.startswith(X) or local(e.tag) == 'Model':
            continue
        bases = [v for k, v in e.attrib.items() if k.startswith('base_')]
        if not any(b in conv.nodes for b in bases):
            continue  # applied to MagicDraw's own elements (diagrams, modules)
        applications.append(stereotype_application(e, prefixes))

    with open(uml_path, encoding='utf-8', newline='') as f:
        template = f.read()
    nl = CRLF if CRLF in template[:1000] else LF
    lines = template.split(nl)
    model_start = next(i for i, l in enumerate(lines) if l.startswith('  <uml:Model '))
    model_end = lines.index('  </uml:Model>')
    xmi_end = lines.index('</xmi:XMI>')
    header = lines[:model_start + 1]
    for prefix, node in applications:
        if 'xmlns:%s=' % prefix not in lines[1]:
            raise ValueError('profile %s is not declared in %s; export once with MagicDraw' % (prefix, uml_path))

    # model content: the user model packages come from ctsms.xml, MagicDraw's and the profile modules' ones are kept
    out = list(header)
    # the ids of the template content that is kept (header and module packages): their stereotype applications are kept
    kept_ids = set(re.findall(r' xmi:id="([^"]*)"', '\n'.join(header)))
    inserted = False
    for first, last, xid, tag, line in top_level_blocks(lines, model_start + 1, model_end, 4):
        name = re.search(r' name="([^"]*)"', line)
        if tag == 'packagedElement' and (name is None or name.group(1) not in TEMPLATE_PACKAGES):
            if not inserted:
                for n in nodes:
                    n.write(out, 2)
                inserted = True
            continue
        out.extend(lines[first:last])
        kept_ids.update(re.findall(r' xmi:id="([^"]*)"', '\n'.join(lines[first:last])))
    if not inserted:
        raise ValueError('no model package found in ' + uml_path)
    out.append(lines[model_end])

    # stereotype applications: keep the ones of the kept template content (not those of user elements removed from
    # ctsms.xml), then the converted ones grouped like MagicDraw
    groups = []
    kept = []
    for first, last, xid, tag, line in top_level_blocks(lines, model_end + 1, xmi_end, 2):
        if tag not in groups:
            groups.append(tag)
        bases = re.findall(r' base_\w+="([^"]*)"', line)
        if any(b in kept_ids for b in bases) and not any(b in conv.nodes for b in bases):
            kept.append(lines[first:last])
    for block in kept:
        out.extend(block)
    order = {g: i for i, g in enumerate(groups)}
    for prefix, node in sorted(applications, key=lambda a: order.get(a[1].tag, len(order))):
        node.write(out, 1)
    out.extend(lines[xmi_end:])
    check_references(out)
    with open(out_path, 'w', encoding='utf-8', newline='') as f:
        f.write(nl.join(out))


if __name__ == '__main__':
    main(sys.argv)
