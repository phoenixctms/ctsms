"""Sends the same REST calls to two servers and compares the answers, see README.md:

  py resttest.py https://192.168.1.165 https://192.168.2.102 -o work
"""
import argparse
import collections
import importlib
import json
import os
import pickle
import re
import sys
import threading
import time
import traceback

import compare
import intended
from client import Server

SUITES = ['read', 'upload', 'download', 'auth', 'write', 'error']
# what the comparison needs of a server
SAVED = ['answers', 'facts', 'start', 'end', 'run']
HERE = os.path.dirname(os.path.abspath(__file__))


def main():
    p = argparse.ArgumentParser()
    p.add_argument('reference', help='address of the server with the expected behaviour, e.g. master')
    p.add_argument('tested', help='address of the server to check')
    p.add_argument('-o', '--out', default='work', help='folder for report.md and the answers that differ')
    p.add_argument('--suites', default=','.join(SUITES), help='default: all (%(default)s); hosts needs vm/settings.sh')
    p.add_argument('--doc', help='file with an OpenAPI 3 document, if the tested server has none (default: its swagger.json)')
    p.add_argument('--run', help='for the suite hosts: the run of the suite auth that made the users (printed at its end)')
    p.add_argument('--label', default='default', help='for the suite hosts: name of the settings in the report')
    p.add_argument('--public-file', type=int, default=600707, help='for the suite hosts: id of a public file in the data of the page walk (default: %(default)s)')
    p.add_argument('--only', help='send the calls to one server only, to try a suite: reference or tested')
    p.add_argument('--save', help='with --only: keep the answers in this file, for --answers')
    p.add_argument('--answers', help='the answers of the reference from this file instead of calls to it, e.g. to test two builds on one server')
    p.add_argument('--user', default='walk')
    p.add_argument('--password', default='walk-password')
    p.add_argument('--department-password', default='walk-department')
    p.add_argument('--entities', default=os.path.join(HERE, '..', 'pagewalk', 'data', 'entities.json'))
    o = p.parse_args()
    for f in (o.out, o.save and os.path.dirname(o.save)):
        os.makedirs(f or '.', exist_ok=True)
    entities = json.load(open(o.entities, encoding='utf-8'))
    servers = [Server(label, url, o.user, o.password, entities) for label, url in (('reference', o.reference), ('tested', o.tested))]
    failed = []
    run = time.strftime('%H%M%S')  # in names that have to be unique, so a run can follow another one
    if o.only:
        servers = [s for s in servers if s.label == o.only] * 2
    called = servers[:1] if o.only else servers
    if o.answers:
        called = servers[1:]
        with open(o.answers, 'rb') as f:
            saved = pickle.load(f)
        vars(servers[0]).update(saved)
        run = saved['run']  # the same names on both
    for s in called:
        s.run, s.label_of_run = o.run or run, o.label
        s.department_password, s.public_file = o.department_password, o.public_file
        if o.suites != 'hosts':  # may be refused for all
            s.login()
    # the operations come from the document of the tested server, for both
    doc = None if o.suites == 'hosts' else json.load(open(o.doc, encoding='utf-8')) if o.doc else json.loads(servers[1].send('GET', '/swagger.json').body)

    def suites(s):
        try:
            for name in o.suites.split(','):
                t = time.time()
                importlib.import_module('suite_' + name).run(s, doc)
                print('%s: %s, %d calls so far, %d s' % (s.label, name, len(s.answers), time.time() - t), flush=True)
        except BaseException:
            failed.append(s.label)
            traceback.print_exc()

    threads = [threading.Thread(target=suites, args=(s,)) for s in called]
    [t.start() for t in threads]
    [t.join() for t in threads]
    for s in called:
        s.end = time.time()
    if o.save and not failed:
        with open(o.save, 'wb') as f:
            pickle.dump({k: getattr(called[0], k) for k in SAVED}, f)
    found = compare.compare(servers, intended.RULES)
    write(o.out, servers, found, failed)
    bad = len(found.get(None, []))
    wrong = failures(servers)[0]
    print('%d calls to each server, %d differences that are not listed as intended, %d checks failed' % (len(servers[0].answers), bad, len(wrong)))
    print('run: ' + servers[0].run)
    print('report: ' + os.path.join(o.out, 'report.md'))
    sys.exit(2 if failed else 1 if bad or wrong else 0)


def failures(servers):
    """the calls without an answer and the checks that fail on one server only, and the checks that fail on both"""
    a, b = ({n for n, v in s.facts.items() if v is False} for s in servers)
    # a call without an answer compares nothing, also if it is so on both
    lost = [(s.label, n + ': no answer, ' + x.body.decode()) for s in dict.fromkeys(servers) for n, x in s.answers.items() if not x.status]
    return lost + [(s.label, n) for s, x in zip(servers, (a - b, b - a)) for n in sorted(x)], sorted(a & b)


def write(out, servers, found, failed):
    os.makedirs(os.path.join(out, 'answers'), exist_ok=True)
    for f in os.listdir(os.path.join(out, 'answers')):
        os.remove(os.path.join(out, 'answers', f))
    with open(os.path.join(out, 'report.md'), 'w', encoding='utf-8') as r:
        r.write('# REST calls: %s (reference) and %s (tested)\n\n' % (servers[0].url, servers[1].url))
        if failed:
            r.write('**Not complete**: the calls to %s ended with an error.\n\n' % ', '.join(failed))
        r.write('%d calls to each server. Status of the answers of the reference: %s\n\n' % (
            len(servers[0].answers), ', '.join('%s: %d' % x for x in sorted(collections.Counter(a.status for a in servers[0].answers.values()).items()))))
        wrong, both = failures(servers)
        r.write('## Checks that failed: %d\n\n' % len(wrong))
        for label, n in wrong:
            r.write('- %s: %s\n' % (label, n))
        r.write('\n## Checks that fail on both servers: %d\n\nWhat the reference does is right here, so these are only for information.\n\n' % len(both))
        for n in both:
            r.write('- %s\n' % n)
        bad = found.get(None, [])
        r.write('\n## Differences: %d\n\n' % len(bad))
        seen = set()
        for name, request, where, a, b in bad:
            r.write('- **%s** (`%s`), %s\n  - reference: `%s`\n  - tested: `%s`\n' % (name, request[:200], where, compare.short(a), compare.short(b)))
            if name not in seen and name in servers[0].answers:
                seen.add(name)
                file = re.sub(r'[^\w.-]+', '_', name)[:150]
                for s in servers:
                    x = s.answers.get(name)
                    if x:
                        with open(os.path.join(out, 'answers', file + '.' + s.label), 'wb') as f:
                            f.write(('%s\n%s\n%s\n\n' % (x.request, x.status, '\n'.join('%s: %s' % h for h in x.headers))).encode('utf-8', 'replace') + x.body)
        r.write('\n## Intended differences\n\n')
        for rule, rows in found.items():
            if rule:
                r.write('- %s: %d, e.g. %s\n' % (rule, len(rows), rows[0][0]))
    with open(os.path.join(out, 'calls.txt'), 'w', encoding='utf-8') as f:
        for n, a in servers[0].answers.items():
            b = servers[1].answers.get(n)
            f.write('%s\t%s\t%s\t%d\t%s\n' % (a.status, b.status if b else '-', n, len(a.body), a.body[:160].decode('utf-8', 'replace').replace('\n', ' ') if not a.ok else ''))


if __name__ == '__main__':
    main()
