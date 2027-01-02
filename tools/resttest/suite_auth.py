"""Basic authentication, JWTs, users of every state, and every operation without a login."""
import base64
import json
import re
import threading
import time

from client import basic, q
from suite_upload import content_type, multipart, part, png, quoted

PASSWORDS = {'plain': 'secret1234', 'umlauts': 'pa\u00dfw\u00f6rter12', 'cyrillic': '\u043f\u0430\u0440\u043e\u043b\u044cab12', 'symbols': 'a:b"c\\d %41+12', 'emoji': 'abcdefg\U0001F60012', 'spaces': ' with spaces 12 '}


def user_name(s, kind):
    return 'rest-%s-%s' % (kind, s.run)


def run(s, doc):
    users(s, doc)
    basic_header(s)
    jwt(s)
    s.parallel(no_login(s, doc), 4)
    busy(s)


def users(s, doc):
    """users for this suite and for the suite hosts (names by run, see resttest.py --run)"""
    defaults = {k: v or None if isinstance(v, str) else v for k, v in s.peek('/user/defaults').items()}

    def user(kind, password='secret1234', profiles=(), limits=None, name=None, department=s.entities['department'], department_password=s.department_password, **more):
        u = dict(defaults, name=name or user_name(s, kind), departmentId=department, identityId=s.entities['staff0'] if department == s.entities['department'] else None, decrypt=True, **more)
        a = s.call('auth: add user ' + kind, 'POST', '/user', {'user': u, 'plainDepartmentPassword': department_password})
        if not a.ok:
            return None
        i = a.json()['id']
        if password is not None:
            p = {'password': password, 'expires': False, 'prolongable': False, 'limitLogons': False, 'limitWrongPasswordAttempts': False, 'enable2fa': False}
            p.update(limits or {})
            s.call('auth: password of user ' + kind, 'POST', '/user/%d/password' % i, {'password': p, 'plainDepartmentPassword': department_password})
        if profiles:
            s.call('auth: permissions of user ' + kind, 'PUT', '/user/%d/permissionprofiles' % i,
                   {'profiles': [{'active': True, 'profile': x} for x in profiles], 'inheritedPermissionProfileGroups': []})
        return i

    # exactly one profile of each group has to be active: those of the test's login, for 'other' only for the own department
    profiles = s.peek('/user/%d/permissionprofiles' % s.entities['walk_user'])
    everything = tuple(p['profile']['profile'] for p in (profiles['rows'] if isinstance(profiles, dict) else profiles) if p['active'])
    own = tuple(x.replace('ALL_DEPARTMENTS', 'USER_DEPARTMENT') for x in everything)
    for kind, password in PASSWORDS.items():
        user('password ' + kind, password, everything)
    user('name umlauts', 'secret1234', everything, name='r\u00e9st-\u00fc\u00df-' + s.run)
    user('name cyrillic', 'secret1234', everything, name='\u0442\u0435\u0441\u0442-' + s.run)
    user('name colon', 'secret1234', everything, name='rest:colon-' + s.run)
    user('locked', locked=True)
    user('lockeduntrusted', profiles=everything, lockedUntrusted=True)
    user('nopassword', None)
    user('nopermission')
    user('wronglimit', profiles=everything, limits={'limitWrongPasswordAttempts': True, 'maxWrongPasswordAttemptsSinceLastSuccessfulLogon': 2})
    user('logonlimit', profiles=everything, limits={'limitLogons': True, 'maxSuccessfulLogons': 2})
    user('expires', profiles=everything, limits={'expires': True, 'prolongable': True, 'validityPeriod': 'EXPLICIT', 'validityPeriodDays': 1})
    user('expired', profiles=everything, limits={'expires': True, 'prolongable': True, 'validityPeriod': 'EXPLICIT', 'validityPeriodDays': 1})  # vm/expire.sh makes it so
    user('2fa', profiles=everything, limits={'enable2fa': True, 'otpType': 'TOTP'})
    i = user('deleted')
    s.call('auth: mark user for deletion', 'DELETE', '/user/%d?reason=rest' % i)
    a = s.call('auth: add department', 'POST', '/department', {'department': {'nameL10nKey': 'rest_' + s.run, 'visible': True}, 'plainNewDepartmentPassword': 'rest-department-password-1234'})
    department = a.json()['id']
    user('other', profiles=own, department=department, department_password='rest-department-password-1234')
    for kind in ('password plain', 'password umlauts', 'name umlauts', 'name cyrillic', 'name colon', 'locked', 'lockeduntrusted', 'nopassword', 'nopermission', 'expires', '2fa', 'deleted', 'other'):
        name = {'password plain': user_name(s, 'password plain'), 'password umlauts': user_name(s, 'password umlauts'), 'name umlauts': 'r\u00e9st-\u00fc\u00df-' + s.run,
                'name cyrillic': '\u0442\u0435\u0441\u0442-' + s.run, 'name colon': 'rest:colon-' + s.run}.get(kind, user_name(s, kind))
        auth = basic(name, PASSWORDS.get(kind[9:], 'secret1234'))
        s.get('auth: user %s' % kind, '/trial/%d' % s.entities['trial'], auth=auth)
        s.call('auth: logon of user %s' % kind, 'POST', '/tools/logon', auth=auth)
        s.call('auth: logon with jwt of user %s' % kind, 'POST', '/tools/logon?jwt=true', auth=auth)
        a = s.call('auth: login of user %s' % kind, 'POST', '/tools/login', auth=auth)
        if a.ok:
            s.get('auth: JWT of user %s' % kind, '/trial/%d' % s.entities['trial'], auth='Bearer ' + a.json())
    # what a user of another department gets
    other = basic(user_name(s, 'other'), 'secret1234')
    e = s.entities
    file_id = s.peek('/trial/%d/files' % e['trial'])['rows'][0]['id']
    jobs = []
    for p in ('/file/%d' % file_id, '/file/%d/head' % file_id, '/proband/%d' % e['proband0'], '/proband/%d/image' % e['proband0'], '/proband/%d/image/head' % e['proband0'], '/proband/%d/files' % e['proband0'],
              '/proband/%d/inquiryvalues/pdf' % e['proband0'], '/staff/%d' % e['staff0'], '/staff/%d/image' % e['staff0'], '/trial/%d/list/ecrf?sort=true' % e['trial'], '/trial/%d/reimbursements/pdf' % e['trial'],
              '/ecrfstatusentry/%d/ecrfpdf' % e['entry0'], '/inventory/%d' % e['inventory0'], '/user/%d' % e['user'], '/proband', '/user', '/search/proband/%d/search' % e['criteria_proband'],
              '/inputfield/%d/image' % e['field_sketch'], '/massmail/%d' % e['mail0'], '/course/%d' % e['course0'], '/dutyrosterturn/ics', '/tools/file/%d' % file_id):
        jobs.append(lambda p=p: s.get('auth: user of another department, GET ' + re.sub(r'\d+', 'n', p), p, auth=other))
    v = {'module': 'TRIAL_DOCUMENT', 'trialId': e['trial'], 'logicalPath': '/', 'title': 'x', 'active': True}
    jobs.append(lambda: s.call('auth: user of another department, POST /file', 'POST', '/file',
                               multipart([part('json', json.dumps(v).encode()), part('data', png(), quoted('a.png'), 'image/png')]), content_type(), auth=other))
    jobs.append(lambda: s.call('auth: user of another department, DELETE file', 'DELETE', '/file/%d' % file_id, auth=other))
    jobs.append(lambda: s.call('auth: user of another department, DELETE trial', 'DELETE', '/trial/%d?force=true' % e['trial'], auth=other))
    s.parallel(jobs, 4)
    # limits, in this order
    for i in range(4):
        s.get('auth: wrong password limit, %d wrong' % (i + 1), '/tools/passwordpolicy', auth=basic(user_name(s, 'wronglimit'), 'wrong%d' % i))
    s.get('auth: wrong password limit, right password', '/tools/passwordpolicy', auth=basic(user_name(s, 'wronglimit'), 'secret1234'))
    for i in range(4):
        s.call('auth: logon limit, logon %d' % (i + 1), 'POST', '/tools/logon', auth=basic(user_name(s, 'logonlimit'), 'secret1234'))


