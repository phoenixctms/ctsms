"""Every GET (and HEAD) operation of the API document and of the indexes the API gives of itself, with the ids of the test data."""
import json
import re

from client import query

WORKERS = 4
# the entities of the page walk's test data (tools/pagewalk/data/entities.json), by the first part of the path
ROOTS = {
    'course': ['course0', 'course1'], 'department': ['department'], 'ecrf': ['ecrf0', 'ecrf1'], 'ecrffield': ['ecrf0_file', 'ecrf0_select_one_dropdown'],
    'inputfield': ['field_sketch', 'field_select_one_dropdown', 'field_file'], 'inquiry': ['inquiry_file'],
    'inputfieldselectionsetvalue': ['value_autocomplete_A'], 'inputfieldunit': ['unit0'], 'inventory': ['inventory0', 'inventory1'],
    'massmail': ['mail0', 'mail1'], 'proband': ['proband0', 'proband1', 'animal'], 'probandgroup': ['group0'],
    'probandlistentry': ['entry0', 'entry1'], 'probandlistentrytag': ['tag0'], 'staff': ['staff0', 'staff1', 'organisation'],
    'trial': ['trial', 'codes_trial'], 'user': ['user', 'walk_user'], 'visit': ['visit0'], 'visitscheduleitem': ['item0', 'item1'],
    'search': ['criteria_proband', 'criteria_trial'], 'bankaccount': ['bank00'], 'probandliststatusentry': ['entrystatus'],
}
# a resource whose rows are named otherwise in the lists
LISTED_AS = {'link': 'links', 'file': 'files', 'job': 'jobs'}
# values for query parameters, by name
VALUES = {
    'from': '2026-06-01 00:00:00', 'to': '2027-12-31 00:00:00', 'limit': 5, 'sort': 'true', 'force': 'false', 'locale': 'de', 'bundle': 'inputfield',
    'active': 'true', 'activeSignup': 'false', 'active_signup': 'false', 'blank': 'false', 'done': 'false', 'load_all_js_values': 'true', 'mode': 'BLOCK', 'n': 4,
    'lastName': 'a', 'firstName': 'a', 'organisationName': 'PW', 'name': 'proband', 'index': 0, 'unassigned': 'true', 'paid': 'false',
}
IDS = {'trialId': 'trial', 'trial_id': 'trial', 'inquiry_trial_id': 'trial', 'departmentId': 'department', 'department_id': 'department', 'trial_department_id': 'department',
       'proband_department_id': 'department', 'probandId': 'proband0', 'proband_id': 'proband0', 'staffId': 'staff0', 'staff_id': 'staff0',
       'courseId': 'course0', 'inventoryId': 'inventory0', 'inventory_id': 'inventory0', 'ecrfId': 'ecrf0', 'ecrfFieldId': 'ecrf0_file', 'inquiryId': 'inquiry_file',
       'listEntryId': 'entry0', 'visit_id': 'visit0', 'visitId': 'visit0', 'tagId': 'tag0', 'inputFieldId': 'field_select_one_dropdown', 'massMailId': 'mail0',
       'userId': 'user', 'probandListEntryId': 'entry0', 'responsible_person_id': 'staff0'}
PAGING = [('sort asc', {'a': 'id', 's': 3, 'c': 'true'}), ('sort desc page 2', {'d': 'id', 's': 2, 'p': 2}), ('time zone', {'a': 'id', 's': 2, 'tz': 'America/New_York'})]


def run(s, doc):
    harvest = {}
    jobs = []
    # the lists first, they give the ids of the rows for the other operations
    index = s.peek('/')['index']
    for root, names in ROOTS.items():
        if '/%s/{id}/list/{resource}' % root not in doc['paths']:
            continue
        for path, method in sorted(s.peek('/%s/list' % root)['index'].items()):
            for i, name in enumerate(names):
                jobs.append(lambda path=path, method=method, name=name, i=i, root=root: lists(s, path, method, name, i == 0, harvest))
    for name, i in (('selectionset', 'selectionset'), ('tools complete', 'tools/complete')):
        for path, method in sorted(s.peek('/' + i)['index'].items()):
            params = {p: value(s, p, t) for p, t in method['query_params'].items() if p != 'auth'}
            params = {p: v for p, v in params.items() if v is not None}
            jobs.append(lambda path=path, params=params: s.get('GET %s %s' % (path, 'with parameters' if params else 'plain'), path + query(params)))
            jobs.append(lambda path=path: s.get('GET %s' % path, path))
    s.parallel(jobs, WORKERS)
    for root in ('trial', 'proband', 'staff', 'course', 'inventory', 'massmail', 'department'):
        for sub in ('files', 'links', 'jobs', 'journal'):
            if '/%s/{id}/%s' % (root, sub) in doc['paths']:
                rows = s.peek('/%s/%d/%s' % (root, s.entities[ROOTS[root][0]], sub)).get('rows', [])
                harvest.setdefault(sub, []).extend(r['id'] for r in rows)
    harvest['journal'] = sorted(harvest.get('journal', []))
    # all other operations
    jobs, pdfs = [], []
    for path, operations in sorted(doc['paths'].items()):
        for method in ('get', 'head'):
            if method in operations and '{resource}' not in path:
                # a PDF adds a journal entry, so they come last
                (pdfs if 'pdf' in path else jobs).extend(operation(s, path, method.upper(), operations[method], harvest))
    for service in index['services']:  # what the document leaves out
        for path, resource in service['resources'].items():
            if 'swagger' not in path and path not in doc['paths'] and '{resource}' not in path and any(m['verb'] == 'GET' for m in resource['methods']):
                jobs += operation(s, path, 'GET', {}, harvest)
    s.parallel(jobs, WORKERS)
    s.parallel(pdfs, WORKERS)
    s.fact('read: operations of swagger.json', operations_of(json.loads(s.get('GET /swagger.json', '/swagger.json').body)))
    s.fact('read: kinds of rows found', {k: len(v) for k, v in sorted(harvest.items())})


