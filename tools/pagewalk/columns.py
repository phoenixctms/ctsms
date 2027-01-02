"""The pass "columns" of walk.py: sorts and filters every column of every table, turns the pages of the sorted and of the
filtered table, and shows and hides the columns. A step records what the table shows afterwards (collect.js, table()).

  py columns.py <run folder> [-o report.md]    which columns of the .xhtml files a run has checked, and how well
"""
import argparse
import collections
import glob
import json
import os
import re
import sys
import time

import views as views_module

# a filter text that no row matches
NOTHING = 'zzzz'
ATTEMPTS = 4


class Problem(Exception):
    """the table cannot be brought to the state that the next step needs"""


def key_of(key):
    return key.replace('tabView:', '')


class Place:
    """a table and the clicks that make it appear: path is a list of (kind, key) after the page is opened"""

    def __init__(self, unit, path, key, state):
        self.unit, self.path, self.key, self.state = unit, path, key, state
        self.name = '%s > columns %s' % (unit.name, key_of(key))

    def same(self):
        """the same table, maybe with other rows. Rows of an outer table have a number in the id"""
        return self.unit.view, re.sub(r':\d+(?=:)', ':#', self.key)

    def rows(self):
        return int(self.state['count'] or 0) if (self.state['count'] or '').isdigit() else len(self.state['rows']) * max(self.state['pages'], 1)