def basic_header(s):
    p = '/tools/passwordpolicy'
    name, good = user_name(s, 'password plain'), 'secret1234'

    def b64(text, charset='utf-8'):
        return base64.b64encode(text.encode(charset)).decode()

    right = b64(name + ':' + good)
    headers = {
        'right': 'Basic ' + right, 'wrong password': basic(name, 'wrong'), 'unknown user': basic('nobody-' + s.run, 'secret1234'), 'empty password': basic(name, ''), 'empty user': basic('', good),
        'only a colon': 'Basic ' + b64(':'), 'no colon': 'Basic ' + b64(name), 'password with colon at the end': basic(name, good + ':'), 'name in capitals': basic(name.upper(), good),
        'name with space': basic(name + ' ', good), 'lower case scheme': 'basic ' + right, 'upper case scheme': 'BASIC ' + right, 'two spaces': 'Basic  ' + right, 'tab': 'Basic\t' + right,
        'no space': 'Basic' + right, 'only the scheme': 'Basic', 'scheme and space': 'Basic ', 'no base64': 'Basic ???', 'base64 without padding': 'Basic ' + right.rstrip('='), 'base64 cut off': 'Basic ' + right[:-5],
        'base64url': 'Basic ' + right.replace('+', '-').replace('/', '_'), 'text behind': 'Basic ' + right + ' more', 'quotes': 'Basic "' + right + '"', 'empty header': '', 'unknown scheme': 'Nonsense ' + right,
        'digest': 'Digest username="walk"', 'zero byte': 'Basic ' + b64(name + '\0:' + good), 'line break': 'Basic ' + b64(name + ':' + good + '\n'), 'very long': 'Basic ' + b64('a' * 5000 + ':b'),
    }
    for kind, h in headers.items():
        s.call('auth: header, ' + kind, 'GET', p, auth=False, headers=[('Authorization', h)])
    for kind, password in PASSWORDS.items():
        for charset in ('utf-8', 'latin-1', 'cp1252', 'utf-16'):
            try:
                h = basic(user_name(s, 'password ' + kind), password, charset)
            except UnicodeEncodeError:
                continue
            s.get('auth: password with %s in %s' % (kind, charset), p, auth=h)
    for kind, name2 in (('umlauts', 'r\u00e9st-\u00fc\u00df-' + s.run), ('cyrillic', '\u0442\u0435\u0441\u0442-' + s.run)):
        for charset in ('utf-8', 'latin-1'):
            try:
                h = basic(name2, good, charset)
            except UnicodeEncodeError:
                continue
            s.get('auth: user name with %s in %s' % (kind, charset), p, auth=h)
    two = [('Authorization', 'Basic ' + right), ('Authorization', basic(name, 'wrong'))]
    s.call('auth: two headers, the first is right', 'GET', p, auth=False, headers=two)
    s.call('auth: two headers, the second is right', 'GET', p, auth=False, headers=two[::-1])
    s.call('auth: right, with a cookie', 'GET', p, auth='Basic ' + right, headers={'Cookie': 'JSESSIONID=0123456789ABCDEF'})
    s.call('auth: wrong, XMLHttpRequest', 'GET', p, auth=basic(name, 'wrong'), headers={'X-Requested-With': 'XMLHttpRequest'})
    for p2 in ('username=%s&password=%s' % (q(name), good), 'jwt=x'):
        s.get('auth: no header, query ' + p2.split('=')[0], p + '?' + p2, auth=False)
    for m, path in (('HEAD', p), ('POST', '/tools/login'), ('POST', '/tools/logon'), ('GET', '/file/1'), ('GET', '/trial/1'), ('GET', '/nonsense')):
        s.call('auth: wrong password, %s %s' % (m, path), m, path, auth=basic(name, 'wrong'))
        s.call('auth: no header, %s %s' % (m, path), m, path, auth=False)


