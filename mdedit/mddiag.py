"""Diagram helpers for mdxmi.Model: add class shapes and dependency/association paths to MagicDraw 17 diagrams.

Diagrams are <mdElement elementClass='Diagram' name='...'> blocks below <mdOwnedDiagrams>; their shapes are the
direct children of the DiagramPresentationElement's <mdOwnedViews>. A dependency path goes from the supplier shape
(linkFirstEndID) to the client shape (linkSecondEndID). An association path's first end is the shape of the navigable
role's type; its first Role view refers to the navigable property, the second one to the association's owned end.
"""
import re
from xml.sax.saxutils import escape

from mdxmi import Model


def _attr_value(text):
    """Text as the value of a single-quoted XML attribute (as MagicDraw writes names)."""
    return escape(text, {"'": '&apos;', '"': '&quot;'})

COMPACT_PROPERTIES = [
    "<properties>",
    "\t<mdElement elementClass='BooleanProperty'>",
    "\t\t<propertyID>SUPPRESS_CLASS_ATTRIBUTES</propertyID>",
    "\t\t<propertyGroup>ATTRIBUTES</propertyGroup>",
    "\t\t<propertyDescriptionID>SUPPRESS_CLASS_ATTRIBUTES_DESCRIPTION</propertyDescriptionID>",
    "\t\t<value xmi:value='true'/>",
    "\t</mdElement>",
    "\t<mdElement elementClass='BooleanProperty'>",
    "\t\t<propertyID>SUPPRESS_CLASS_OPERATIONS</propertyID>",
    "\t\t<propertyGroup>OPERATIONS</propertyGroup>",
    "\t\t<propertyDescriptionID>SUPPRESS_CLASS_OPERATIONS_DESCRIPTION</propertyDescriptionID>",
    "\t\t<value xmi:value='true'/>",
    "\t</mdElement>",
    "</properties>",
]


def new_diagram(self, template_name, name, frame=None):
    """An empty class diagram like template_name (same owner package and settings, only the frame), plus its DiagramInfo."""
    try:
        self.diagram_range(name)
        self.log.append('exists: diagram %r' % name)
        return
    except KeyError:
        pass
    start, end = self.diagram_range(template_name)
    close, view_indent = self._views(template_name)
    frame_line = [i for i in range(start, close) if "elementClass='DiagramFrame'" in self.lines[i]][0]
    frame_end = self.block_end(frame_line)
    block, mapping = self.renew_ids(self.lines[start:frame_end + 1] + self.lines[close:end + 1])
    block[0] = re.sub(r" name='[^']*'", lambda mm: " name='%s'" % _attr_value(name), block[0], count=1)
    block = [re.sub(r"<diagramOpened xmi:value='true'/>", "<diagramOpened xmi:value='false'/>", l) for l in block]
    if frame:
        block = [re.sub(r'<geometry>[^<]*</geometry>', '<geometry>%d, %d, %d, %d</geometry>' % tuple(frame), l, count=1)
                 if l.strip().startswith('<geometry>') else l for l in block]
    self.insert(end + 1, block)
    template_id = re.search(r"xmi:id='([^']+)'", self.lines[start]).group(1)
    new_id = mapping[template_id]
    info = [l for l in self.lines if "base_Diagram='%s'" % template_id in l]
    close_xmi = max(i for i, l in enumerate(self.lines) if l.strip() == '</xmi:XMI>')
    import time
    stamp = time.strftime('%d.%m.%y %H:%M')
    for line in info:
        copied, _ = self.renew_ids([line])
        copied = copied[0].replace("base_Diagram='%s'" % template_id, "base_Diagram='%s'" % new_id)
        copied = re.sub(r"(Modification_date|Creation_date)='[^']*'", lambda mm: "%s='%s'" % (mm.group(1), stamp), copied)
        self.insert(close_xmi, [copied])
    self.log.append('added diagram %r (like %r)' % (name, template_name))


def diagram_range(self, name):
    start = self.find_line(r"<mdElement elementClass='Diagram' xmi:id='[^']+' name='%s'" % re.escape(_attr_value(name)))
    return start, self.block_end(start)


def _views(self, name):
    """(index of the closing </mdOwnedViews> of the diagram's top level views, indent of the views)."""
    start, end = self.diagram_range(name)
    view_indent = self.indent(self.lines[start]) + 3
    close = None
    for i in range(end, start, -1):
        if self.lines[i].strip() == '</mdOwnedViews>' and self.indent(self.lines[i]) == view_indent - 1:
            close = i
            break
    if close is None:
        raise ValueError('no views in diagram %s' % name)
    return close, view_indent


