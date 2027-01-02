"""Compares the answers of the two servers and writes the report."""
import collections
import datetime
import difflib
import email.utils
import io
import json
import re
import zipfile
import zlib
import xml.etree.ElementTree as ElementTree

from client import sha

# not compared: differs with every answer
IGNORED_HEADERS = {'date', 'keep-alive', 'connection'}
TIMESTAMP = re.compile(r'(?<!\d)(\d{4})-(\d\d)-(\d\d)[ T](\d\d):(\d\d)(?::(\d\d))?(?!\d)')
COMPACT = re.compile(r'(?<!\d)(20\d\d)(\d\d)(\d\d)(\d\d)(\d\d)(\d\d)(?!\d)')
GERMAN = re.compile(r'(?<!\d)(\d\d)\.(\d\d)\.(\d{4}) (\d\d):(\d\d)(?!\d)')
AUTO_DELETE = 31 * 86400  # new probands
UUID = re.compile(r'[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}')
JWT = re.compile(r'eyJ[\w-]+\.[\w-]*(?:\.[\w-]*)?')
HTTP_DATE = re.compile(r'\w{3}, \d\d \w{3} \d{4} \d\d:\d\d:\d\d GMT')
# ids given out and random values: <id 602123>, compared by Pairs
TOKEN = re.compile(r'<(id|uuid) ([^<>]+)>')


class Pairs:
    """An id given out on one server stands for one on the other: the first time two of them are at the same place they are a
    pair, and have to stay one."""

    def __init__(self):
        self.ab, self.ba = {}, {}

    def same(self, a, b):
        if not (isinstance(a, str) and isinstance(b, str)):
            return a == b and type(a) is type(b)
        if '<' not in a or TOKEN.sub(r'<\1>', a) != TOKEN.sub(r'<\1>', b):
            return a == b
        return all(self.ab.setdefault(x, y) == y and self.ba.setdefault(y, x) == x for x, y in zip(TOKEN.findall(a), TOKEN.findall(b)))

    def key(self, k):
        """a key of the first server as it is on the second"""
        return TOKEN.sub(lambda m: '<%s %s>' % self.ab.get(m.groups(), m.groups()), k)


class Normalizer:
    """What is different on two servers by nature gets a name: the host, points in time within the run, ids given out and
    random values made during the run."""

    def __init__(self, server):
        self.server, self.start, self.end = server, server.start - 120, server.end + 120
        self.last_id = server.entities['last_id']
        self.same = set()  # times that both servers give for a call are those of the test data

    def timestamp(self, m):
        d = m if isinstance(m, datetime.datetime) else datetime.datetime(*[int(x or 0) for x in m.groups()])
        if not d is m and m.group(0) in self.same:
            return m.group(0)
        t = d.replace(tzinfo=datetime.timezone.utc).timestamp()
        for zone in range(-12, 15):
            # midnight is a date, not a time of the run
            if self.start <= t - zone * 3600 <= self.end and t % 86400:
                return '<now%+dh>' % zone
            if self.start <= t - zone * 3600 - AUTO_DELETE <= self.end:
                return '<now%+dh, auto delete>' % zone
        return str(m) if d is m else m.group(0)

    def http_date(self, m):
        return '<now>' if self.start <= email.utils.parsedate_to_datetime(m.group(0)).timestamp() <= self.end else m.group(0)

    def text(self, s):
        s = JWT.sub('<jwt>', s)
        s = UUID.sub(r'<uuid \g<0>>', s)
        s = HTTP_DATE.sub(self.http_date, s)
        # the old and the new time, marked digit by digit
        s = re.sub(r'modified timestamp: .*?(?=<br>|$)', 'modified timestamp: <now>', s) if '<ins' in s or '<del' in s else s
        s = TIMESTAMP.sub(self.timestamp, s)
        s = COMPACT.sub(self.timestamp, s)
        s = GERMAN.sub(lambda m: self.timestamp(datetime.datetime.strptime(m.group(0), '%d.%m.%Y %H:%M')), s)
        # folders and process ids of the bulk-processor
        s = re.sub(r'/tmp/\w{10}/', '/tmp/<random>/', s)
        s = re.sub(r'time elapsed: [\d:]+', 'time elapsed: <time>', s)
        s = re.sub(r'(email_<now[^>]*>_)\d+(\.log)', r'\1<pid>\2', s)
        return re.sub(r'(?<![\d.])6\d{5}(?![\d.])', lambda m: '<id %s>' % m.group(0) if self.is_new(int(m.group(0))) else m.group(0), s)

    def is_new(self, n):
        return self.last_id < n < self.last_id + 50000

    def data(self, v, key=''):
        if isinstance(v, dict):
            if 'md5' in v and re.search(r'_<now', self.text(str(v.get('fileName')))):
                v = dict(v, md5='<md5>', size='<size>')  # of a PDF made for the call, with the time in it
            if isinstance(v.get('services'), list):
                # the index of the API: in the order of class names, its version has the commit in it if built from a git clone
                v = dict(v, version=None, services={x['root']: dict(x, name='<class>' if 'swagger' in x['root'] else x['name']) for x in v['services']})
            return {self.text(k): self.data(x, k) for k, x in v.items()}
        if isinstance(v, list):
            if len(v) > 1000 and set(map(type, v)) == {int}:
                return '%d numbers, sha256 %s' % (len(v), sha(repr(v).encode()))  # a file
            return [self.data(x, key) for x in v]
        if isinstance(v, str):
            return self.text(v)
        if isinstance(v, int) and not isinstance(v, bool) and key.lower().endswith(('id', 'ids')) and self.is_new(v):
            return '<id %d>' % v
        return v