def lists(s, path, method, entity, first, harvest):
    name = 'GET %s %s' % (path, entity)
    p = re.sub(r'\{id[^}]*\}', str(s.entities[entity]), path)
    params = {k: value(s, k, t) for k, t in method['query_params'].items()}
    params = {k: v for k, v in params.items() if v is not None and k not in ('a', 'd', 'p', 's', 'c', 'tz', 'any_department', '*')}
    # without a parameter of a primitive type there is no answer but an error
    needed = {k: v for k, v in params.items() if method['query_params'][k][0].islower()}
    a = s.get(name, p + query(needed))
    if needed and first:
        s.get(name + ', no parameters', p)
    if a.ok and isinstance(a.json(), dict):
        with s.lock:
            harvest.setdefault(path.split('/')[-1], []).extend(r['id'] for r in a.json().get('rows', []) if isinstance(r, dict) and r.get('id'))
    if first:
        for n, x in PAGING:
            s.get('%s, %s' % (name, n), p + query(dict(needed, **x)))
        if params:
            s.get(name + ', filtered', p + query(params))


def value(s, name, kind):
    if name in IDS:
        return s.entities[IDS[name]]
    if name in VALUES:
        return VALUES[name]
    if kind in ('boolean', 'Boolean'):
        return 'true'
    if kind == 'String':
        return 'a'
    return None


def ids(s, path, harvest):
    """ids for the first parameter of the path: (name, id)"""
    root = path.split('/')[1]
    if '{beacon}' in path:
        kind, key = ('proband', 'proband0') if root == 'proband' else ('probandlistentry', 'entry0')
        return [(key, s.peek('/%s/%d' % (kind, s.entities[key]))['beacon'])]
    if '{id}' not in path and '{listEntryId}' not in path:
        return [('', None)]
    if '{listEntryId}' in path:
        return [(e, s.entities[e]) for e in ('entry0', 'entry2')]
    if path.startswith('/search/{module}'):
        return [('', None)]
    m = re.match(r'/search/(\w+)/\{id\}', path)
    if m:
        return [('criteria_' + m.group(1), s.entities['criteria_' + m.group(1)])]
    if root in ROOTS and ROOTS[root][0] in s.entities:
        return [(e, s.entities[e]) for e in ROOTS[root]]
    rows = sorted(set(harvest.get(LISTED_AS.get(root, root), [])))
    return [('%s row %d' % (root, i), x) for i, x in enumerate(rows[:3])] or [('missing', 999999999)]


def operation(s, path, method, op, harvest):
    """the calls of one operation: without parameters, with parameters, a list with paging, an id that does not exist"""
    jobs = []
    base = '%s %s' % (method, path)
    params = {p['name']: value(s, p['name'], {'boolean': 'boolean'}.get(p.get('schema', {}).get('type'), '')) for p in op.get('parameters', []) if p['in'] == 'query'}
    params = {k: v for k, v in params.items() if v is not None}

    def fill(x):
        r = re.sub(r'\{(id|beacon|listEntryId)(: [^/]*)?\}(?=/|$)', str(x), path)
        for p, v in (('{ecrfId}', s.entities['ecrf0']), ('{ecrfFieldId}', s.entities['ecrf0_file']), ('{trialId}', s.entities['trial']), ('{inquiryId}', s.entities['inquiry_file']),
                     ('{tagId}', s.entities['tag0']), ('{index}', 0), ('{module}', 'proband'), ('{bundle}', 'inputfield'), ('{locale}', 'de'), ('{method}', 'LOCAL'), ('{name}', 'none'),
                     ('{type:json|yaml}', 'json')):
            r = r.replace(p, str(v))
        return r

    found = ids(s, path, harvest)
    for name, x in found:
        n = (base + ' ' + name).strip()
        jobs.append(lambda n=n, x=x: s.call(n, method, fill(x)))
        if params:
            jobs.append(lambda n=n, x=x: s.call(n + ', with parameters', method, fill(x) + query(params)))
    if found[0][1] is not None:
        jobs.append(lambda: s.call(base + ', missing id', method, fill(999999999)))
        jobs.append(lambda: s.call(base + ', no id', method, fill('abc')))
    if op.get('x-page') or is_page(op):
        for n, x in PAGING:
            jobs.append(lambda n=n, x=x: s.call('%s, %s' % (base, n), method, fill(found[0][1]) + query(x)))
    return jobs


def is_page(op):
    return 'schemas/Page' in json.dumps(op.get('responses', {}))


def operations_of(doc):
    """method and path; where a path takes JSON and a form, OpenAPI needs a second path, with a slash at the end"""
    return sorted({'%s %s' % (m.upper(), p if p == '/' else p.rstrip('/')) for p, ms in doc['paths'].items() for m in ms})
