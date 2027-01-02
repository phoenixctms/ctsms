"""Opens every page and tab of the application in a headless browser and records what it finds.

  py walk.py <run folder> --url https://192.168.1.158 [--lanes 3] [--passes pages,widgets,write,columns] [--only <regex>]

Passes: pages (every page, every tab of the entity pages, nested tabs), widgets (dialogs, tables, pickers and menus of the
same pages), write (add, change and delete rows of throw-away entities), columns (every column of every table, columns.py;
not among the default passes). Restore the test data before every run
(vm/restore.sh). The run folder gets steps.jsonl (one line per step), run.json and shots/. compare.py compares two runs.
"""
import argparse
import base64
import datetime
import json
import os
import queue
import re
import ssl
import threading
import time
import traceback
import urllib.request

import cdp
import columns
import views as views_module

HERE = os.path.dirname(os.path.abspath(__file__))
# the address parameter of the entity pages and the entities to open (names of data/entities.json), the first with all tabs
ENTITIES = {
    'trial/trial.xhtml': ('trialid', ['trial']), 'proband/proband.xhtml': ('probandid', ['proband0']), 'staff/staff.xhtml': ('staffid', ['staff0']), 'course/course.xhtml': ('courseid', ['course0']),
    'inventory/inventory.xhtml': ('inventoryid', ['inventory0']), 'massmail/massMail.xhtml': ('massmailid', ['mail0']), 'user/user.xhtml': ('userid', ['user']), 'inputfield/inputField.xhtml': ('inputfieldid', ['field_select_one_dropdown']),
    'department/department.xhtml': ('departmentid', ['department'])}
# more entities of which single tabs differ: page, entity, tab
MORE = [('trial/trial.xhtml', 'codes_trial', t) for t in ('trialmain', 'randomizationlists', 'probandlistentries')] + [
    ('proband/proband.xhtml', 'animal', 'probandmain'), ('staff/staff.xhtml', 'organisation', 'staffmain'), ('course/course.xhtml', 'course1', 'admincourseparticipationstatus'), ('user/user.xhtml', 'walk_user', 'authtokens'),
    ('inputfield/inputField.xhtml', 'field_integer_unit', 'inputfieldunit')]
# pages that need an address parameter to show something; <page>: [(name, parameters)]
PARAMETERS = {
    'shared/ecrfSection.xhtml': [('with entity', 'issueid=%(issue0)s')], 'shared/teamMemberPicker.xhtml': [('with entity', 'trialid=%(trial)s')]}
# a picker is a popup that knows the field it picks for; without that it is an incomplete search page
PICK = 'picktargetfield=field&picktargetlabel=label'
SEARCHES = {'inventory/inventorySearch.xhtml': 'inventory', 'staff/staffSearch.xhtml': 'staff', 'course/courseSearch.xhtml': 'course', 'trial/trialSearch.xhtml': 'trial', 'proband/probandSearch.xhtml': 'proband',
            'inputfield/inputFieldSearch.xhtml': 'inputfield', 'user/userSearch.xhtml': 'user', 'massmail/massMailSearch.xhtml': 'massmail', 'department/departmentSearch.xhtml': 'department',
            'shared/inventoryPicker.xhtml': 'inventory', 'shared/staffPicker.xhtml': 'staff', 'shared/coursePicker.xhtml': 'course', 'shared/trialPicker.xhtml': 'trial', 'shared/probandPicker.xhtml': 'proband',
            'shared/inputFieldPicker.xhtml': 'inputfield', 'shared/userPicker.xhtml': 'user', 'shared/massMailPicker.xhtml': 'massmail'}