def diagram_shapes(self, name):
    """List of dicts: elementClass, shape id, element id, rect (classes) or ends (paths)."""
    start, end = self.diagram_range(name)
    _, view_indent = self._views(name)
    result = []
    i = start + 1
    while i < end:
        line = self.lines[i]
        mm = re.match(r"\s*<mdElement elementClass='(\w+)' xmi:id='([^']+)'", line)
        if mm and self.indent(line) == view_indent:
            e = self.block_end(i)
            block = '\n'.join(self.lines[i:e + 1])
            eid = re.search(r"<elementID xmi:idref='([^']+)'", block)
            geo = re.search(r"<geometry>([^<]*)</geometry>", block)
            item = {'class': mm.group(1), 'shape': mm.group(2), 'element': eid.group(1) if eid else None, 'line': i}
            if mm.group(1) == 'DiagramFrame':
                item['rect'] = [int(v) for v in geo.group(1).split(',')]
            elif geo and ';' not in geo.group(1):
                item['rect'] = [int(v) for v in geo.group(1).split(',')]
            result.append(item)
            i = e + 1
        else:
            i += 1
    return result


def shapes_of(self, name, element_id):
    return [s for s in self.diagram_shapes(name) if s['element'] == element_id and 'rect' in s and s['class'] != 'DiagramFrame']


def shows(self, name, element_id):
    return any(s['element'] == element_id for s in self.diagram_shapes(name))


def _overlaps(a, b, margin=15):
    return not (a[0] + a[2] + margin <= b[0] or b[0] + b[2] + margin <= a[0] or a[1] + a[3] + margin <= b[1] or b[1] + b[3] + margin <= a[1])


def free_rect(self, name, w, h, near=None):
    """A free position for a w x h shape inside the frame, as near as possible to the point near."""
    shapes = [s for s in self.diagram_shapes(name) if 'rect' in s and s['class'] != 'DiagramFrame']
    frame = [s for s in self.diagram_shapes(name) if s['class'] == 'DiagramFrame'][0]['rect']
    near = near or (frame[0], frame[1])
    best = None
    # inside the frame first; if it is too small or full, beside it (_ensure_frame grows the frame then)
    for x_end in (frame[0] + frame[2] - w - 10, frame[0] + frame[2] + w + 400):
        for y in range(frame[1] + 20, frame[1] + frame[3] + 400, 20):
            for x in range(frame[0] + 20, x_end, 20):
                rect = [x, y, w, h]
                if any(_overlaps(rect, s['rect']) for s in shapes):
                    continue
                d = (x + w / 2 - near[0]) ** 2 + (y + h / 2 - near[1]) ** 2
                if best is None or d < best[0]:
                    best = (d, rect)
        if best is not None:
            return best[1]
    raise ValueError('no free position for a %d x %d shape on %r' % (w, h, name))


def _ensure_frame(self, name, rect):
    frame = [s for s in self.diagram_shapes(name) if s['class'] == 'DiagramFrame'][0]
    fx, fy, fw, fh = frame['rect']
    nw = max(fw, rect[0] + rect[2] + 20 - fx)
    nh = max(fh, rect[1] + rect[3] + 20 - fy)
    if (nw, nh) != (fw, fh):
        for i in range(frame['line'], self.block_end(frame['line']) + 1):
            if '<geometry>' in self.lines[i]:
                self.lines[i] = re.sub(r'<geometry>[^<]*</geometry>', '<geometry>%d, %d, %d, %d</geometry>' % (fx, fy, nw, nh), self.lines[i])
                break


def remove_view(self, name, shape_id):
    """Remove a shape or path (by its shape id) from a diagram. Paths attached to a removed shape are not removed."""
    item = [s for s in self.diagram_shapes(name) if s['shape'] == shape_id][0]
    del self.lines[item['line']:self.block_end(item['line']) + 1]
    self.log.append('removed %s view from %r' % (item['class'], name))


def add_class_shape(self, name, element_id, rect, compact=False, label='', allow_duplicate=False):
    """allow_duplicate: add another shape of an element already shown (e.g. near a distant related shape)."""
    existing = self.shapes_of(name, element_id)
    if existing and not allow_duplicate:
        self.log.append('exists: %s shape on %r' % (label or element_id, name))
        return existing[0]['shape']
    close, ind = self._views(name)
    t = '\t' * ind
    sid = self.new_id()
    block = ["%s<mdElement elementClass='Class' xmi:id='%s'>" % (t, sid), "%s\t<elementID xmi:idref='%s'/>" % (t, element_id)]
    if compact:
        block += ['%s\t%s' % (t, l) for l in COMPACT_PROPERTIES]
    block += ["%s\t<geometry>%d, %d, %d, %d</geometry>" % (t, rect[0], rect[1], rect[2], rect[3]),
              "%s\t<compartment compartmentID='TAGGED_VALUES2'/>" % t, "%s</mdElement>" % t]
    self.insert(close, block)
    self._ensure_frame(name, rect)
    self.log.append('added %s shape of %s on %r at %s' % ('compact' if compact else 'full', label or element_id, name, rect))
    return sid


