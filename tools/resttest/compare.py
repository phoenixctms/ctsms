"""Compares the answers of the two servers and writes the report."""
import collections
import difflib
import io
import json
import re
import zipfile
import zlib
import datetime

from client import sha

# not compared: differs with every answer
IGNORED_HEADERS = {'date', 'keep-alive', 'connection'}
TIMESTAMP = re.compile(r'(?<!\d)(\d{4})-(\d\d)-(\d\d)[ T](\d\d):(\d\d)(?::(\d\d))?(?!\d)')
COMPACT = re.compile(r'(?<!\d)(20\d\d)(\d\d)(\d\d)(\d\d)(\d\d)(\d\d)(?!\d)')
UUID = re.compile(r'[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}')
JWT = re.compile(r'eyJ[\w-]+\.[\w-]+\.[\w-]*')


class Normalizer:
    """What is different on two servers by nature gets a name: the host, points in time within the run, ids given out and
    random values made during the run."""

    def __init__(self, server):
        self.server, self.start, self.end = server, server.start - 120, server.end + 120
        self.last_id = server.entities['last_id']
        self.names = {}

    def name(self, kind, value):
        return self.names.setdefault((kind, value), '<%s %d>' % (kind, sum(1 for k in self.names if k[0] == kind) + 1))

    def timestamp(self, m):
        t = datetime.datetime(*[int(x or 0) for x in m.groups()], tzinfo=datetime.timezone.utc).timestamp()
        for quarter in range(-48, 57):  # time zones
            if self.start <= t - quarter * 900 <= self.end:
                return '<now%+.2fh>' % (quarter / 4)
        return m.group(0)

    def text(self, s):
        s = JWT.sub('<jwt>', s)
        s = UUID.sub(lambda m: self.name('uuid', m.group(0)), s)
        s = TIMESTAMP.sub(self.timestamp, s)
        s = COMPACT.sub(lambda m: self.timestamp(m), s)
        return re.sub(r'(?<![\d.])6\d{5}(?![\d.])', lambda m: self.name('id', int(m.group(0))) if self.is_new(int(m.group(0))) else m.group(0), s)

    def is_new(self, n):
        return self.last_id < n < self.last_id + 50000

    def data(self, v, key=''):
        if isinstance(v, dict):
            if 'md5' in v and re.search(r'_<now', self.text(str(v.get('fileName')))):
                v = dict(v, md5='<md5>')  # of a PDF made for the call, with the time in it
            return {self.text(k): self.data(x, k) for k, x in v.items()}
        if isinstance(v, list):
            if len(v) > 1000 and set(map(type, v)) == {int}:
                return '%d numbers, sha256 %s' % (len(v), sha(repr(v).encode()))  # a file
            return [self.data(x, key) for x in v]
        if isinstance(v, str):
            return self.text(v)
        if isinstance(v, int) and not isinstance(v, bool) and key.lower().endswith(('id', 'ids')) and self.is_new(v):
            return self.name('id', v)
        return v


def paths(a, b, path=''):
    """the differences of two JSON values: (path, a, b)"""
    if isinstance(a, dict) and isinstance(b, dict):
        for k in list(a) + [k for k in b if k not in a]:
            yield from paths(a.get(k, '<missing>'), b.get(k, '<missing>'), '%s.%s' % (path, k))
    elif isinstance(a, list) and isinstance(b, list) and len(a) == len(b):
        for i, (x, y) in enumerate(zip(a, b)):
            yield from paths(x, y, '%s[%d]' % (path, i))
    elif a != b or type(a) is not type(b):
        yield path or '(all)', a, b


def pdf_streams(data):
    """the content of a PDF without what is new in every document: dates and document id"""
    result = []
    for m in re.finditer(rb'(<<(?:(?!endobj).)*?>>)\s*stream\r?\n(.*?)\r?\nendstream', data, re.S):
        try:
            result.append((m.group(1), zlib.decompress(m.group(2))))
        except zlib.error:
            result.append((m.group(1), m.group(2)))
    return result


def body(server, answer, normalizer):
    """(kind, comparable value)"""
    d = answer.body
    if not d:
        return 'empty', ''
    if d[:5] == b'%PDF-':
        return 'pdf', d
    if d[:4] == b'PK\x03\x04':
        try:
            z = zipfile.ZipFile(io.BytesIO(d))
            return 'zip', {n: sha(z.read(n)) for n in z.namelist() if n != 'docProps/core.xml'}
        except zipfile.BadZipFile:
            pass
    try:
        text = d.decode('utf-8')
    except UnicodeDecodeError:
        return 'binary', '%d bytes, sha256 %s' % (len(d), sha(d))
    if (answer.header('Content-Type') or '').startswith('application/json'):
        try:
            return 'json', normalizer.data(json.loads(text))
        except ValueError:
            pass
    if len(text) > 200000:
        return 'text', '%d bytes, sha256 %s' % (len(d), sha(d))
    return 'text', normalizer.text(text)