# sort before page: PrimeFaces 17 goes back to the first page with a sort, 3.3.1 stays on the page (intended difference)
WIDGETS = ['legend', 'submenu', 'button', 'menu', 'date', 'autocomplete', 'select', 'collisions', 'expand', 'sort', 'page', 'filter', 'calendar', 'event', 'dialog']
# write pass: page, entity, tab, fields of the tab form (None: the first choice of a menu), the field changed afterwards
WRITE = [
    ('trial/trial.xhtml', 'write_trial', 'visits', 'visit_form', [('visittype', None), ('visittoken', 'W1'), ('visittitle', '')]),
    ('trial/trial.xhtml', 'write_trial', 'trialtags', 'trialtag_form', [('trialTag', None), ('tagValue', '')]),
    ('trial/trial.xhtml', 'write_trial', 'trialhyperlinks', 'trialhyperlink_form', [('hyperlinkcategory', None), ('hyperlinkurl', 'http://example.org/walk'), ('hyperlinktitle', '')]),
    ('proband/proband.xhtml', 'proband7', 'probandtags', 'probandtag_form', [('probandTag', None), ('tagValue', '')]),
    ('staff/staff.xhtml', 'staff4', 'stafftags', 'stafftag_form', [('staffTag', None), ('tagValue', '')]),
    ('inventory/inventory.xhtml', 'inventory2', 'inventorymaintenance', 'inventorymaintenance_form', [('maintenancetype', None), ('maintenancedate', '2027-03-01'), ('maintenancetitle', '')]),
    ('course/course.xhtml', 'course2', 'coursejournal', 'coursejournal_form', [('journaltitle', '')]),
    ('massmail/massMail.xhtml', 'mail1', 'massmailjournal', 'massmailjournal_form', [('journaltitle', '')]),
    ('user/user.xhtml', 'write_user', 'userjournal', 'userjournal_form', [('journaltitle', '')]),
    ('inputfield/inputField.xhtml', 'write_field', 'inputfieldselectionsetvalue', 'inputfieldselectionsetvalue_form', [('selectionsetvaluevalue', 'w1'), ('selectionsetvaluename', '')])]
# proposed for a new field: another one each time
REFERENCE = re.compile(r'^[0-9a-f]{8}$')
NUMBER = re.compile(r'(?<![\w.-])\d{6,9}(?![\w-]|\.\d)')
STAMP = re.compile(r'\b(\d{4})-(\d\d)-(\d\d) (\d\d):(\d\d)(:\d\d)?')


class Stuck(Exception):
    """a page that has to be opened for the next step does not come to rest"""


class Unit:
    """a page to open: name (key of its steps), address, the tab that has to be shown"""

    def __init__(self, view, name, parameters='', tab=None):
        self.view, self.name, self.tab = view, name, tab
        self.path = '/' + view.replace('.xhtml', '.jsf') + ('?' + parameters if parameters else '')


def plan(views, ids):
    units = []
    for view in views_module.pages(views):
        name = view.replace('.xhtml', '')
        tabs = views_module.entity_tabs(views, view)
        if view in ENTITIES:
            parameter, keys = ENTITIES[view]
            units.append(Unit(view, name + ' new'))
            units += [Unit(view, '%s %s' % (name, t), '%s=%s&tab=%d' % (parameter, ids[keys[0]], n), t) for n, t in enumerate(tabs)]
            units += [Unit(view, '%s %s %s' % (name, k, t), '%s=%s&tab=%d' % (parameter, ids[k], tabs.index(t)), t) for v, k, t in MORE if v == view]
            if view.startswith('inputfield/'):
                # the preview of a field of every type
                units += [Unit(view, '%s %s inputfielddummy' % (name, k), '%s=%s&tab=%d' % (parameter, i, tabs.index('inputfielddummy')), 'inputfielddummy') for k, i in sorted(ids.items()) if k.startswith('field_')]
        elif len(tabs) > 4:
            raise SystemExit('%s has tabs but no entry in ENTITIES' % view)
        else:
            pick = PICK if view.endswith('Picker.xhtml') else ''
            units.append(Unit(view, name, pick))
            units += [Unit(view, name + ' ' + n, '&'.join(filter(None, (pick, p % ids)))) for n, p in PARAMETERS.get(view, [])]
            if view in SEARCHES:
                units.append(Unit(view, name + ' saved', '&'.join(filter(None, (pick, 'criteriaid=%s' % ids['criteria_' + SEARCHES[view]])))))
    # opening the login page ends the session: the login after that writes to the journal of the user, so before all else
    return sorted(units, key=lambda u: u.name != 'login')