def resize_shape(self, name, shape_id, rect):
    for s in self.diagram_shapes(name):
        if s['shape'] == shape_id:
            for i in range(s['line'], self.block_end(s['line']) + 1):
                if '<geometry>' in self.lines[i]:
                    self.lines[i] = re.sub(r'<geometry>[^<]*</geometry>', '<geometry>%d, %d, %d, %d</geometry>' % tuple(rect), self.lines[i])
                    self._ensure_frame(name, rect)
                    self.log.append('resized shape on %r to %s' % (name, rect))
                    return
    raise KeyError(shape_id)


def border_point(rect, toward):
    """Point where the line from the rect's center toward the given point leaves the rect."""
    x, y, w, h = rect
    cx, cy = x + w / 2.0, y + h / 2.0
    dx, dy = toward[0] - cx, toward[1] - cy
    if dx == 0 and dy == 0:
        return int(cx), int(y)
    tx = (w / 2.0) / abs(dx) if dx else float('inf')
    ty = (h / 2.0) / abs(dy) if dy else float('inf')
    t = min(tx, ty)
    return int(round(cx + dx * t)), int(round(cy + dy * t))


def _center(rect):
    return rect[0] + rect[2] / 2.0, rect[1] + rect[3] / 2.0


def _shape_rect(self, name, shape_id):
    for s in self.diagram_shapes(name):
        if s['shape'] == shape_id:
            return s['rect']
    raise KeyError(shape_id)


def add_dependency_path(self, name, dependency_id, supplier_shape, client_shape, label=''):
    if self.shows(name, dependency_id):
        self.log.append('exists: dependency path %s on %r' % (label, name))
        return
    sr, cr = self._shape_rect(name, supplier_shape), self._shape_rect(name, client_shape)
    p1, p2 = border_point(sr, _center(cr)), border_point(cr, _center(sr))
    close, ind = self._views(name)
    t = '\t' * ind
    self.insert(close, [
        "%s<mdElement elementClass='Dependency' xmi:id='%s'>" % (t, self.new_id()),
        "%s\t<elementID xmi:idref='%s'/>" % (t, dependency_id),
        "%s\t<linkFirstEndID xmi:idref='%s'/>" % (t, supplier_shape),
        "%s\t<linkSecondEndID xmi:idref='%s'/>" % (t, client_shape),
        "%s\t<geometry>%d, %d; %d, %d; </geometry>" % (t, p1[0], p1[1], p2[0], p2[1]),
        "%s\t<compartment compartmentID='TAGGED_VALUES'/>" % t,
        "%s\t<nameVisible xmi:value='true'/>" % t,
        "%s</mdElement>" % t,
    ])
    self.log.append('added dependency path %s on %r' % (label, name))