def paths(a, b, pairs, path=''):
    """the differences of two JSON values: (path, a, b)"""
    if isinstance(a, dict) and isinstance(b, dict):
        a = {pairs.key(k): v for k, v in a.items()}
        for k in list(a) + [k for k in b if k not in a]:
            yield from paths(a.get(k, '<missing>'), b.get(k, '<missing>'), pairs, '%s.%s' % (path, k))
    elif isinstance(a, list) and isinstance(b, list) and len(a) == len(b):
        for i, (x, y) in enumerate(zip(a, b)):
            yield from paths(x, y, pairs, '%s[%d]' % (path, i))
    elif not pairs.same(a, b):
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


def entry(data, name, normalizer):
    if name.endswith(('.xml', '.rels', '.csv', '.txt', '.log')):
        return normalizer.text(data.decode('utf-8', 'replace')).split('<si>')
    return sha(data)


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
            return 'zip', {n: entry(z.read(n), n, normalizer) for n in z.namelist() if n != 'docProps/core.xml'}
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
    if (answer.header('Content-Type') or '').startswith('application/vnd.sun.wadl+xml'):
        return 'wadl', wadl(text)
    if len(text) > 200000:
        return 'text', '%d bytes, sha256 %s' % (len(d), sha(d))
    text = normalizer.text(text)
    if re.match(r'(INFO|WARN\w*) - ', text):
        text = '\n'.join(sorted(text.splitlines(), key=lambda l: TOKEN.sub('<>', l)))  # log of a job: Perl goes through its hashes in any order
    return 'text', text


def headers(answer, normalizer):
    result = collections.OrderedDict()
    for k, v in answer.headers:
        if k.lower() not in IGNORED_HEADERS:
            result.setdefault(k.lower(), []).append(normalizer.text(v))
    return result


def short(v):
    s = v if isinstance(v, str) else json.dumps(v, ensure_ascii=False)
    return s if len(s) <= 300 else s[:300] + '...'


def compare_call(name, a, b, na, nb, servers, pairs):
    """[(where, value of the first server, value of the second)]"""
    result = []
    if a.status != b.status:
        result.append(('status', a.status, b.status))
    na.same = nb.same = {m.group(0) for m in TIMESTAMP.finditer(a.body.decode('latin-1'))} & {m.group(0) for m in TIMESTAMP.finditer(b.body.decode('latin-1'))}
    ka, va = body(servers[0], a, na)
    kb, vb = body(servers[1], b, nb)
    ha, hb = headers(a, na), headers(b, nb)
    if ka != kb:
        result.append(('body', ka + ' ' + short(va) if ka != 'pdf' else ka, kb + ' ' + short(vb) if kb != 'pdf' else kb))
    elif ka == 'pdf':
        result += compare_pdf(va, vb, na, nb, pairs)
    elif ka == 'text' and not pairs.same(va, vb):
        lines = [x for x in difflib.unified_diff(va.splitlines(), vb.splitlines(), lineterm='', n=0) if x[:1] in '+-' and x[:3] not in ('+++', '---')]
        result.append(('body', short('\n'.join(x[1:] for x in lines if x[0] == '-')), short('\n'.join(x[1:] for x in lines if x[0] == '+'))))
    elif ka != 'text':
        result += [('body' + p, x, y) for p, x, y in paths(va, vb, pairs)]
    for k in list(ha) + [k for k in hb if k not in ha]:
        x, y = ha.get(k), hb.get(k)
        if x and y and len(x) == len(y) and all(pairs.same(v, w) for v, w in zip(x, y)):
            continue
        if k == 'content-length' and x and y and ka in ('json', 'text', 'pdf', 'zip', 'wadl') and int(x[0]) == len(a.body) and int(y[0]) == len(b.body):
            continue  # the length is right, what differs in the body is listed if it has not to differ
        result.append(('header ' + k, '<missing>' if x is None else ' | '.join(x), '<missing>' if y is None else ' | '.join(y)))
    return result