class Run:

    def __init__(self, folder, url, clock, last_id=None):
        self.folder, self.url, self.clock, self.lock = folder, url, clock, threading.Lock()
        os.makedirs(os.path.join(folder, 'shots'), exist_ok=True)
        self.out = open(os.path.join(folder, 'steps.jsonl'), 'w', encoding='utf-8')
        self.names, self.start, self.count, self.version, self.last_id = {}, self.now(), 0, None, last_id

    def now(self):
        """the clock of the server"""
        return datetime.datetime.fromtimestamp(time.time() + self.clock, datetime.timezone.utc).replace(tzinfo=None)

    def normalise(self, text, exact=False):
        """
        A point in time during the run becomes <now>, the same time on another day <now-14d> (default periods of searches
        begin so many days before now). The clock of the server is the same in every run, apart from that.
        exact: a full hour stays; in the cells of a table it is a time of the test data, whatever the hour of the run.
        The id of a row the run has added itself becomes <new id>: the lanes take them from one sequence, in any order.
        """
        first, last = self.start - datetime.timedelta(minutes=5), self.now() + datetime.timedelta(minutes=1)

        def f(m):
            t = datetime.datetime(*(int(x) for x in m.groups()[:5]))
            days = (t.date() - first.date()).days
            if exact and not t.minute or not first <= t - datetime.timedelta(days=days) <= last:
                return m.group()
            return '<now%+dd>' % days if days else '<now>'
        text = STAMP.sub(f, re.sub(r'^Logout in [\d:]+ - ', '', text))
        return NUMBER.sub(lambda m: '<new id>' if 0 < int(m.group()) - self.last_id < 100000 else m.group(), text) if self.last_id else text

    def record(self, step):
        with self.lock:
            n = self.names[step['step']] = self.names.get(step['step'], 0) + 1
            if n > 1:
                step['step'] += ' #%d' % n
            self.count += 1
            self.out.write(json.dumps(step, ensure_ascii=False) + '\n')
            self.out.flush()