def add_association_path(self, name, association_id, nav_property_id, other_end_id, target_shape, owner_shape, role_name,
                         nav_multiplicity='0..1', other_multiplicity='*', label=''):
    if self.shows(name, association_id):
        self.log.append('exists: association path %s on %r' % (label, name))
        return
    tr, orr = self._shape_rect(name, target_shape), self._shape_rect(name, owner_shape)
    p1, p2 = border_point(tr, _center(orr)), border_point(orr, _center(tr))

    def text_pos(p, other):
        # labels beside the end point, on the side away from the other end
        return (p[0] + (5 if other[0] >= p[0] else -75), p[1] + (5 if other[1] >= p[1] else -18))

    close, ind = self._views(name)
    t = '\t' * ind
    r1, r2, tb1, tb2, tb3 = self.new_id(), self.new_id(), self.new_id(), self.new_id(), self.new_id()
    n1 = text_pos(p1, p2)
    n2 = text_pos(p2, p1)
    self.insert(close, [
        "%s<mdElement elementClass='Association' xmi:id='%s'>" % (t, self.new_id()),
        "%s\t<elementID xmi:idref='%s'/>" % (t, association_id),
        "%s\t<linkFirstEndID xmi:idref='%s'/>" % (t, target_shape),
        "%s\t<linkSecondEndID xmi:idref='%s'/>" % (t, owner_shape),
        "%s\t<geometry>%d, %d; %d, %d; </geometry>" % (t, p1[0], p1[1], p2[0], p2[1]),
        "%s\t<compartment compartmentID='TAGGED_VALUES'/>" % t,
        "%s\t<nameVisible xmi:value='true'/>" % t,
        "%s\t<mdOwnedViews>" % t,
        "%s\t\t<mdElement elementClass='Role' xmi:id='%s'>" % (t, r1),
        "%s\t\t\t<elementID xmi:idref='%s'/>" % (t, nav_property_id),
        "%s\t\t\t<geometry>%d, %d, 10, 10</geometry>" % (t, p1[0] - 5, p1[1] - 5),
        "%s\t\t\t<compartment compartmentID='TAGGED_VALUES'/>" % t,
        "%s\t\t\t<mdOwnedViews>" % t,
        "%s\t\t\t\t<mdElement elementClass='TextBox' xmi:id='%s'>" % (t, tb1),
        "%s\t\t\t\t\t<geometry>%d, %d, %d, 13</geometry>" % (t, n1[0], n1[1], 7 * (len(role_name) + 1)),
        "%s\t\t\t\t\t<text>+%s</text>" % (t, escape(role_name)),
        "%s\t\t\t\t</mdElement>" % t,
        "%s\t\t\t\t<mdElement elementClass='TextBox' xmi:id='%s'>" % (t, tb2),
        "%s\t\t\t\t\t<geometry>%d, %d, 26, 13</geometry>" % (t, n1[0], n1[1] + 15),
        "%s\t\t\t\t\t<text>%s</text>" % (t, escape(nav_multiplicity)),
        "%s\t\t\t\t</mdElement>" % t,
        "%s\t\t\t</mdOwnedViews>" % t,
        "%s\t\t\t<roleNameID xmi:idref='%s'/>" % (t, tb1),
        "%s\t\t\t<roleMultiplicityID xmi:idref='%s'/>" % (t, tb2),
        "%s\t\t</mdElement>" % t,
        "%s\t\t<mdElement elementClass='Role' xmi:id='%s'>" % (t, r2),
        "%s\t\t\t<elementID xmi:idref='%s'/>" % (t, other_end_id),
        "%s\t\t\t<geometry>%d, %d, 10, 10</geometry>" % (t, p2[0] - 5, p2[1] - 5),
        "%s\t\t\t<compartment compartmentID='TAGGED_VALUES'/>" % t,
        "%s\t\t\t<mdOwnedViews>" % t,
        "%s\t\t\t\t<mdElement elementClass='TextBox' xmi:id='%s'>" % (t, tb3),
        "%s\t\t\t\t\t<geometry>%d, %d, 26, 13</geometry>" % (t, n2[0], n2[1]),
        "%s\t\t\t\t\t<text>%s</text>" % (t, escape(other_multiplicity)),
        "%s\t\t\t\t</mdElement>" % t,
        "%s\t\t\t</mdOwnedViews>" % t,
        "%s\t\t\t<roleMultiplicityID xmi:idref='%s'/>" % (t, tb3),
        "%s\t\t</mdElement>" % t,
        "%s\t</mdOwnedViews>" % t,
        "%s\t<associationFirstEndID xmi:idref='%s'/>" % (t, r1),
        "%s\t<associationSecondEndID xmi:idref='%s'/>" % (t, r2),
        "%s</mdElement>" % t,
    ])
    self.log.append('added association path %s on %r' % (label, name))


def set_path_points(self, name, path_shape, points):
    """Reroute a path: new bend points; its Role views (and their labels) move along with the end points."""
    item = [s for s in self.diagram_shapes(name) if s['shape'] == path_shape][0]
    start, end = item['line'], self.block_end(item['line'])
    old = None
    for i in range(start, end + 1):
        if self.indent(self.lines[i]) == self.indent(self.lines[start]) + 1 and '<geometry>' in self.lines[i]:
            old = [tuple(int(v) for v in p.split(',')) for p in re.search(r'<geometry>([^<]*)</geometry>', self.lines[i]).group(1).split(';') if p.strip()]
            self.lines[i] = re.sub(r'<geometry>[^<]*</geometry>', '<geometry>%s</geometry>' % ''.join('%d, %d; ' % p for p in points), self.lines[i])
            break
    deltas = [(points[0][0] - old[0][0], points[0][1] - old[0][1]), (points[-1][0] - old[-1][0], points[-1][1] - old[-1][1])]
    role = -1
    for i in range(start + 1, end):
        if "elementClass='Role'" in self.lines[i]:
            role += 1
        elif role >= 0 and '<geometry>' in self.lines[i]:
            g = [int(v) for v in re.search(r'<geometry>([^<]*)</geometry>', self.lines[i]).group(1).split(',')]
            g[0] += deltas[role][0]
            g[1] += deltas[role][1]
            self.lines[i] = re.sub(r'<geometry>[^<]*</geometry>', '<geometry>%s</geometry>' % ', '.join(str(v) for v in g), self.lines[i])
    self.log.append('rerouted path on %r: %s' % (name, points))


for _f in (new_diagram, set_path_points, remove_view, diagram_range, _views, diagram_shapes, shapes_of, shows, free_rect, _ensure_frame, add_class_shape, resize_shape,
           _shape_rect, add_dependency_path, add_association_path):
    setattr(Model, _f.__name__, _f)
