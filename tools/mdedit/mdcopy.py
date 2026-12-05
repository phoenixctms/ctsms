"""Copy helpers for mdxmi.Model (batch 2+): attributes, one-way association ends, operations, parameters."""
import re

from mdxmi import Model


def _set_name(line, name):
    return re.sub(r"name='[^']*'", "name='%s'" % name, line, count=1)


def _set_attr(line, attr, value):
    # (?<![\w:]) so that type='...' does not match xmi:type='...'
    rx = r"(?<![\w:])%s='[^']*'" % re.escape(attr)
    if re.search(rx, line):
        return re.sub(rx, "%s='%s'" % (attr, value), line, count=1)
    raise ValueError('no attribute %s in: %s' % (attr, line.strip()[:120]))


def _reindent(block, delta):
    if delta > 0:
        return ['\t' * delta + l for l in block]
    if delta < 0:
        return [l[-delta:] if l.startswith('\t' * -delta) else l for l in block]
    return block


def find_attr(self, cls, name):
    start = self.find_element('Class', cls)
    for s, e in self.children(start, 'ownedAttribute'):
        if re.search(r" name='%s'" % re.escape(name), self.lines[s]):
            return s, e
    raise KeyError('%s.%s' % (cls, name))


def find_op(self, cls, name):
    start = self.find_element('Class', cls)
    for s, e in self.children(start, 'ownedOperation'):
        if re.search(r" name='%s'" % re.escape(name), self.lines[s]):
            return s, e
    raise KeyError('%s.%s()' % (cls, name))


def find_param(self, cls, op, name):
    """The parameter of cls.op, searched in all overloads of op (e.g. op(parentId) and op(departmentId))."""
    start = self.find_element('Class', cls)
    for s0, _ in self.children(start, 'ownedOperation'):
        if re.search(r" name='%s'" % re.escape(op), self.lines[s0]):
            for s, e in self.children(s0, 'ownedParameter'):
                if re.search(r" name='%s'" % re.escape(name), self.lines[s]):
                    return s, e
    raise KeyError('%s.%s(%s)' % (cls, op, name))


def op_signatures(self, cls, name):
    """Parameter name lists of all operations cls.name (overloads)."""
    start = self.find_element('Class', cls)
    result = []
    for s, e in self.children(start, 'ownedOperation'):
        if re.search(r" name='%s'" % re.escape(name), self.lines[s]):
            result.append([re.search(r" name='([^']*)'", self.lines[ps]).group(1) for ps, _ in self.children(s, 'ownedParameter')
                           if "direction='return'" not in self.lines[ps]])
    return result


def has_member(self, cls, tag, name):
    start = self.find_element('Class', cls)
    return any(re.search(r" name='%s'" % re.escape(name), self.lines[s]) for s, _ in self.children(start, tag))


def _attr_insert_index(self, cls, after):
    # a class without members may be self-closing: members go inside it, not after it
    start = self.ensure_open(self.find_element('Class', cls))
    if after:
        return self.find_attr(cls, after)[1] + 1
    attrs = self.children(start, 'ownedAttribute')
    if attrs:
        return attrs[-1][1] + 1
    return start + 1


def copy_attribute(self, src_cls, src_attr, dst_cls, name, after=None, type_cls=None):
    """Copy of src_cls.src_attr as dst_cls.name. type_cls: retarget a class-typed (type='...') attribute, e.g. an enum."""
    if self.has_member(dst_cls, 'ownedAttribute', name):
        self.log.append('exists: %s.%s' % (dst_cls, name))
        return
    s, e = self.find_attr(src_cls, src_attr)
    if 'association=' in self.lines[s]:
        raise ValueError('use copy_association_end for %s.%s' % (src_cls, src_attr))
    block, _ = self.renew_ids(self.lines[s:e + 1])
    block[0] = _set_name(block[0], name)
    if type_cls:
        block[0] = _set_attr(block[0], 'type', self.class_id(type_cls))
    index = self._attr_insert_index(dst_cls, after)
    block = _reindent(block, self.indent(self.lines[self.find_element('Class', dst_cls)]) + 1 - self.indent(block[0]))
    self.insert(index, block)
    self.log.append('added attribute %s.%s (copy of %s.%s)' % (dst_cls, name, src_cls, src_attr))


def new_class(self, template_cls, name, keep=()):
    """An empty class like template_cls (same package, same stereotype lines, e.g. ValueObject or Enumeration).

    keep: child tags copied along, e.g. ('generalization',) for a service exception.
    """
    try:
        self.find_element('Class', name)
        self.log.append('exists: class %s' % name)
        return
    except KeyError:
        pass
    start = self.find_element('Class', template_cls)
    end = self.block_end(start)
    template_id = self.element_id(start)
    if self.lines[start].rstrip().endswith('/>'):
        renewed, _ = self.renew_ids([self.lines[start]])
        block = [_set_name(renewed[0], name)]
    else:
        # the header and the kept children are renewed together, so references between them (e.g. a rule to an
        # attribute) follow to the copies
        kept = [self.lines[start]]
        for tag in keep:
            for s, e in self.children(start, tag):
                kept += self.lines[s:e + 1]
        kept.append('\t' * self.indent(self.lines[start]) + '</packagedElement>')
        block, _ = self.renew_ids(kept)
        block[0] = _set_name(block[0], name)
    head = block[0]
    self.insert(end + 1, block)
    new_id = re.search(r"xmi:id='([^']+)'", head).group(1)
    stereotypes = [l for l in self.lines if "base_Class='%s'" % template_id in l]
    close = max(i for i, l in enumerate(self.lines) if l.strip() == '</xmi:XMI>')
    for line in stereotypes:
        copied, _ = self.renew_ids([line])
        self.insert(close, [copied[0].replace("base_Class='%s'" % template_id, "base_Class='%s'" % new_id)])
        close += 1
    self.log.append('added class %s (like %s, %d stereotype(s))' % (name, template_cls, len(stereotypes)))