class Lane:
    """a browser with a login of its own that works through units"""

    def __init__(self, run, browser, user, password):
        self.run, self.user, self.password = run, user, password
        clock = 'window.__clock=%d;(function(){var D=Date,o=window.__clock;function F(){if(!(this instanceof F))return new D(D.now()+o).toString();var a=[].slice.call(arguments);return a.length?new (Function.prototype.bind.apply(D,[null].concat(a)))():new D(D.now()+o);}F.prototype=D.prototype;F.now=function(){return D.now()+o};F.parse=D.parse;F.UTC=D.UTC;window.Date=F;})();' % (run.clock * 1000)
        self.page = browser.page(scripts=[clock] + [open(os.path.join(HERE, f), encoding='utf-8').read() for f in ('adapter.js', 'collect.js')])

    def js(self, function, *arguments):
        return self.page.evaluate('pagewalk.%s(%s)' % (function, ','.join(json.dumps(a) for a in arguments)))

    def settle(self):
        return self.page.wait('window.pagewalk?pagewalk.busy():"no page"')

    def login(self):
        self.page.navigate(self.run.url + '/login.jsf')
        self.settle()
        for field, text in (('username', self.user), ('password', self.password)):
            self.page.evaluate('document.getElementById("login_form:%s").focus()' % field)
            self.page.type(text)
        self.click('action', self.page.evaluate('document.getElementById("login_form:login_button").textContent.trim()'))
        self.settle()
        where = self.page.evaluate('location.pathname')
        if 'login' in where:
            raise SystemExit('login failed: %s' % self.js('state')['messages'])
        self.run.version = self.js('state')['version']

    def click(self, kind, key):
        """a real mouse click; returns what is wrong, or None"""
        p = self.js('point', kind, key)
        if not p:
            return 'not found'
        self.page.mouse(p['x'], p['y'])
        return 'covered by ' + p['covered'] if p['covered'] else None

    def step(self, name, unit, action=None, shot=True, extra=None, check=None):
        """Does action (opens the page of the unit without one) and records the state of the page. action returns what went wrong; check is called when the page has settled and returns (problem, lines to record)"""
        t, problem, lines = time.time(), None, []
        try:
            if action:
                problem = action()
            else:
                self.page.navigate(self.run.url + unit.path)
            busy = self.settle()
            if busy:
                problem = problem or 'not at rest after 30 s: %s' % busy
            ms = int((max(self.page.last, t) - t) * 1000)
            if check:
                p, lines = check()
                problem = problem or p
            state = self.js('state')
            if '/login.jsf' in state['url'] and 'login' not in unit.path:
                problem = 'login page shown: the session is lost'
            if unit.tab and not action and not self.js('tabOpen', 'tabView:' + unit.tab):
                problem = problem or 'tab not shown'
        except (RuntimeError, TimeoutError) as e:
            problem, state, ms = problem or 'walk: %s' % e, dict(url='', title='', text=[], icons=[], values={}, ids=[], messages=[]), int((time.time() - t) * 1000)
        errors = self.page.take_errors()
        dialogs, self.page.dialogs = self.page.dialogs, []
        name = '%s' % name
        step = dict(step=name, view=unit.view, ms=ms, problem=problem, errors=errors, alerts=dialogs, messages=state['messages'], title=state['title'], url=re.sub(r'^.*?(/[^/]*/[^/?]*)?(\?|$).*', r'\1', state['url']), shown=lines or [],
                    text=[self.run.normalise(x) for x in state['text']], icons=state['icons'], values={k: REFERENCE.sub('<ref>', v) if k.endswith('Ref') else self.run.normalise(v) for k, v in state['values'].items()}, ids=state['ids'])
        if shot or problem or errors:
            step['shot'] = re.sub(r'[^\w.-]+', '_', name)[:110] + '_%d.webp' % (abs(hash(name)) % 10000)
            try:
                self.page.screenshot(os.path.join(self.run.folder, 'shots', step['shot']))
            except (RuntimeError, TimeoutError):
                del step['shot']
        self.run.record(step)
        return step

    def open(self, unit):
        """opens the page of the unit without a step"""
        self.page.navigate(self.run.url + unit.path)
        busy = self.settle()
        if busy:
            raise Stuck('not at rest after 30 s: %s' % busy)
        self.page.take_errors()

    def enter(self, field, text):
        """enters a text into a field, or takes the first choice of a menu (None); returns what is wrong, or None"""
        if text is None:
            problem = self.click('menu', field)
            self.settle()
            if not problem:
                problem = self.click('item', next((x for x in self.js('list', 'item') if x), ''))
            self.settle()
            return problem and '%s: %s' % (field, problem)
        if not self.js('field', field):
            return field + ' not found'
        self.page.type(text)
        self.page.key('Tab', 9)
        self.settle()

    def nested(self, unit, name, main, done, clicks=()):
        """clicks the tabs of the tab views within the page; main: those of the page itself (have an own unit)"""
        for key in self.js('list', 'tab'):
            if key in done or key in main:
                continue
            done.add(key)
            n = '%s > tab %s' % (name, key.replace('tabView:', ''))
            s = self.step(n, unit, lambda: self.click('tab', key), check=lambda: (None if self.js('tabOpen', key) else 'tab not shown', []))
            if s['problem']:
                # e.g. a script error that blocks the ajax queue: what follows would only fail for the same reason
                self.open(unit)
            self.nested(unit, name, main, done)

    def pages(self, unit, main):
        self.step(unit.name, unit)
        self.nested(unit, unit.name, main, set())

    def widgets(self, unit, main):
        self.open(unit)
        address, later = self.page.evaluate('location.href'), []
        for kind in WIDGETS:
            for key in self.js('list', kind):
                if key not in self.js('list', kind):
                    # an action before has made the server render a part of the page again, with the fieldsets closed
                    self.open(unit)
                    for legend in self.js('list', 'legend') if kind != 'legend' else []:
                        self.click('legend', legend)
                        self.settle()
                before = self.js('list', kind)
                self.widget(unit, kind, key)
                if kind == 'select':
                    later.append((key, [k for k in self.js('list', kind) if k not in before]))
                if self.page.evaluate('location.href') != address or self.js('dialogs') or self.settle():
                    # the action has left the page (or a dialog does not close): the next one starts again
                    self.open(unit)
        # a row in a table that only the selection in another one shows, e.g. an eCRF of a proband
        for key, tables in later:
            for table in tables:
                self.open(unit)
                self.click('select', key)
                self.settle()
                self.step('%s > select %s then %s' % (unit.name, key.replace('tabView:', ''), table.replace('tabView:', '')), unit, lambda: self.click('select', table),
                          check=lambda: (None, ['row selected' if self.js('selected', table) else 'row not selected']))

    def widget(self, unit, kind, key):
        name = '%s > %s %s' % (unit.name, kind, key.replace('tabView:', ''))
        if kind in ('menu', 'date', 'button', 'submenu'):
            def check():
                shown = self.js('overlay', kind, key)
                return None if shown else 'nothing opened', shown
            self.step(name, unit, lambda: self.click(kind, key), shot=False, check=check)
            self.page.key('Escape', 27)
            self.page.park()
        elif kind in ('autocomplete', 'filter'):
            def type():
                if not self.js('focus', kind, key):
                    return 'not found'
                n = len(self.page.sent)
                self.page.type('a')
                # the request comes after the query delay of the component; without one the step shows an unchanged page
                end = time.time() + 2
                while len(self.page.sent) == n and time.time() < end:
                    self.page.pump(.05)
                return None if len(self.page.sent) > n else 'no request'
            self.step(name, unit, type, shot=False, check=(lambda: (None, self.js('overlay', kind, key))) if kind == 'autocomplete' else None)
            self.page.key('Escape', 27)
            self.open(unit)
        elif kind == 'dialog':
            n = self.js('dialogs')
            self.step(name, unit, lambda: self.click(kind, key), check=lambda: (None if self.js('dialogs') > n else 'dialog not shown', []))
            if self.js('dialogs') > n:
                self.step(name + ' close', unit, lambda: self.click('close', 'close'), shot=False, check=lambda: (None if self.js('dialogs') == n else 'dialog still shown', []))
        elif kind == 'expand':
            n, tabs = self.js('expanded'), set(self.js('list', 'tab'))
            self.step(name, unit, lambda: self.click(kind, key), check=lambda: (None if self.js('expanded') > n else 'row not expanded', []))
            # the tabs of the expanded row
            self.nested(unit, name, [], tabs)
            self.step(name + ' again', unit, lambda: self.click(kind, key), shot=False, check=lambda: (None if self.js('expanded') == n else 'row still expanded', []))
        else:
            self.step(name, unit, lambda: self.click(kind, key), shot=kind in ('select', 'calendar', 'event'))