class Columns:

    def __init__(self, lane):
        self.lane, self.js, self.run, self.start = lane, lane.js, lane.run, time.time()

    # finding the tables

    def act(self, kind, key):
        """a click of a path; returns what is wrong, or None"""
        if kind == 'all columns':
            return self.choose_columns(key, lambda label: True)
        problem = self.lane.click(kind, key)
        return problem or self.lane.settle()

    def go(self, unit, path):
        self.lane.open(unit)
        for legend in self.js('list', 'closedlegend'):
            self.act('closedlegend', legend)
        for kind, key in path:
            problem = self.act(kind, key)
            if problem:
                raise Problem('%s %s: %s' % (kind, key, problem))

    def tables(self):
        return {k: self.js('table', k) for k in self.js('list', 'table')}

    def survey(self, unit, main):
        """the places of all tables of a page or tab: in its tabs, dialogs and expanded rows, and those the selection of a row shows"""
        found, known, todo, shown = [], set(), [[]], []
        while todo:
            path = todo.pop(0)
            try:
                self.go(unit, path)
            except Problem as e:
                self.record(unit, '%s > columns, looking for tables %s' % (unit.name, ' > '.join('%s %s' % (k, key_of(x)) for k, x in path)), None, str(e))
                continue
            new = {k: t for k, t in self.tables().items() if k not in known}
            for key, t in new.items():
                known.add(key)
                found.append(Place(unit, path, key, t))
            # without a new table a selection or an open row leads to nothing else, apart from the tabs in it
            later = [('tab', k) for k in self.js('list', 'tab') if k not in main and k not in shown]
            if not path:
                # what is ticked and opened here is the start of everything below
                later += [('dialog', k) for k in self.js('list', 'dialog') if not k.endswith('ColumnsDialog')]
            later += [('audit', k) for k in self.js('list', 'audit')[:1] if k not in shown]
            selectable, dialogs = self.js('list', 'select'), self.js('list', 'columnsdialog')
            for key, t in new.items():
                if not t['rows']:
                    continue
                if key in selectable:
                    later.append(('select', key))
                if key in self.js('list', 'expand'):
                    later.append(('expand', key))
                elif key in dialogs:
                    later.append(('open', key))
                for c in [c for c in self.js('list', 'collisions') if c not in shown]:
                    shown.append(c)
                    later.append(('collisions', c + '|' + key))
            shown += [k for kind, k in later if kind in ('tab', 'audit')]
            for kind, key in later:
                if kind == 'collisions':
                    c, key = key.split('|')
                    todo.append(path + [(kind, c), ('expand', key)])
                elif kind == 'open':
                    # the column with the buttons that open a row can be one of the hidden ones
                    self.act('all columns', key)
                    if key in self.js('list', 'expand'):
                        todo.append(path + [('all columns', key), ('expand', key)])
                    self.defaults(key)
                else:
                    todo.append(path + [(kind, key)])
        return found

    # steps

    def record(self, unit, name, key, problem=None, **more):
        """a step: what the table shows"""
        run, page = self.run, self.lane.page
        table, messages = None, []
        try:
            table, messages = self.js('table', key) if key else None, self.js('messages')
            if key and not table:
                problem = problem or 'the table is gone'
            if '/login' in self.js('path') and '/login' not in unit.path:
                problem = 'login page shown: the session is lost'
        except (RuntimeError, TimeoutError) as e:
            problem = problem or 'walk: %s' % e
        errors, dialogs = page.take_errors(), page.dialogs
        page.dialogs = []
        if table:
            if table['simple'] and any(len(r) != len(table['columns']) for r in table['rows']):
                more['cells'] = 'a row has %s cells, the header %d' % ('/'.join(sorted({str(len(r)) for r in table['rows']})), len(table['columns']))
            more.update({k: table[k] for k in ('columns', 'sorted', 'count', 'page', 'pages', 'perPage')}, keys=[k and run.normalise(k) for k in table['keys']], rows=[[run.normalise(c, True) for c in r] for r in table['rows']])
        step = dict(step=name, view=unit.view, ms=int((time.time() - self.start) * 1000), problem=problem, errors=errors, alerts=dialogs, messages=messages, title='', url='', shown=[], text=[], icons=[], values={}, ids=[], table=more)
        if problem or errors:
            step['shot'] = re.sub(r'[^\w.-]+', '_', name)[:100] + '_%d.webp' % run.count
            try:
                page.screenshot(os.path.join(run.folder, 'shots', step['shot']))
            except (RuntimeError, TimeoutError):
                del step['shot']
        run.record(step)
        return table

    def step(self, name, action, request=True, **more):
        """does an action on the table of this place, records the table and returns it. Brings the table back if something went wrong"""
        self.start, problem = time.time(), None
        try:
            n = len(self.lane.page.sent)
            problem = action()
            end = time.time() + 2
            while request and not problem and len(self.lane.page.sent) == n and time.time() < end:
                self.lane.page.pump(.02)
            if request and not problem and len(self.lane.page.sent) == n:
                problem = 'no request'
            busy = self.lane.settle()
            problem = problem or busy and 'not at rest after 30 s: %s' % busy
        except (RuntimeError, TimeoutError) as e:
            problem = 'walk: %s' % e
        table = self.record(self.place.unit, '%s > %s' % (self.place.name, name), self.place.key, problem, **more)
        if problem:
            self.back()
            return None
        return table

    def back(self):
        self.go(self.place.unit, self.place.path)
        if self.js('list', 'columnsdialog').count(self.place.key):
            self.choose_columns(self.place.key, lambda label: True)
        self.state = self.js('table', self.place.key)
        if not self.state:
            raise Problem('the table does not appear again')

    def of(self, column):
        return self.place.key + ' ' + column

    def sort(self, column):
        return self.lane.click('columnsort', self.of(column))

    def page_to(self, button):
        return self.lane.click('pagebutton', self.place.key + ' ' + button)

    def enter(self, column, text):
        """replaces the text of a filter with one request: the last character (or the deletion) is a key, as the filter listens to keys"""
        if not self.js('focus', 'columntext', self.of(column)):
            return 'not found'
        page = self.lane.page
        if text:
            if len(text) > 1:
                page.command('Input.insertText', text=text[:-1])
            page.type(text[-1])
        else:
            page.key('Backspace', 8)

    def choices(self, kind, column):
        """the choices of a menu in a header, by opening it"""
        native = self.js('choices', kind, self.of(column))
        if native is not None:
            return native
        self.lane.click(kind, self.of(column))
        self.lane.settle()
        texts = [self.js('text', 'option', n) for n in self.js('list', 'option')]
        self.lane.page.key('Escape', 27)
        self.lane.settle()
        return texts

    def choose(self, kind, column, n):
        if self.js('choices', kind, self.of(column)) is not None:
            self.js('choose', kind, self.of(column), n)
            return None
        problem = self.lane.click(kind, self.of(column))
        self.lane.settle()
        return problem or self.lane.click('option', str(n))

    # the dialog with the columns to show

    def choose_columns(self, key, wanted):
        """opens the dialog, ticks the columns wanted(label) and saves; returns what is wrong, or None"""
        problem = self.lane.click('columnsdialog', key) or self.lane.settle()
        if problem:
            return problem
        boxes = self.js('list', 'columnbox')
        if not boxes:
            return 'no columns in the dialog'
        for label in boxes:
            if self.js('checked', label) != wanted(label):
                problem = problem or self.lane.click('columnbox', label)
        problem = problem or self.lane.click('columnsbutton', 'update')
        busy = self.lane.settle()
        return problem or busy or ('dialog still shown' if self.js('dialogs') > self.outer else None)

    outer = 0

    def defaults(self, key):
        problem = self.lane.click('columnsdialog', key) or self.lane.settle() or self.lane.click('columnsbutton', 'restore') or self.lane.settle()
        if not problem and self.js('dialogs') > self.outer:
            # this button leaves the dialog open
            problem = self.lane.click('close', 'close') or self.lane.settle()
        return problem

    # the checks of a table

    def table(self, place):
        self.place, self.start = place, time.time()
        has_dialog = False
        try:
            self.go(place.unit, place.path)
            self.outer = self.js('dialogs')
            self.state = self.record(place.unit, place.name, place.key)
            if not self.state:
                return
            has_dialog = place.key in self.js('list', 'columnsdialog')
            if has_dialog:
                self.show_hide()
            self.collisions()
            for c in self.state['menus']:
                for n, text in enumerate(self.choices('columnmenu', c)):
                    self.step('choose %s "%s"' % (c, text), lambda: self.choose('columnmenu', c, n), request=False)
            # the title of a column with a menu is the same whatever is chosen; the others keep theirs
            self.state = self.js('table', place.key)
            if self.state['rows']:
                self.sorts_and_filters()
        except Problem as e:
            self.start = time.time()
            self.record(place.unit, place.name + ' > open again', None, str(e))
        finally:
            if has_dialog:
                self.restore(place)

    def restore(self, place):
        """the columns are stored for the user: back to those of the start, also for the other places with this table"""
        try:
            self.go(place.unit, place.path)
            self.outer = self.js('dialogs')
            self.step('default columns', lambda: self.defaults(place.key))
        except Problem as e:
            self.record(place.unit, place.name + ' > default columns', None, str(e))

    def show_hide(self):
        key = self.place.key
        everything = self.step('show all columns', lambda: self.choose_columns(key, lambda label: True))
        if not everything:
            return
        self.lane.click('columnsdialog', key)
        self.lane.settle()
        labels = self.js('list', 'columnbox')
        self.lane.click('close', 'close')
        self.lane.settle()
        for label in labels if len(labels) > 1 else []:
            t = self.step('hide ' + label, lambda: self.choose_columns(key, lambda x: x != label))
            if t and everything['simple'] and t['simple']:
                # apart from the comparison with the baseline: the other columns keep their cells
                problem = self.moved(everything, t)
                if problem:
                    self.start = time.time()
                    self.record(self.place.unit, '%s > hide %s, other columns' % (self.place.name, label), key, problem)
        self.step('show all columns again', lambda: self.choose_columns(key, lambda label: True))

    @staticmethod
    def moved(before, after):
        """what is wrong with the columns that are left when one is hidden, or None"""
        # a column without a title is named by its place
        old, new = [[re.sub(r'^column \d+$', '', c) for c in t['columns']] for t in (before, after)]
        if len(old) != len(new) + 1:
            return '%d columns less' % (len(old) - len(new))
        gone = next((n for n, c in enumerate(new) if c != old[n]), len(new))
        rows = [r[:gone] + r[gone + 1:] for r in before['rows'] if len(r) == len(old)]
        if before['sorted'] != after['sorted']:
            # the column that gave the order is the hidden one: the same rows if all are shown
            if before['pages'] > 1:
                rows = after['rows'] if old[:gone] + old[gone + 1:] == new else []
            elif sorted(rows, key=str) == sorted(after['rows'], key=str):
                rows = after['rows']
        return None if old[:gone] + old[gone + 1:] == new and rows == after['rows'] else 'other cells than before'

    def collisions(self):
        """the checkbox above a table that adds the column with the collisions"""
        form = self.place.key.rsplit(':', 1)[0]
        for c in [c for c in self.js('list', 'collisions') if c.rsplit(':', 1)[0] == form]:
            self.step('collisions shown', lambda: self.lane.click('collisions', c))

    def sorts_and_filters(self):
        seen = collections.defaultdict(list)

        def look(t):
            for r in t['rows'] if t and t['simple'] else []:
                for c, text in zip(t['columns'], r):
                    # not what the run itself has added
                    if '<' in self.run.normalise(text, True) and '<' not in text:
                        text = ''
                    seen[c].append(text)
            return t
        look(self.state)
        several = self.state['pages'] > 1
        for c in self.state['sortable']:
            look(self.step('sort ' + c, lambda: self.sort(c)))
            look(self.step('sort %s again' % c, lambda: self.sort(c)))
        if several:
            self.paging('sorted', look)
        total = self.total(self.state)
        best = None
        for c in self.state['texts']:
            tried = []
            for text in self.texts(seen[c]):
                t = self.step('filter %s, text %d' % (c, len(tried) + 1), lambda: self.enter(c, text), entered=text)
                tried.append(text)
                if t and 0 < self.total(t) < total:
                    if not best or self.total(t) > best[0]:
                        best = self.total(t), c, text, None
                    break
            else:
                self.step('filter %s, no match' % c, lambda: self.enter(c, NOTHING))
            self.step('filter %s, empty' % c, lambda: self.enter(c, ''))
        for c in self.state['filters']:
            texts = self.choices('columnfilter', c)
            for n, text in list(enumerate(texts))[1:] + [(0, texts[0])] if texts else []:
                t = self.step('filter %s, choice %d' % (c, n), lambda: self.choose('columnfilter', c, n), entered=text)
                if t and n and 0 < self.total(t) < total and (not best or self.total(t) > best[0]):
                    best = self.total(t), c, None, n
        if best:
            self.both(*best[1:])

    def both(self, column, text, n):
        """a filter, then a sort and the pages, which keep it"""
        def set():
            return self.enter(column, text) if text is not None else self.choose('columnfilter', column, n)
        t = self.step('filtered by ' + column, set, entered=text)
        for c in [c for c in self.state['sortable'] if c != column][:1] + [c for c in self.state['sortable'] if c == column]:
            self.step('filtered by %s, sort %s' % (column, c), lambda: self.sort(c))
            self.step('filtered by %s, sort %s again' % (column, c), lambda: self.sort(c))
        if t and t['pages'] > 1:
            self.paging('filtered')
        if self.place.key in self.js('list', 'columnsdialog'):
            # hiding columns removes the filters: the one of a hidden column could not be removed any more
            self.step('filtered, columns saved', lambda: self.choose_columns(self.place.key, lambda label: True))
        else:
            self.step('filtered, filter removed', lambda: self.enter(column, '') if text is not None else self.choose('columnfilter', column, 0))

    def paging(self, what, look=lambda t: t):
        look(self.step(what + ', next page', lambda: self.page_to('next')))
        if self.js('table', self.place.key)['pages'] > 2:
            look(self.step(what + ', last page', lambda: self.page_to('last')))
        look(self.step(what + ', first page', lambda: self.page_to('first')))
        t = self.js('table', self.place.key)
        if len(t['perPageChoices']) > 1:
            # the next larger one
            n = (t['perPageChoices'].index(t['perPage']) + 1) % len(t['perPageChoices'])
            self.step('%s, %s rows per page' % (what, t['perPageChoices'][n]), lambda: self.js('choose', 'perpage', self.place.key, n))
            self.step('%s, %s rows per page again' % (what, t['perPage']), lambda: self.js('choose', 'perpage', self.place.key, t['perPageChoices'].index(t['perPage'])))

    @staticmethod
    def total(t):
        return int(t['count']) if (t['count'] or '').isdigit() else len(t['rows']) + 1000 * (t['pages'] - 1)

    @staticmethod
    def texts(values):
        """texts to filter by, from the cells of the column: a whole value, its beginning, a part. The value is one that not all rows have"""
        count = collections.Counter(v for v in values if v and not v.startswith('['))
        if not count:
            return []
        value = min(count, key=lambda v: (count[v] == len(values), count[v] == 1, count[v], v))
        words = [w for w in re.findall(r'[^\s,;()\[\]]+', value) if len(w) > 1]
        return list(dict.fromkeys([value] + words[:1] + sorted(words[1:], key=lambda w: -len(w))[:1] + [value[1:4].strip()] * (len(value) > 4)))[:ATTEMPTS]