def jwt(s):
    p = '/trial/%d' % s.entities['trial']
    name = user_name(s, 'password plain')
    right, wrong = basic(name, 'secret1234'), basic(name, 'wrong')
    token = s.call('JWT: login', 'POST', '/tools/login', auth=right).json()
    short = s.call('JWT: login for 2 seconds', 'POST', '/tools/login?validity_secs=2', auth=right)
    for v in ('0', '-1', 'abc', '99999999999'):
        s.call('JWT: login for %s seconds' % v, 'POST', '/tools/login?validity_secs=' + v, auth=right)
    head, body, signature = token.split('.')
    enc = lambda x: base64.urlsafe_b64encode(json.dumps(x).encode()).decode().rstrip('=')
    claims = json.loads(base64.urlsafe_b64decode(body + '=='))
    s.fact('JWT: claims', sorted(claims))
    s.fact('JWT: header', json.loads(base64.urlsafe_b64decode(head + '==')))
    tokens = {
        'valid': token, 'wrong signature': '.'.join((head, body, signature[:-6] + ('AAAAAA' if signature[-6:] != 'AAAAAA' else 'BBBBBB'))), 'no signature': head + '.' + body + '.', 'two parts': head + '.' + body,
        'algorithm none': enc({'alg': 'none'}) + '.' + body + '.', 'other claims': '.'.join((head, enc(dict(claims, sub='1')), signature)), 'later expiry': '.'.join((head, enc(dict(claims, exp=claims['exp'] + 1000)), signature)),
        'nonsense': 'nonsense', 'empty': '', 'only dots': '..',
    }
    for kind, t in tokens.items():
        s.call('JWT: ' + kind, 'GET', p, auth=False, headers=[('Authorization', 'Bearer ' + t)])
        s.call('JWT: %s, login with it' % kind, 'POST', '/tools/login', auth=False, headers=[('Authorization', 'Bearer ' + t)])
        s.call('JWT: %s, as a parameter of the calendar' % kind, 'GET', '/dutyrosterturn/ics?jwt=' + t, auth=False)
        s.call('JWT: %s, as a parameter elsewhere' % kind, 'GET', p + '?jwt=' + t, auth=False)
    for kind, h in (('lower case', 'bearer ' + token), ('two spaces', 'Bearer  ' + token), ('no space', 'Bearer' + token), ('as password', basic(name, token))):
        s.call('JWT: scheme, ' + kind, 'GET', p, auth=False, headers=[('Authorization', h)])
    for kind, a, b in (('JWT and basic', 'Bearer ' + token, right), ('basic and JWT', right, 'Bearer ' + token), ('JWT and wrong basic', 'Bearer ' + token, wrong), ('wrong basic and JWT', wrong, 'Bearer ' + token),
                       ('wrong JWT and basic', 'Bearer ' + tokens['wrong signature'], right)):
        s.call('JWT: %s, two headers' % kind, 'GET', p, auth=False, headers=[('Authorization', a), ('Authorization', b)])
        s.call('JWT: %s, one header' % kind, 'GET', p, auth=False, headers=[('Authorization', a + ', ' + b)])
    if short.ok:
        # until the time in the token itself has passed on the server's clock
        t = short.json()
        end = json.loads(base64.urlsafe_b64decode(t.split('.')[1] + '=='))['exp']
        while time.time() < end + 2:
            time.sleep(0.5)
        s.call('JWT: expired', 'GET', p, auth='Bearer ' + t)
        s.call('JWT: expired, login with it', 'POST', '/tools/login', auth='Bearer ' + t)


