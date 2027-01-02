"""The pages, tabs, dialogs and component ids of the web application, parsed from its .xhtml files.

  py views.py            summary: pages, tabs and dialogs found
  py views.py --json     everything, as read by walk.py and compare.py

Nothing is listed by hand here: a new page, tab or dialog of a later stage is found by itself.
"""
import json
import os
import re
import sys

WEBAPP = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'web', 'src', 'main', 'webapp'))
TAG = re.compile(r'<(/?)([\w]+:[\w]+)((?:\s+[\w:.-]+\s*=\s*(?:"[^"]*"|\'[^\']*\'))*)\s*(/?)>', re.S)
ATTRIBUTE = re.compile(r'([\w:.-]+)\s*=\s*(?:"([^"]*)"|\'([^\']*)\')', re.S)


def tags(text):
    """(closing, name, attributes, self closing) of every tag with a namespace prefix, comments left out."""
    for m in TAG.finditer(re.sub(r'<!--.*?-->', '', text, flags=re.S)):
        yield bool(m.group(1)), m.group(2), {a: (b or c) for a, b, c in ATTRIBUTE.findall(m.group(3))}, bool(m.group(4))


def parse(webapp=WEBAPP):
    views = {}
    for folder, _, files in os.walk(webapp):
        for f in files:
            if f.endswith('.xhtml'):
                path = os.path.join(folder, f)
                views[os.path.relpath(path, webapp).replace(os.sep, '/')] = open(path, encoding='utf-8').read()
    result = {}
    for name, text in views.items():
        v = dict(includes=[], ids=[], tabviews=[], dialogs=[], components={})
        stack = []
        for closing, tag, a, single in tags(text):
            if closing:
                if tag == 'p:tabView' and stack:
                    stack.pop()
                continue
            v['components'][tag] = v['components'].get(tag, 0) + 1
            for key in ('src', 'template'):
                if tag in ('ui:include', 'ui:composition', 'ui:decorate') and a.get(key) and '#{' not in a[key]:
                    target = a[key].lstrip('/') if a[key].startswith('/') else os.path.normpath(os.path.join(os.path.dirname(name), a[key])).replace(os.sep, '/')
                    if target not in views:
                        raise SystemExit('%s: %s not found' % (name, a[key]))
                    v['includes'].append(target)
            # ids of a file which every use renders in the same way (not those with an EL expression)
            if a.get('id') and '#{' not in a['id'] and not tag.startswith('ui:'):
                v['ids'].append(a['id'])
            if tag == 'p:tabView':
                t = dict(id=a.get('id'), tabs=[])
                v['tabviews'].append(t)
                if not single:
                    stack.append(t)
            if tag == 'p:tab' and stack:
                stack[-1]['tabs'].append(a.get('id'))
            if tag in ('p:dialog', 'p:confirmDialog'):
                v['dialogs'].append(a.get('widgetVar') or a.get('ref') or a.get('id') or '?')
        v['ids'] = sorted(set(v['ids']))
        v['includes'] = sorted(set(v['includes']))
        result[name] = v
    return result


def closure(views, name):
    """The view and everything it includes, directly or not."""
    seen, todo = set(), [name]
    while todo:
        n = todo.pop()
        if n not in seen:
            seen.add(n)
            todo += views[n]['includes']
    return seen


def pages(views):
    """The views that have an address of their own."""
    return sorted(n for n in views if not n.startswith('META-INF/'))


def entity_tabs(views, page):
    """The ids of the tabs of an entity page, in the order the address parameter tab counts them; [] for other pages."""
    for t in views[page]['tabviews']:
        if t['id'] == 'tabView' and t['tabs'] and all(t['tabs']):
            return t['tabs']
    return []


def main():
    views = parse()
    if '--json' in sys.argv:
        json.dump(views, sys.stdout, indent=1)
        return
    p = pages(views)
    print('%d views, %d of them pages' % (len(views), len(p)))
    for n in p:
        c = closure(views, n)
        print('%-52s %3d views %3d dialogs  %s' % (n, len(c), sum(len(views[x]['dialogs']) for x in c), ' '.join(entity_tabs(views, n))))


if __name__ == '__main__':
    main()