def choose_places(found):
    """of the places with the same table the one with the most rows, and those with other columns; in the order they were found"""
    groups = collections.OrderedDict()
    for p in found:
        groups.setdefault(p.same(), []).append(p)
    result = []
    for places in groups.values():
        columns = set()
        for p in sorted(places, key=lambda p: -p.rows()):
            if set(p.state['columns']) - columns:
                columns |= set(p.state['columns'])
                result.append(p)
    return result


# report: the columns of the .xhtml files, and what a run has done with them

RESOURCES = os.path.join(views_module.WEBAPP, '..', 'resources', 'org', 'phoenixctms', 'ctsms', 'web')


def labels():
    """the English texts of all modules, by the expression that shows them, e.g. triallabels.visit_list_title_column"""
    result = {}
    for path in glob.glob(os.path.join(RESOURCES, '**', 'labels.properties'), recursive=True):
        module = os.path.relpath(os.path.dirname(path), RESOURCES)
        with open(path, encoding='utf-8') as f:
            for line in f:
                m = re.match(r'\s*([\w.]+)\s*=\s*(.*)', line)
                if m:
                    result[('' if module == '.' else module) + 'labels.' + m.group(1)] = re.sub(r'\\u([0-9a-fA-F]{4})', lambda u: chr(int(u.group(1), 16)), m.group(2)).replace('\\', '').strip()
    return result