def headers(answer, normalizer):
    result = collections.OrderedDict()
    for k, v in answer.headers:
        if k.lower() not in IGNORED_HEADERS:
            result.setdefault(k.lower(), []).append(normalizer.text(v))
    return result


def short(v):
    s = v if isinstance(v, str) else json.dumps(v, ensure_ascii=False)
    return s if len(s) <= 300 else s[:300] + '...'


def compare_call(name, a, b, na, nb, servers):
    """[(where, value of the first server, value of the second)]"""
    result = []
    if a.status != b.status:
        result.append(('status', a.status, b.status))
    ka, va = body(servers[0], a, na)
    kb, vb = body(servers[1], b, nb)
    ha, hb = headers(a, na), headers(b, nb)
    if ka != kb:
        result.append(('body', ka + ' ' + short(va) if ka != 'pdf' else ka, kb + ' ' + short(vb) if kb != 'pdf' else kb))
    elif ka == 'pdf':
        result += compare_pdf(va, vb, na, nb)
    elif ka == 'text' and va != vb:
        lines = [x for x in difflib.unified_diff(va.splitlines(), vb.splitlines(), lineterm='', n=0) if x[:1] in '+-' and x[:3] not in ('+++', '---')]
        result.append(('body', short('\n'.join(x[1:] for x in lines if x[0] == '-')), short('\n'.join(x[1:] for x in lines if x[0] == '+'))))
    else:
        result += [('body' + p, x, y) for p, x, y in paths(va, vb)]
    same_body = len(result) == 0
    for k in list(ha) + [k for k in hb if k not in ha]:
        x, y = ha.get(k), hb.get(k)
        if x == y:
            continue
        if k == 'content-length' and x and y and same_body and ka in ('json', 'text', 'pdf', 'zip') and \
                int(x[0]) == len(a.body) and int(y[0]) == len(b.body):
            continue  # e.g. another host name or document id within the same content
        result.append(('header ' + k, '<missing>' if x is None else ' | '.join(x), '<missing>' if y is None else ' | '.join(y)))
    return result


def compare_pdf(a, b, na, nb):
    sa, sb = pdf_streams(a), pdf_streams(b)
    if len(sa) != len(sb):
        return [('pdf', '%d streams' % len(sa), '%d streams' % len(sb))]
    result = []
    for i, ((da, x), (db, y)) in enumerate(zip(sa, sb)):
        if x != y:
            x, y = na.text(x.decode('latin-1')), nb.text(y.decode('latin-1'))
            if x != y:
                lines = [l for l in difflib.unified_diff(x.splitlines(), y.splitlines(), lineterm='', n=0) if l[:1] in '+-' and l[:3] not in ('+++', '---')]
                result.append(('pdf stream %d' % i, short('\n'.join(l[1:] for l in lines if l[0] == '-')), short('\n'.join(l[1:] for l in lines if l[0] == '+'))))
    return result


def compare(servers, intended):
    """{rule or None: [(call, request, where, a, b)]}"""
    a, b = servers
    na, nb = Normalizer(a), Normalizer(b)
    found = collections.OrderedDict()

    def add(name, request, where, x, y):
        rule = next((text for text, matches in intended if matches(name, where, x, y)), None)
        found.setdefault(rule, []).append((name, request, where, x, y))

    for s in servers:  # the order of the services is that of their class names, and swagger.json has another class
        if 'GET /' in s.answers and s.answers['GET /'].ok:
            x = s.answers['GET /'].json()
            x['index']['services'] = {v['root']: dict(v, name='<class>' if 'swagger' in v['root'] else v['name']) for v in x['index']['services']}
            x['index'].pop('version')  # has the commit in it if built from a git clone
            s.answers['GET /'].body = json.dumps(x).encode()
    for name in sorted(set(a.answers) | set(b.answers)):
        if 'swagger' in name:
            continue  # its operations are compared as a fact
        x, y = a.answers.get(name), b.answers.get(name)
        if x is None or y is None:
            add(name, (x or y).request, 'call', 'sent' if x else 'not sent', 'sent' if y else 'not sent')
            continue
        for where, v, w in compare_call(name, x, y, na, nb, servers):
            add(name, x.request, where, v, w)
    for name in sorted(set(a.facts) | set(b.facts)):
        x, y = a.facts.get(name), b.facts.get(name)
        if na.data(x) != nb.data(y):
            add(name, '', 'fact', x, y)
    return found