def write(lane, unit, views, ids):
    """Saves the main tab of a write entity without a change; adds a row in some of its tabs, changes it and deletes it"""
    view, entity = unit
    name, tabs = view.replace('.xhtml', ''), views_module.entity_tabs(views, view)
    address = '%s=%s&tab=%%d' % (ENTITIES[view][0], ids[entity])
    unit = Unit(view, name, address % 0)
    lane.open(unit)
    lane.step('%s write save' % name, unit, lambda: lane.click('action', 'Save'))
    for tab, form, fields in [w[2:] for w in WRITE if w[1] == entity]:
        unit = Unit(view, name, address % tabs.index(tab))
        lane.open(unit)
        last = fields[-1][0]

        def count(text):
            return sum(text in row for row in lane.js('list', 'row'))

        def add():
            return next(filter(None, [lane.enter('tabView:%s:%s' % (form, f), 'walk row' if f == last else v) for f, v in fields]), None) or lane.click('action', 'Add')

        def change():
            return lane.enter('tabView:%s:%s' % (form, last), 'walk changed') or lane.click('action', 'Save')

        def select(text):
            return lane.click('row', next((row for row in lane.js('list', 'row') if text in row), text))

        def delete():
            problem = lane.click('action', 'Delete')
            lane.settle()
            if not problem and lane.js('dialogs'):
                problem = next((lane.click('action', b) for b in lane.js('list', 'action') if re.match('yes|ok|delete', b, re.I)), 'no button to confirm')
            return problem
        for what, action, text, rows in (('add', add, 'walk row', 1), ('select', lambda: select('walk row'), 'walk row', 1), ('change', change, 'walk changed', 1), ('select again', lambda: select('walk changed'), 'walk changed', 1), ('delete', delete, 'walk changed', 0)):
            if lane.step('%s write %s %s' % (name, tab, what), unit, action, check=lambda: (None if count(text) == rows else '%d rows with "%s"' % (count(text), text), []))['problem']:
                break


def server_clock(url, user, password):
    """Seconds the clock of Tomcat is ahead of this one. Apache in front of it answers with its own Date, so the time comes from a logon by the REST API, which returns the time of the last logon in UTC"""
    credentials = base64.b64encode(('%s:%s' % (user, password)).encode()).decode()
    request = urllib.request.Request(url + '/rest/tools/logon', data=b'', headers={'Authorization': 'Basic ' + credentials})
    t = time.time()
    with urllib.request.urlopen(request, timeout=60, context=ssl._create_unverified_context()) as r:
        now = datetime.datetime.strptime(json.load(r)['lastLogonAttemptTimestamp'], '%Y-%m-%d %H:%M:%S')
    return round(now.replace(tzinfo=datetime.timezone.utc).timestamp() - (t + time.time()) / 2)