def defined():
    """the columns with sortBy or filterBy, as the .xhtml files have them: of a table, or (table None) of a file that tables include"""
    texts, result, values = labels(), [], {}
    parsed = {}
    for folder, _, files in os.walk(views_module.WEBAPP):
        for f in files:
            if f.endswith('.xhtml'):
                name = os.path.relpath(os.path.join(folder, f), views_module.WEBAPP).replace(os.sep, '/')
                with open(os.path.join(folder, f), encoding='utf-8') as x:
                    parsed[name] = list(views_module.tags(x.read()))
    for tags in parsed.values():
        for _, tag, a, _ in tags:
            if tag == 'ui:param' and a.get('name', '').endswith('ColumnLabel'):
                # the title is a parameter of the file
                values.setdefault(a['name'], []).append(a.get('value', ''))

    def text(expression):
        """the texts a title can have"""
        m = re.fullmatch(r'#\{([\w.]+)\}', expression or '')
        return [texts.get(m.group(1), m.group(1))] if m and m.group(1) not in values else [t for v in values[m.group(1)] for t in text(v)] if m else [expression or '']
    for name, tags in sorted(parsed.items()):
        tables, column = [], None
        for closing, tag, a, single in tags:
            if tag in ('p:dataTable', 'p:treeTable'):
                if closing:
                    tables.pop()
                elif not single:
                    tables.append(a.get('id'))
            elif tag in ('p:column', 'p:columns'):
                column = None
                if not closing and ('sortBy' in a or 'filterBy' in a):
                    column = dict(file=name, table=tables[-1] if tables else None, titles=text(a['headerText']) if 'headerText' in a else None, sort='sortBy' in a, filter='filterBy' in a, rendered=a.get('rendered'))
                    result.append(column)
            elif column is not None and column['titles'] is None and tag in ('h:outputText', 'p:selectOneMenu') and not closing and 'value' in a:
                column['titles'] = [a.get('id', '?')] if tag == 'p:selectOneMenu' else text(a['value'])
    return result