def copy_association_end(self, tpl_cls, tpl_attr, dst_cls, name, target_cls, after=None):
    """One-way association dst_cls.name -> target_cls, copied from the association of tpl_cls.tpl_attr."""
    if self.has_member(dst_cls, 'ownedAttribute', name):
        self.log.append('exists: %s.%s' % (dst_cls, name))
        return
    s, e = self.find_attr(tpl_cls, tpl_attr)
    assoc_id = re.search(r"association='([^']+)'", self.lines[s]).group(1)
    a_start = self.find_line(r"<packagedElement xmi:type='uml:Association' xmi:id='%s'" % assoc_id)
    a_end = self.block_end(a_start)
    if len(self.children(a_start, 'ownedEnd')) != 1:
        raise ValueError('template association is not one-way')
    # renew the ids of both parts together, so memberEnd/association references stay consistent
    joined = self.lines[s:e + 1] + ['@@SPLIT@@'] + self.lines[a_start:a_end + 1]
    renewed, _ = self.renew_ids(joined)
    split = renewed.index('@@SPLIT@@')
    attr_block, assoc_block = renewed[:split], renewed[split + 1:]
    dst_id = self.class_id(dst_cls)
    target_id = self.class_id(target_cls)
    attr_block[0] = _set_attr(_set_name(attr_block[0], name), 'type', target_id)
    assoc_block = [(_set_attr(l, 'type', dst_id) if '<ownedEnd ' in l else l) for l in assoc_block]
    # the association element goes right after the template association (same package)
    self.insert(a_end + 1, assoc_block)
    index = self._attr_insert_index(dst_cls, after)
    attr_block = _reindent(attr_block, self.indent(self.lines[self.find_element('Class', dst_cls)]) + 1 - self.indent(attr_block[0]))
    self.insert(index, attr_block)
    self.log.append('added association %s.%s -> %s (copy of %s.%s)' % (dst_cls, name, target_cls, tpl_cls, tpl_attr))


def build_operation(self, dst_cls, name, return_from, params, return_type_cls=None, after=None):
    """New operation from template parts.

    return_from: (cls, op) whose return parameter is copied, or None.
    params: list of (cls, op, param, new_name[, type_cls]) whose parameter blocks are copied in that order;
        type_cls retargets a class-typed parameter.
    return_type_cls: retarget the copied return parameter's type='...' to this class.
    An overload is added unless an operation with the same name and parameter names exists.
    """
    new_names = [p[3] or p[2] for p in params]
    if new_names in self.op_signatures(dst_cls, name):
        self.log.append('exists: %s.%s(%s)' % (dst_cls, name, ', '.join(new_names)))
        return
    first_cls, first_op = return_from if return_from else params[0][:2]
    os_, _ = self.find_op(first_cls, first_op)
    head, _ = self.renew_ids([self.lines[os_]])
    head = [_set_name(head[0], name)]
    parts = []
    if return_from:
        for s, e in self.children(self.find_op(*return_from)[0], 'ownedParameter'):
            if "direction='return'" in self.lines[s]:
                block, _ = self.renew_ids(self.lines[s:e + 1])
                if return_type_cls:
                    block[0] = _set_attr(block[0], 'type', self.class_id(return_type_cls))
                parts.append(block)
    for spec in params:
        cls, op, param, new_name = spec[:4]
        s, e = self.find_param(cls, op, param)
        block, _ = self.renew_ids(self.lines[s:e + 1])
        block[0] = _set_name(block[0], new_name or param)
        if len(spec) > 4 and spec[4]:
            block[0] = _set_attr(block[0], 'type', self.class_id(spec[4]))
        parts.append(block)
    ind = self.indent(head[0])
    close = '\t' * ind + '</ownedOperation>'
    body = []
    for block in parts:
        body += _reindent(block, ind + 1 - self.indent(block[0]))
    dst_start = self.ensure_open(self.find_element('Class', dst_cls))
    op_indent = self.indent(self.lines[dst_start]) + 1
    new_block = _reindent(head + body + [close], op_indent - ind)
    ops = self.children(dst_start, 'ownedOperation')
    if after:
        index = self.find_op(dst_cls, after)[1] + 1
    elif ops:
        index = ops[-1][1] + 1
    else:
        index = self._attr_insert_index(dst_cls, None)
    self.insert(index, new_block)
    self.log.append('added operation %s.%s(%s)' % (dst_cls, name, ', '.join(new_names)))


def insert_param(self, cls, op, before_param, src, new_name):
    """Insert a copy of the parameter src=(cls, op, param) into cls.op before before_param."""
    s0, _ = self.find_op(cls, op)
    if any(re.search(r" name='%s'" % new_name, self.lines[s]) for s, _ in self.children(s0, 'ownedParameter')):
        self.log.append('exists: %s.%s(%s)' % (cls, op, new_name))
        return
    s, e = self.find_param(*src)
    block, _ = self.renew_ids(self.lines[s:e + 1])
    block[0] = _set_name(block[0], new_name)
    index = self.find_param(cls, op, before_param)[0]
    block = _reindent(block, self.indent(self.lines[index]) - self.indent(block[0]))
    self.insert(index, block)
    self.log.append('added parameter %s.%s(%s) before %s' % (cls, op, new_name, before_param))


for _f in (find_attr, find_op, find_param, op_signatures, has_member, _attr_insert_index, copy_attribute, new_class, copy_association_end,
           build_operation, insert_param):
    setattr(Model, _f.__name__, _f)