def no_login(s, doc):
    """every operation without a login, with an id that does not exist and a body that is right only as JSON"""
    operations = {(m.upper(), p): o for p, ms in doc['paths'].items() for m, o in ms.items()}
    for service in s.peek('/')['index']['services']:
        for p, r in service['resources'].items():
            for m in r['methods']:
                operations.setdefault((m['verb'], p), {})
    jobs = []
    for (m, p), o in sorted(operations.items()):
        if 'swagger' in p or 'clean' in p or 'clear' in p:
            continue
        path = re.sub(r'\{(\w+)[^}]*\}', lambda x: {'resource': 'none', 'module': 'proband', 'beacon': '00000000-0000-0000-0000-000000000000', 'method': 'LOCAL', 'bundle': 'inputfield', 'locale': 'de'}.get(x.group(1), '999999999'), p)
        content = (o.get('requestBody') or {}).get('content', {})
        if 'multipart/form-data' in content:
            args = (multipart([part('json', b'[]' if 'value' in p else b'{}'), *([] if 'value' in p else [part('data', png(), quoted('a.png'), 'image/png')])]), content_type())
        elif 'text/plain' in content:
            args = (b'a', {'Content-Type': 'text/plain'})
        elif m in ('POST', 'PUT'):
            schema = content.get('application/json', {}).get('schema', {})
            args = (b'[]' if schema.get('type') == 'array' else b'{}', {'Content-Type': 'application/json'})
        else:
            args = (None, {})
        jobs.append(lambda m=m, p=p, path=path, args=args: s.call('no login: %s %s' % (m, p), m, path, *args, auth=False))
    for root in ('trial', 'proband', 'staff', 'course', 'inventory', 'massmail', 'inputfield', 'user'):
        if ('GET', '/%s/list' % root) not in operations:
            jobs.append(lambda root=root: s.get('no login: GET /%s/list' % root, '/%s/list' % root, auth=False))
    return jobs


def busy(s):
    """more wrong passwords at once than may wait: some are refused with 503. How many differs from run to run, and
    Apache refuses some by itself, with a page of its own, if it has no connection to Tomcat left: until one is the application's."""
    name = user_name(s, 'password plain')
    answers = []
    barrier = threading.Barrier(60)

    def guess(i):
        s.connection()
        barrier.wait()
        try:
            answers.append(s.send('GET', '/tools/passwordpolicy', auth=basic(name, 'guess %d %s' % (i, s.run))))
        except OSError:
            pass

    refused = []
    for burst in range(10):
        if not refused:
            s.parallel([lambda i=i: guess(i) for i in range(60)], 60)
            refused = [a for a in answers if a.status == 503 and a.header('Content-Type') == 'application/json']
    s.fact('busy: status of the answers', sorted({a.status for a in answers}))
    s.fact('busy: some are refused', len(refused) > 0)
    if refused:
        s.keep('busy: refused', refused[0])
    s.get('busy: afterwards', '/tools/passwordpolicy', auth=basic(name, 'secret1234'))
