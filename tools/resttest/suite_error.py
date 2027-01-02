"""Calls that are wrong: body, content type, path, method, parameters."""
import re

JSON = {'Content-Type': 'application/json'}


def run(s, doc):
    e = s.entities
    jobs = []

    def call(name, *args, **more):
        jobs.append(lambda: s.call('error: ' + name, *args, **more))

    # the body, for every operation that takes JSON
    for path, operations in sorted(doc['paths'].items()):
        for m in ('post', 'put'):
            if m not in operations or 'multipart/form-data' in operations[m].get('requestBody', {}).get('content', {}):
                continue
            p = re.sub(r'\{(\w+)[^}]*\}', lambda x: {'module': 'proband'}.get(x.group(1), '999999999'), path)
            name = '%s %s' % (m.upper(), path)
            if not operations[m].get('requestBody'):
                call(name + ', not expected body', m.upper(), p, b'{"a": 1}', JSON)
                continue
            call(name + ', empty body', m.upper(), p, b'', JSON)
            call(name + ', null', m.upper(), p, b'null', JSON)
            call(name + ', invalid', m.upper(), p, b'{"id": 1, ', JSON)
            call(name + ', wrong kind', m.upper(), p, b'"text"', JSON)
            call(name + ', text/plain', m.upper(), p, b'{}', {'Content-Type': 'text/plain'})
            call(name + ', no content type', m.upper(), p, b'{}')
            call(name + ', no content type and no body', m.upper(), p, b'')
    # one entity in more detail
    for name, body in (('number for a text', b'{"name": 5, "departmentId": "x"}'), ('text for a number', b'{"departmentId": "abc"}'), ('object for a number', b'{"departmentId": {}}'),
                       ('array for an object', b'[]'), ('wrong date', b'{"start": "2027-13-45"}'), ('wrong enumeration value', b'{"statusId": 1, "randomization": "NONE"}'),
                       ('unknown field', b'{"nonsense": 1}'), ('two values', b'{} {}'), ('only spaces', b'  \n'), ('byte order mark', b'\xef\xbb\xbf{}'), ('invalid UTF-8', b'{"name": "\xff\xfe"}'),
                       ('UTF-16', '{}'.encode('utf-16')), ('comment', b'{/* c */}'), ('deep', b'[' * 2000), ('number too large', b'{"departmentId": 99999999999999999999999}')):
        call('POST /trial, ' + name, 'POST', '/trial', body, JSON)
    for name, kind in (('charset utf-8', 'application/json; charset=UTF-8'), ('charset latin-1', 'application/json; charset=ISO-8859-1'), ('unknown charset', 'application/json; charset=none'),
                       ('capitals', 'APPLICATION/JSON'), ('text/json', 'text/json'), ('+json', 'application/vnd.api+json'), ('form', 'application/x-www-form-urlencoded'), ('wildcard', '*/*'),
                       ('application/*', 'application/*'), ('nonsense', 'nonsense'), ('empty', ''), ('multipart', 'multipart/form-data; boundary=x')):
        call('POST /journal, content type ' + name, 'POST', '/journal', '{"title": "\u00dc"}'.encode(), {'Content-Type': kind})
        call('POST /search/proband/criteriontext, content type ' + name, 'POST', '/search/proband/criteriontext', 'proband.id = "\u00dc"'.encode(), {'Content-Type': kind})
    call('POST /trial, gzip', 'POST', '/trial', b'\x1f\x8b\x08\0', dict(JSON, **{'Content-Encoding': 'gzip'}))
    call('POST /trial, chunked', 'POST', '/trial', [b'{"na', b'me": 1}'], JSON)
    # paths
    t = '/trial/%d' % e['trial']
    for p in ('/nonsense', '/trial/', t + '/', t + '/nonsense', t + '/list', t + '/list/', t + '/list/nonsense', '/trial//%d' % e['trial'], '//trial', t + ';a=1', t + '/list;a=1/ecrf?sort=true',
              t + '/list/%65crf?sort=true', t + '/list/ecrf%2F?sort=true', t + '/list/ECRF?sort=true', '/TRIAL', '/trial/-1', '/trial/0', '/trial/1.5', '/trial/%20' + str(e['trial']), '/trial/+%d' % e['trial'],
              '/trial/99999999999999999999', '/trial/%00', '/trial/%C3%9C', '/trial/%DC', '/trial/%', '/..', '/trial/../user', '/trial/%2e%2e/user', '/application.wadl', '/application.wadl/xsd0.xsd',
              '/swagger', '/swagger.xml', '/swagger.json/', '/openapi.json', '', '/?a=1', '/index', '/selectionset/nonsense', '/tools/complete/nonsense', '/search/nonsense/facet', '/search/proband/facet',
              '/signupinstance/name/%C3%9C%20a%2Fb', '/inputfieldl10ntext/nonsense/de', '/inputfieldl10ntext/inputfield/nonsense', '/tools/authproviders/NONE', '/tools/authproviders/local',
              '/tools/file/%d' % e['last_id'], '/job/criteria/nonsense'):
        call('path ' + p, 'GET', p)
    # methods
    for p in ('/trial', t, t + '/list/ecrf', '/file', '/file/course', '/tools/login', '/ecrfstatusentry/%d/ecrfpdf' % e['entry0'], '/nonsense', '/swagger.json', '/'):
        for m in ('HEAD', 'OPTIONS', 'PATCH', 'TRACE', 'POST', 'PUT', 'DELETE', 'get', 'NONSENSE'):
            if m == 'DELETE' and p == t or m == 'POST' and p == '/tools/login':
                continue
            call('method %s %s' % (m, p), m, p, None if m in ('HEAD', 'OPTIONS', 'TRACE', 'DELETE', 'get') else b'{}', {} if m in ('HEAD', 'OPTIONS', 'TRACE', 'DELETE', 'get') else JSON)
    origin = {'Origin': 'https://other.example', 'Access-Control-Request-Method': 'PUT', 'Access-Control-Request-Headers': 'authorization, content-type'}
    for p in ('/trial', '/file', '/tools/login', '/nonsense'):
        call('CORS preflight ' + p, 'OPTIONS', p, None, origin, auth=False)
        call('CORS request ' + p, 'GET', p, None, {'Origin': 'https://other.example'})
    call('method override', 'POST', t, b'', {'X-HTTP-Method-Override': 'GET'})
    # query parameters
    for name, q in (('page size 0', 's=0'), ('page size -1', 's=-1'), ('page size text', 's=abc'), ('page 0', 'p=0'), ('page 999', 'p=999'), ('unknown sort field', 'a=nonsense'), ('sort by a path', 'a=trial.name'),
                    ('unknown filter', 'nonsense=1'), ('filter', 'name=PW'), ('filter with umlaut', 'name=%C3%9C'), ('filter latin-1', 'name=%DC'), ('filter with plus', 'name=a+b'),
                    ('filter twice', 'name=a&name=PW'), ('filter empty', 'name='), ('filter without value', 'name'), ('filter cut off', 'name=%'), ('unknown time zone', 'tz=nonsense'), ('time zone', 'tz=Asia/Tokyo'),
                    ('time zone empty', 'tz='), ('boolean text', 'active=maybe'), ('id text', 'trial.id=abc'), ('semicolon', 'a=id;s=1')):
        call('query, ' + name, 'GET', t + '/list/ecrf?sort=true&' + q)
    for name, p in (('boolean', '/proband/%d/inquiryvalues/pdf/head?blank=maybe' % e['proband0']), ('id', '/trial/signup?department_id=abc'), ('id empty', '/trial/signup?department_id='),
                    ('date', '/course/interval?from=yesterday&to=2027-01-01%2000:00:00'), ('date missing', '/course/interval'), ('enumeration', '/trial/%d/randomizationlist/generate?mode=NONSENSE&n=3' % e['trial']),
                    ('enumeration small', '/user/%d/permissionprofiles?profile_group=inventory_master' % e['user']), ('number too large', '/trial/%d/randomizationlist/generate?mode=BLOCK&n=99999999999' % e['trial']),
                    ('date T', '/course/interval?from=2026-01-01T00:00:00&to=2027-01-01T00:00:00'), ('boolean 1', '/proband/%d/inquiryvalues/pdf/head?blank=1' % e['proband0'])):
        call('query parameter, ' + name, 'GET', p)
    # what the client accepts
    for accept in ('application/json', 'text/html', 'application/xml', '*/*', 'text/html, application/json;q=0.5', 'application/json;q=0', 'image/*', 'nonsense', 'application/json; charset=ISO-8859-1', 'text/plain', ''):
        for p in (t, '/file/%d' % first_file(s), '/search/proband/facet?name=sex&term=a', '/nonsense', '/trial/999999999', '/swagger.json', '/tools/announcement'):
            call('Accept %r %s' % (accept, p if 'file' not in p else '/file'), 'GET', p, None, {'Accept': accept})
    for lang in ('de', 'de-AT,en;q=0.5', 'xx', 'xx, de', '*', 'nonsense;;', 'sr-Latn', 'fr;q=0'):
        call('Accept-Language ' + lang, 'GET', '/selectionset/jobstates', None, {'Accept-Language': lang})
        call('Accept-Language %s, error' % lang, 'GET', '/trial/999999999', None, {'Accept-Language': lang})
    call('Accept-Encoding gzip', 'GET', t, None, {'Accept-Encoding': 'gzip'})
    call('Accept-Charset', 'GET', t, None, {'Accept-Charset': 'ISO-8859-1'})
    call('long path', 'GET', '/trial/' + '1' * 5000)
    call('long query', 'GET', t + '/list/ecrf?sort=true&name=' + 'a' * 5000)
    call('many parameters', 'GET', t + '/list/ecrf?sort=true&' + '&'.join('x%d=1' % i for i in range(1100)))
    s.parallel(jobs, 4)


def first_file(s):
    return s.peek('/trial/%d/files' % s.entities['trial'])['rows'][0]['id']