def has_id(column, ident):
    """whether the table of the column can have this id; a part of it can be an expression"""
    return column['table'] is not None and re.fullmatch('.*'.join(re.escape(x) for x in re.split(r'#\{.*?\}', column['table'])), ident)


SORTED, FILTERED = ('not reached', 'no rows', 'one order only', 'checked'), ('not reached', 'no rows', 'all or nothing', 'checked')


def report(folder):
    views = views_module.parse()
    with open(os.path.join(folder, 'run.json'), encoding='utf-8') as f:
        run = json.load(f)
    steps = collections.OrderedDict()
    with open(os.path.join(folder, 'steps.jsonl'), encoding='utf-8') as f:
        for line in f:
            s = json.loads(line)
            steps[s['step']] = s
    known = defined()
    for c in known:
        c.update(sorted=0, filtered=0, where=None, places=0)
    unknown = []

    def cells(step, column):
        t = steps.get(step, {}).get('table') or {}
        if 'rows' not in t or column not in t['columns']:
            return None
        n = t['columns'].index(column)
        return [r[n] if n < len(r) else None for r in t['rows']], t
    for place in run['tables']:
        name, view = place['name'], place['view']
        files = views_module.closure(views, view)
        ident = place['key'].split(':')[-1]
        owners = {c['file'] for c in known if c['file'] in files and has_id(c, ident)}
        own = [c for c in known if c['file'] in owners and has_id(c, ident)]
        parts = set().union(*[set(views[f]['includes']) for f in owners]) if owners else set()
        own += [c for c in known if c['table'] is None and c['file'] in parts]
        everything = (steps.get(name + ' > show all columns') or steps.get(name + ' > show all columns again') or steps.get(name) or {}).get('table') or {}
        total = int(everything['count']) if (everything.get('count') or '').isdigit() else len(everything.get('rows', []))
        for column in everything.get('columns', []):
            sortable, filterable = column in place['sortable'] or name + ' > sort ' + column in steps, any(s.startswith('%s > filter %s, ' % (name, column)) for s in steps)
            if not sortable and not filterable:
                continue
            title = re.sub(r' #\d+$', '', column)
            match = [c for c in own if title in c['titles']]
            if not match:
                unknown.append('%s: %s' % (name, column))
                continue
            up, down = cells(name + ' > sort ' + column, column), cells('%s > sort %s again' % (name, column), column)
            level = 1
            if up and down:
                level = 3 if up[0] != down[0] or up[1]['rows'] != down[1]['rows'] else 2
            found = [int(t['count']) if (t.get('count') or '').isdigit() else len(t.get('rows', [])) for s, t in ((s, x['table']) for s, x in steps.items() if re.fullmatch(re.escape('%s > filter %s, ' % (name, column)) + r'(text|choice) \d+', s))]
            for c in match:
                c['places'] += 1
                if c['sort'] and level > c['sorted']:
                    c.update(sorted=level, where=name)
                c['filtered'] = max(c['filtered'], 3 if any(0 < n < total for n in found) else 2 if found or total else 1)
    return known, unknown, run, steps


