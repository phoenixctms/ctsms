"""HTTP client of the REST test: sends the calls to one server and keeps the answers. Only the standard library."""
import base64
import collections
import concurrent.futures
import hashlib
import http.client
import json
import ssl
import threading
import time
import urllib.parse
import zlib

TIMEOUT = 300
HOST = 'resttest.example'


class Answer:
    def __init__(self, status, headers, body, request):
        self.status = status
        self.headers = headers  # [(name, value)] in the order of the response
        self.request = request
        # large answers are kept compressed: the files of the test repeat themselves, and together they have some hundred MB
        self.packed = len(body) > 100000
        self.data = zlib.compress(body, 1) if self.packed else body

    @property
    def body(self):
        return zlib.decompress(self.data) if self.packed else self.data

    @body.setter
    def body(self, body):
        self.data, self.packed = body, False

    def header(self, name):
        return next((v for k, v in self.headers if k.lower() == name.lower()), None)

    def json(self):
        return json.loads(self.body.decode('utf-8'))

    @property
    def ok(self):
        return 200 <= self.status < 300


class Server:
    """One of the two servers. The suites run once per server, in a thread of its own, and give every call a name:
    the answers of the two servers are compared by name."""

    def __init__(self, label, url, user, password, entities):
        u = urllib.parse.urlsplit(url)
        self.label, self.url, self.https = label, url.rstrip('/'), u.scheme == 'https'
        self.host, self.port, self.prefix = u.hostname, u.port, u.path.rstrip('/') + '/rest'
        self.user, self.password = user, password
        self.entities = entities
        self.answers = collections.OrderedDict()
        self.facts = collections.OrderedDict()
        self.lock = threading.Lock()
        self.local = threading.local()
        self.ctx = ssl._create_unverified_context()
        self.start = time.time()
        self.auth = None
        self.order = 0

    # --- sending

    def connection(self, fresh=False):
        c = getattr(self.local, 'connection', None)
        if c is None or fresh:
            if c is not None:
                c.close()
            c = http.client.HTTPSConnection(self.host, self.port, timeout=TIMEOUT, context=self.ctx) if self.https \
                else http.client.HTTPConnection(self.host, self.port, timeout=TIMEOUT)
            self.local.connection = c
        return c

    def send(self, method, path, body=None, headers=(), auth=True):
        """headers: dict or list of pairs; a name can occur twice, values can be bytes. auth: True = the JWT of the run"""
        headers = list(headers.items()) if isinstance(headers, dict) else list(headers)
        if auth is True:
            headers.insert(0, ('Authorization', self.auth))
        elif auth:
            headers.insert(0, ('Authorization', auth))
        if not any(k.lower() == 'host' for k, _ in headers):
            # the same for both servers, as answers have addresses in them
            headers.insert(0, ('Host', HOST))
        names = {k.lower() for k, _ in headers}
        chunked = body is not None and not isinstance(body, bytes)
        # a call that changes something is never sent twice: a new connection for it, as an idle one may be closed already
        again = method in ('GET', 'HEAD', 'OPTIONS')
        for attempt in (0, 1):
            c = self.connection(attempt > 0 or not again)
            try:
                c.putrequest(method, self.prefix + path, skip_host=True, skip_accept_encoding=True)
                for k, v in headers:
                    c.putheader(k, v)
                if chunked:
                    c.putheader('Transfer-Encoding', 'chunked')
                elif 'content-length' not in names and (body is not None or method in ('POST', 'PUT', 'PATCH')):
                    c.putheader('Content-Length', str(len(body or b'')))
                c.endheaders()
                try:
                    if chunked:
                        for part in body:
                            c.send(b'%x\r\n' % len(part) + part + b'\r\n')
                        c.send(b'0\r\n\r\n')
                    elif body:
                        c.send(body)
                except ConnectionError:
                    pass  # the server does not want the rest of the body, its answer may be there already
                r = c.getresponse()
                data = r.read()
                if r.will_close:
                    c.close()
                    self.local.connection = None
                return Answer(r.status, r.getheaders(), data, '%s %s' % (method, path))
            except (http.client.RemoteDisconnected, ConnectionError, ssl.SSLError):
                # the server has closed the idle connection
                self.local.connection = None
                if attempt or not again:
                    raise
            except Exception:
                # half a request was written
                self.local.connection = None
                raise

    # --- calls that are compared

    def keep(self, name, answer):
        with self.lock:
            if name in self.answers:
                raise ValueError('two calls with the name ' + name)
            self.answers[name] = answer
        return answer

    def call(self, name, method, path, body=None, headers=(), auth=True):
        if isinstance(body, dict) or isinstance(body, list) and not (body and isinstance(body[0], bytes)):
            body = json.dumps(body, ensure_ascii=False).encode('utf-8')
            headers = [('Content-Type', 'application/json')] + (list(headers.items()) if isinstance(headers, dict) else list(headers))
        elif isinstance(body, str):
            body = body.encode('utf-8')
        try:
            answer = self.send(method, path, body, headers, auth)
        except (OSError, http.client.HTTPException) as e:
            answer = Answer(0, [], type(e).__name__.encode(), '%s %s' % (method, path))
        return self.keep(name, answer)

    def get(self, name, path, headers=(), auth=True):
        return self.call(name, 'GET', path, None, headers, auth)

    def fact(self, name, value):
        """something the test has found out itself (e.g. the file read back is the one sent): compared too, and has to be
        true where it is a bool"""
        with self.lock:
            self.facts[name] = value
        return value

    def peek(self, path):
        """a call that is not compared, e.g. for the version of an entity"""
        a = self.send('GET', path)
        if not a.ok:
            raise RuntimeError('%s: GET %s: %s %s' % (self.label, path, a.status, a.body[:300]))
        return a.json()

    def login(self):
        a = self.send('POST', '/tools/login', auth=basic(self.user, self.password))
        if not a.ok:
            raise SystemExit('%s: login failed: %s %s' % (self.url, a.status, a.body[:300]))
        self.auth = 'Bearer ' + a.json()

    def parallel(self, jobs, workers):
        """jobs: functions without arguments. The first error ends the run."""
        with concurrent.futures.ThreadPoolExecutor(workers) as pool:
            for f in [pool.submit(j) for j in jobs]:
                f.result()


def basic(user, password, charset='utf-8'):
    return 'Basic ' + base64.b64encode((user + ':' + password).encode(charset)).decode()


def sha(data):
    return hashlib.sha256(data).hexdigest()


def q(value):
    return urllib.parse.quote(str(value), safe='')


def query(params):
    return ('?' + urllib.parse.urlencode(params, doseq=True)) if params else ''


def to_in(out, fields, drop=()):
    """An In-VO from an Out-VO as the API gives it: the fields of the same name, for xxxId and xxxIds the ids of xxx."""
    result = {}
    for f in fields:
        if f in drop or f.startswith('set') and f[3:4].isupper():
            continue
        if f in out:
            v = out[f]
            if isinstance(v, dict):
                # an entity by its id, an enumeration value by the field that is not its name ({sex: MALE, name: male})
                v = v['id'] if 'id' in v else next((x for k, x in v.items() if not k.lower().startswith('name') and isinstance(x, str)), None)
            result[f] = v
        elif f.endswith('Id') and f[:-2] in out:
            v = out[f[:-2]]
            result[f] = v.get('id') if isinstance(v, dict) else v
        elif f.endswith('Ids'):
            v = next((out[n] for n in (f[:-3] + 's', f[:-3] + 'es', f[:-4] + 'ies') if n in out), None)
            if v is not None:
                result[f] = [x['id'] if isinstance(x, dict) else x for x in v]
    return result