def main():
    a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    a.add_argument('folder')
    a.add_argument('--url', required=True, help='of the VM with the build to walk and the test data, e.g. https://192.168.1.158')
    a.add_argument('--lanes', type=int, default=3)
    a.add_argument('--passes', default='pages,widgets,write')
    a.add_argument('--only', help='only units whose name matches')
    a.add_argument('--user', default='walk')
    a.add_argument('--password', default='walk-password')
    a.add_argument('--browser', help='path of Edge or Chrome')
    o = a.parse_args()
    if os.path.exists(os.path.join(o.folder, 'steps.jsonl')):
        raise SystemExit('%s has a run already' % o.folder)
    views = views_module.parse()
    ids = json.load(open(os.path.join(HERE, 'data', 'entities.json')))
    units = [u for u in plan(views, ids) if not o.only or re.search(o.only, u.name)]
    begin = time.time()
    run = Run(o.folder, o.url.rstrip('/'), server_clock(o.url.rstrip('/'), o.user, o.password), ids['last_id'])
    print('server time %s' % run.start.strftime('%Y-%m-%d %H:%M:%S'), flush=True)
    browsers = []
    passes, failures, tables = {}, [], []
    try:
        lanes = []
        for _ in range(min(o.lanes, len(units)) or 1):
            browsers.append(cdp.Browser(o.browser))
            lanes.append(Lane(run, browsers[-1], o.user, o.password))

        def tabs_of(u):
            return ['tabView:' + x for x in views_module.entity_tabs(views, u.view)] if u.view in ENTITIES else []

        def each(lanes, todo, work):
            """the lanes take one thing to do after the other"""
            def loop(lane):
                while not failures:
                    try:
                        u = todo.get_nowait()
                    except queue.Empty:
                        return
                    try:
                        work(lane, u)
                    except Stuck as e:
                        page = u if isinstance(u, Unit) else u.unit if isinstance(u, columns.Place) else Unit(u[0], u[0])
                        lane.step('%s > open again' % getattr(u, 'name', u[0] if isinstance(u, tuple) else ''), page, lambda: str(e))
                    except Exception:
                        failures.append('%s: %s' % (getattr(u, 'name', u), traceback.format_exc()))
            threads = [threading.Thread(target=loop, args=(lane,)) for lane in lanes]
            for x in threads:
                x.start()
            for x in threads:
                x.join()
        # one after the other: every login writes to the user
        for lane in lanes:
            lane.login()
        for name in o.passes.split(','):
            t, n, todo = time.time(), run.count, queue.Queue()
            places = []
            if name == 'columns':
                # all tables first, to take each where it has the most rows
                for u in units:
                    todo.put(u)
                each(lanes, todo, lambda lane, u: places.append((units.index(u), columns.Columns(lane).survey(u, tabs_of(u)))))
                todo = queue.Queue()
                chosen = columns.choose_places([p for _, found in sorted(places, key=lambda x: x[0]) for p in found])
                tables = [dict(name=p.name, view=p.unit.view, key=p.key, path=p.path, rows=p.rows(), columns=p.state['columns'], sortable=p.state['sortable'], filters=p.state['texts'] + p.state['filters']) for p in chosen]
                print('columns: %d tables, found in %d s' % (len(chosen), time.time() - t), flush=True)
            work_on = chosen if name == 'columns' else units if name != 'write' else list(dict.fromkeys(w[:2] for w in WRITE if not o.only or re.search(o.only, w[0])))
            def work(lane, u):
                if name == 'write':
                    write(lane, u, views, ids)
                elif name == 'columns':
                    columns.Columns(lane).table(u)
                else:
                    getattr(lane, name)(u, tabs_of(u))
            # the journal of a search page gets an entry with every search of its module: these tables first, as long as no other lane searches there
            search = [u for u in work_on if name == 'columns' and u.key.endswith(':journal_list') and u.unit.view in SEARCHES]
            for part in (search, [u for u in work_on if u not in search]):
                for u in part:
                    todo.put(u)
                each(lanes, todo, work)
            passes[name] = dict(seconds=round(time.time() - t), steps=run.count - n)
            print('%s: %d steps, %d s' % (name, passes[name]['steps'], passes[name]['seconds']), flush=True)
    finally:
        for b in browsers:
            b.close()
        run.out.close()
    json.dump(dict(url=o.url, started=str(run.start), seconds=round(time.time() - begin), primefaces=run.version, browser=browsers[0].version.get('Browser'), only=o.only, passes=passes, units=len(units), steps=run.count, known=sorted({i for v in views.values() for i in v['ids']}), aborted=failures, tables=tables), open(os.path.join(o.folder, 'run.json'), 'w'), indent=1)
    if failures:
        raise SystemExit('ABORTED\n' + '\n'.join(failures))


if __name__ == '__main__':
    main()