def main():
    sys.stdout.reconfigure(encoding='utf-8')
    a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    a.add_argument('run')
    a.add_argument('-o', '--output')
    o = a.parse_args()
    known, unknown, run, steps = report(o.run)
    out = ['# Columns checked: %s\n' % os.path.basename(os.path.normpath(o.run)), '%d tables, %d steps, %d with a problem.\n' % (len(run['tables']), len(steps), sum(1 for s in steps.values() if s['problem'])), '| | sortBy | filterBy |\n|---|---|---|']
    for n in (3, 2, 1, 0):
        out.append('| %s | %d | %d |' % (SORTED[n] if n != 2 else 'without effect in the test data', sum(c['sorted'] == n for c in known if c['sort']), sum(c['filtered'] == n for c in known if c['filter'])))
    for n in (0, 1, 2):
        rest = [c for c in known if c['sort'] and c['sorted'] == n or c['filter'] and c['filtered'] == n]
        out.append('\n## %s / %s: %d\n' % (SORTED[n], FILTERED[n], len(rest)) if SORTED[n] != FILTERED[n] else '\n## %s: %d\n' % (SORTED[n], len(rest)))
        groups = collections.OrderedDict()
        for c in rest:
            groups.setdefault((c['file'], c['table']), []).append('%s (%s%s)' % (' or '.join(dict.fromkeys(c['titles'])), ', '.join((['sort'] if c['sort'] and c['sorted'] == n else []) + (['filter'] if c['filter'] and c['filtered'] == n else [])), ', only if ' + c['rendered'] if c['rendered'] and n == 0 else ''))
        out += ['- %s, %s: %s' % (f, t or 'included columns', '; '.join(x)) for (f, t), x in groups.items()]
    if unknown:
        out.append('\n## Columns in the browser without one in the .xhtml files: %d\n' % len(unknown))
        out += ['- ' + u for u in unknown]
    text = '\n'.join(out) + '\n'
    if o.output:
        with open(o.output, 'w', encoding='utf-8') as f:
            f.write(text)
    print(text)


if __name__ == '__main__':
    main()
