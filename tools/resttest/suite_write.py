"""One entity of every kind: create, read, change, change with an old version, delete, read and delete again."""
from client import to_in


def run(s, doc):
    e = s.entities
    r = 'rest ' + s.run
    schemas = doc['components']['schemas']
    jobs = []

    def first(path):
        rows = s.peek(path)
        rows = rows if isinstance(rows, list) else rows['rows']
        return rows[0] if rows else None

    def entity(kind, source, change, reason=False, put='', **more):
        """create a copy of source (the answer of a GET) with the fields of more, then change it with the fields of change"""
        def work():
            schema = doc['paths']['/' + kind]['post']['requestBody']['content']['application/json']['schema']['$ref'].split('/')[-1]
            fields = schemas[schema]['properties']
            value = s.peek(source) if isinstance(source, str) else source()
            if value is None:
                s.fact('write: %s in the test data' % kind, False)
                return
            new = to_in(value, fields, drop=('id', 'version'))
            new.update(more)
            a = s.call('write: POST ' + kind, 'POST', '/' + kind, new)
            s.fact('write: %s created' % kind, a.ok)
            if not a.ok:
                return
            out = a.json()
            i = out['id']
            path = '/%s/%d' % (kind, i)
            has_get = any(p.split('{')[0] == '/%s/' % kind and p.count('/') == 2 and 'get' in o for p, o in doc['paths'].items())
            if has_get:
                s.get('write: GET new ' + kind, path)
            if change is not None:
                old = dict(new, id=i, version=out.get('version'))
                old.update(change)
                b = s.call('write: PUT ' + kind, 'PUT', '/' + kind + put, old)
                s.fact('write: %s changed' % kind, b.ok)
                s.call('write: PUT %s, old version' % kind, 'PUT', '/' + kind + put, old)
                s.call('write: PUT %s, unknown id' % kind, 'PUT', '/' + kind + put, dict(old, id=999999999))
                if has_get:
                    s.get('write: GET changed ' + kind, path)
            if reason:
                s.call('write: DELETE %s without a reason' % kind, 'DELETE', path)
                s.call('write: DELETE %s, mark' % kind, 'DELETE', path + '?reason=rest%20%C3%9C')
                s.call('write: DELETE %s, force' % kind, 'DELETE', path + '?force=true')
            else:
                s.call('write: DELETE ' + kind, 'DELETE', path)
            s.call('write: DELETE %s again' % kind, 'DELETE', path + ('?force=true' if reason else ''))
            if has_get:
                s.get('write: GET deleted ' + kind, path)
        jobs.append(work)

    def listed(path):
        return lambda: first(path)

    t, p, st = '/trial/%d' % e['trial'], '/proband/%d' % e['proband0'], '/staff/%d' % e['staff0']
    text = '\u00c4nderung \u0416 "q" <b> & \\ \U0001F600'
    entity('trial', t, {'title': text}, True, name=r, title='new', statusId=s.peek('/selectionset/initialtrialstatustypes')[0]['id'])
    entity('course', '/course/%d' % e['course0'], {'description': text}, True, name=r, precedingCourseIds=[])
    entity('inventory', '/inventory/%d' % e['inventory0'], {'name': r + text}, True, name=r)
    entity('staff', '/staff/%d' % e['staff1'], {'lastName': text}, True, lastName=r, parentId=None)
    entity('proband', p, {'comment': text}, True, lastName=r)
    entity('massmail', '/massmail/%d' % e['mail0'], {'description': text}, True, name=r)
    entity('inputfield', '/inputfield/%d' % e['field_integer'], {'comment': text}, True, name=r)
    entity('inputfieldselectionsetvalue', '/inputfieldselectionsetvalue/%d' % e['value_autocomplete_A'], {'name': text}, True, fieldId=e['field_autocomplete'], name=r, value='v' + s.run, preset=False)
    entity('inputfieldunit', '/inputfieldunit/%d' % e['unit1'], None, True, name='u' + s.run, value='u' + s.run)
    entity('ecrf', '/ecrf/%d' % e['ecrf1'], {'title': text}, True, name=r)
    entity('ecrffield', '/ecrffield/%d' % e['ecrf1_integer'], {'comment': text}, True, ecrfId=e['ecrf5'], position=900, ref='r' + s.run, jsVariableName='r' + s.run, jsValueExpression=None, jsOutputExpression=None)
    entity('inquiry', '/inquiry/%d' % e['inquiry_integer'], {'comment': text}, True, position=900, ref='r' + s.run, jsVariableName='r' + s.run, jsValueExpression=None, jsOutputExpression=None)
    entity('visit', '/visit/%d' % e['visit0'], {'description': text}, title=r, token='v' + s.run)
    entity('probandgroup', '/probandgroup/%d' % e['group0'], {'description': text}, title=r, token='g' + s.run)
    entity('visitscheduleitem', '/visitscheduleitem/%d' % e['item0'], {'comment': text}, token='i' + s.run)
    entity('probandlistentrytag', '/probandlistentrytag/%d' % e['tag0'], {'comment': text}, position=900, ref='r' + s.run, jsVariableName='r' + s.run, jsValueExpression=None, jsOutputExpression=None, stratification=False, randomize=False)
    entity('teammember', listed(t + '/list/teammember'), {'notifyOther': True}, staffId=e['staff4'])
    entity('probandaddress', listed(p + '/list/probandaddress'), {'cityName': text}, wireTransfer=False)
    entity('probandcontactdetailvalue', listed(p + '/list/probandcontactdetailvalue'), {'comment': text}, notify=False)
    entity('staffaddress', listed(st + '/list/staffaddress'), {'cityName': text}, cv=False, afnus=False)
    entity('staffcontactdetailvalue', listed(st + '/list/staffcontactdetailvalue'), {'comment': text}, notify=False)
    entity('bankaccount', '/bankaccount/%d' % e['bank00'], {'bankName': text}, active=False)
    # GET /selectionset/journalcategories cannot be used, it does not know how to read its parameter module: an entry made by hand
    journal_category = next(x['category']['id'] for x in s.peek(t + '/journal?s=500&a=id')['rows'] if x.get('category'))
    entity('journal', listed(t + '/journal'), {'comment': text}, title=r, comment='new', categoryId=journal_category)
    entity('link', listed(t + '/links'), {'title': text}, title=r)
    entity('probandlistentry', '/probandlistentry/%d' % e['entry0'], {'rating': 2}, put='?randomize=false', probandId=e['proband7'], position=900, groupId=None)
    entity('moneytransfer', listed(p + '/list/moneytransfer'), {'comment': text})
    entity('signupinstance', lambda: {'settings': '{}'}, {'name': 'rest2-' + s.run}, name='rest-' + s.run)
    entity('massmailrecipient', listed('/massmail/%d/list/massmailrecipient' % e['mail0']), None, massMailId=e['mail1'])

    def search():
        v = s.peek('/search/%d' % e['criteria_trial'])
        criteria = to_in(v, schemas['CriterionInVOWrapper']['properties'], drop=('id', 'version', 'criterions'))
        criteria.update(label=r, loadByDefault=False)
        criterions = [to_in(c, schemas['CriterionInVO']['properties'], drop=('id', 'version')) for c in v['criterions']]
        body = dict(criteria, criterions=criterions)
        for module in ('trial', 'proband', 'inventory', 'staff', 'course', 'user', 'inputfield', 'department'):
            own = s.peek('/search/%d' % e['criteria_' + module])
            cs = [to_in(c, schemas['CriterionInVO']['properties'], drop=('id', 'version')) for c in own['criterions']]
            s.call('write: search %s' % module, 'POST', '/search/%s/search?s=5' % module, {'module': own['module'], 'criterions': cs})
        a = s.call('write: POST search', 'POST', '/search', body)
        s.fact('write: search created', a.ok)
        if a.ok:
            i = a.json()['id']
            body = dict(body, id=i, version=a.json()['version'], label=r + ' 2')
            s.call('write: PUT search', 'PUT', '/search', body)
            s.call('write: DELETE search', 'DELETE', '/search/%d?force=true' % i)
    jobs.append(search)

    def status():
        path = '/ecrfstatusentry/%d/%d?visit_id=%d' % (e['write_entry'], e['ecrf1'], e['visit0'])
        s.get('write: eCRF status before', path)
        s.call('write: eCRF status of another trial', 'POST', path)
        s.call('write: DELETE values of another trial', 'DELETE', path.replace('?', '/ecrffieldvalues?'))
    jobs.append(status)
    for job in jobs:
        job()  # one after the other: they share notifications, and deleting those at the same time fails now and then