PRINTED = re.compile(r'(\d{1,2})\. (January|February|March|April|May|June|July|August|September|October|November|December) (\d{4}) (\d\d):(\d\d)')


def pdf_page(stream, normalizer):
    """the content of a page with its text readable: fonts are embedded with two bytes for a glyph, 29 less than the character
    for those of ASCII; and with the time of the run, in the foot of the pages, replaced"""
    def text(m):
        t = re.sub(rb'\\(.)', rb'\1', m.group(1), flags=re.S)
        t = ''.join(chr(t[i] * 256 + t[i + 1] + 29) for i in range(0, len(t) - 1, 2))
        t = PRINTED.sub(lambda p: normalizer.timestamp(datetime.datetime.strptime(p.group(0), '%d. %B %Y %H:%M')), t)
        return ('(' + normalizer.text(t) + ') Tj').encode('utf-8')
    return re.sub(rb'\(((?:\\.|[^\\)])*)\) ?Tj', text, stream, flags=re.S).decode('utf-8', 'replace')


def of_font(dictionary, stream):
    """an embedded font, its maps of characters and glyphs, or the tables of the document with the positions of all that: not a
    picture and not a drawing (these have no binary content without being a picture)"""
    if re.search(rb'/Subtype\s*/(Image|Form)', dictionary):
        return False
    return bool(re.search(rb'/Length1|/Type\s*/(XRef|ObjStm)', dictionary)) or 'begincmap' in stream or '\0' in stream


def compare_pdf(a, b, na, nb, pairs):
    sa, sb = pdf_streams(a), pdf_streams(b)
    if len(sa) != len(sb):
        return [('pdf', '%d streams' % len(sa), '%d streams' % len(sb))]
    result, fonts, printed = [], [], False
    for i, ((da, x), (db, y)) in enumerate(zip(sa, sb)):
        if x == y:
            continue
        where = 'pdf stream %d' % i
        if re.search(rb'\bBT\b', x):
            x, y = pdf_page(x, na), pdf_page(y, nb)
            if pairs.same(x, y):
                printed = True
                continue
        else:
            x, y = na.text(x.decode('latin-1')), nb.text(y.decode('latin-1'))
            if pairs.same(x, y):
                continue
            (fonts if of_font(da, x) else result).append((where, short(x), short(y)))
            continue
        lines = [l for l in difflib.unified_diff(x.splitlines(), y.splitlines(), lineterm='', n=0) if l[:1] in '+-' and l[:3] not in ('+++', '---')]
        result.append((where, short('\n'.join(l[1:] for l in lines if l[0] == '-')), short('\n'.join(l[1:] for l in lines if l[0] == '+'))))
    # another time has other digits, so other glyphs are in the embedded fonts, and their sizes are in the tables
    return result + ([] if printed else fonts)


def wadl(text):
    """the description that Jersey makes: without its version, in an order of its own"""
    def canonical(e):
        return [e.tag, sorted((k, v) for k, v in e.attrib.items() if 'generatedBy' not in k), (e.text or '').strip(), sorted((canonical(c) for c in e), key=repr)]
    return canonical(ElementTree.fromstring(text))


def compare(servers, intended):
    """{rule or None: [(call, request, where, a, b)]}"""
    a, b = servers
    if a is b:
        return {}  # --only
    na, nb = Normalizer(a), Normalizer(b)
    found, pairs = collections.OrderedDict(), Pairs()

    def add(name, request, where, x, y):
        rule = next((text for text, matches in intended if matches(name, where, x, y)), None)
        found.setdefault(rule, []).append((name, request, where, x, y))

    for name in list(a.answers) + [n for n in b.answers if n not in a.answers]:
        x, y = a.answers.get(name), b.answers.get(name)
        if x is None or y is None:
            add(name, (x or y).request, 'call', 'sent' if x else 'not sent', 'sent' if y else 'not sent')
            continue
        document = 'swagger' in name and x.ok and y.ok  # another format, its operations are compared as a fact
        for where, v, w in compare_call(name, x, y, na, nb, servers, pairs):
            if document and (where.startswith('body') or where == 'header content-length'):
                continue
            add(name, x.request, where, v, w)
    for name in sorted(set(a.facts) | set(b.facts)):
        x, y = a.facts.get(name), b.facts.get(name)
        if list(paths(na.data(x), nb.data(y), pairs)):
            add(name, '', 'fact', x, y)
    return found
