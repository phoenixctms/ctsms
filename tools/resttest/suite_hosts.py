"""Calls under other settings for trusted hosts, with the users of the suite auth of the same --run. Not part of a normal
run, see README.md: vm/settings.sh and vm/expire.sh first, then --suites hosts --label <name of the settings>."""
from client import basic
from suite_auth import user_name


def run(s, doc):
    e = s.entities
    paths = {'trial': '/trial/%d' % e['trial'], 'index': '/', 'swagger': '/swagger.json', 'unknown path': '/nonsense', 'calendar': '/dutyrosterturn/ics', 'public file': '/tools/file/%d' % s.public_file, 'password policy': '/tools/passwordpolicy',
             'announcement': '/tools/announcement'}
    for user in ('password plain', 'lockeduntrusted', '2fa', 'expires', 'expired'):
        auth = basic(user_name(s, user), 'secret1234')
        for name, p in paths.items():
            a = s.get('hosts %s: %s, user %s' % (s.label_of_run, name, user), p, auth=auth)
            if name == 'public file':
                s.fact('hosts %s: there is a public file, user %s' % (s.label_of_run, user), a.status != 404)
        for p in ('/tools/logon', '/tools/logon?jwt=true', '/tools/login'):
            a = s.call('hosts %s: POST %s, user %s' % (s.label_of_run, p, user), 'POST', p, auth=auth)
            if a.ok and p.endswith('login'):
                s.get('hosts %s: JWT, user %s' % (s.label_of_run, user), paths['trial'], auth='Bearer ' + a.json())
                s.get('hosts %s: calendar with JWT, user %s' % (s.label_of_run, user), paths['calendar'] + '?jwt=' + a.json(), auth=False)
    for name, p in paths.items():
        s.get('hosts %s: %s, no login' % (s.label_of_run, name), p, auth=False)
        s.call('hosts %s: OPTIONS %s' % (s.label_of_run, name), 'OPTIONS', p, auth=False)
        s.get('hosts %s: %s, X-Forwarded-For' % (s.label_of_run, name), p, {'X-Forwarded-For': '127.0.0.1'}, auth=False)
