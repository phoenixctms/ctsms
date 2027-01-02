"""Headless Edge or Chrome over the DevTools protocol, standard library only: starts a browser of its own (own port, own
profile folder), opens pages in separate contexts (own cookies, so own logins) and collects what goes wrong in them."""
import base64
import json
import os
import re
import shutil
import socket
import struct
import subprocess
import tempfile
import time
import urllib.request

BROWSERS = [r'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe', r'C:\Program Files\Google\Chrome\Application\chrome.exe', '/usr/bin/chromium', '/usr/bin/google-chrome']


class Socket:
    """the client side of a WebSocket"""

    def __init__(self, url, timeout=60):
        host, path = url[len('ws://'):].split('/', 1)
        name, port = host.rsplit(':', 1)
        self.s = socket.create_connection((name.strip('[]'), int(port)), timeout)
        key = base64.b64encode(os.urandom(16)).decode()
        self.s.sendall(('GET /%s HTTP/1.1\r\nHost: %s\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Key: %s\r\nSec-WebSocket-Version: 13\r\n\r\n' % (path, host, key)).encode())
        self.buffer = b''
        while b'\r\n\r\n' not in self.buffer:
            data = self.s.recv(4096)
            if not data:
                raise IOError('the browser has closed the connection')
            self.buffer += data
        head, self.buffer = self.buffer.split(b'\r\n\r\n', 1)
        if b' 101 ' not in head.split(b'\r\n')[0]:
            raise IOError(head.decode())

    def _read(self, n):
        while len(self.buffer) < n:
            data = self.s.recv(65536)
            if not data:
                raise IOError('the browser closed the connection')
            self.buffer += data
        data, self.buffer = self.buffer[:n], self.buffer[n:]
        return data

    def send(self, text, opcode=1):
        data, mask = text.encode(), os.urandom(4)
        n = len(data)
        head = bytes([0x80 | opcode]) + (bytes([0x80 | n]) if n < 126 else bytes([0x80 | 126]) + struct.pack('>H', n) if n < 65536 else bytes([0x80 | 127]) + struct.pack('>Q', n))
        pad = (mask * (n // 4 + 1))[:n]
        self.s.sendall(head + mask + (int.from_bytes(data, 'big') ^ int.from_bytes(pad, 'big')).to_bytes(n, 'big'))

    def receive(self, timeout):
        """the next message, None if there is none within the timeout"""
        parts = []
        while True:
            if not self.buffer:
                self.s.settimeout(timeout)
                try:
                    self.buffer = self.s.recv(65536)
                except (socket.timeout, BlockingIOError):
                    return None
                finally:
                    self.s.settimeout(60)
                if not self.buffer:
                    raise IOError('the browser closed the connection')
            a, b = self._read(2)
            n = b & 127
            if n == 126:
                n = struct.unpack('>H', self._read(2))[0]
            elif n == 127:
                n = struct.unpack('>Q', self._read(8))[0]
            data = self._read(n)
            if a & 15 == 9:
                self.send('', 10)
            elif a & 15 == 8:
                raise IOError('the browser closed the connection')
            elif a & 15 < 3:
                parts.append(data)
                if a & 0x80:
                    return b''.join(parts).decode('utf-8', 'replace')


class Browser:

    def __init__(self, executable=None, port=0):
        executable = executable or next(b for b in BROWSERS if os.path.exists(b))
        if not port:
            with socket.socket() as s:
                s.bind(('127.0.0.1', 0))
                port = s.getsockname()[1]
        self.port = port
        self.profile = tempfile.mkdtemp(prefix='pagewalk-')
        self.process = subprocess.Popen([executable, '--headless=new', '--remote-debugging-port=%d' % port, '--user-data-dir=' + self.profile, '--ignore-certificate-errors', '--no-first-run', '--no-default-browser-check',
                                         '--disable-popup-blocking', '--remote-allow-origins=*', '--hide-scrollbars', '--use-fake-device-for-media-stream', '--use-fake-ui-for-media-stream', '--lang=en-US', '--disable-extensions', '--disable-sync', '--disable-component-update', '--disable-background-networking',
                                         '--disable-renderer-backgrounding', '--disable-backgrounding-occluded-windows', 'about:blank'],
                                        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        for _ in range(100):
            try:
                self.version = self._get('/json/version')
                break
            except OSError:
                time.sleep(.1)
        else:
            self.close()
            raise IOError('the browser does not answer on port %d' % port)
        self.root = Connection(self.version['webSocketDebuggerUrl'])

    def _get(self, path):
        for host in ('127.0.0.1', '[::1]'):
            try:
                with urllib.request.urlopen('http://%s:%d%s' % (host, self.port, path), timeout=5) as r:
                    return json.load(r)
            except OSError as e:
                error = e
        raise error

    def page(self, **options):
        context = self.root.command('Target.createBrowserContext')['browserContextId']
        target = self.root.command('Target.createTarget', url='about:blank', browserContextId=context)['targetId']
        host = self.version['webSocketDebuggerUrl'].split('/devtools/')[0]
        return Page('%s/devtools/page/%s' % (host, target), **options)

    def close(self):
        # ends this browser with all its processes; the profile folder can be deleted only after that
        try:
            self.root.command('Browser.close', timeout=5)
            self.process.wait(10)
        except (AttributeError, OSError, TimeoutError, subprocess.TimeoutExpired):
            self.process.kill()
        for _ in range(20):
            shutil.rmtree(self.profile, ignore_errors=True)
            if not os.path.exists(self.profile):
                break
            time.sleep(.2)


class Connection:

    def __init__(self, url):
        self.socket = Socket(url)
        self.n = 0

    def event(self, method, params):
        pass

    def pump(self, timeout=0.001):
        """handles the events that have arrived"""
        while True:
            text = self.socket.receive(timeout)
            if text is None:
                return
            m = json.loads(text)
            if 'method' in m:
                self.event(m['method'], m['params'])
            timeout = 0.001

    def post(self, method, **params):
        """a command whose answer is not needed"""
        self.n += 1
        self.socket.send(json.dumps(dict(id=self.n, method=method, params=params)))
        return self.n

    def command(self, method, timeout=60, **params):
        n = self.post(method, **params)
        end = time.time() + timeout
        while True:
            left = end - time.time()
            text = self.socket.receive(left) if left > 0 else None
            if text is None:
                raise TimeoutError('%s: no answer within %d s' % (method, timeout))
            m = json.loads(text)
            if m.get('id') == n:
                if 'error' in m:
                    raise RuntimeError('%s: %s' % (method, m['error'].get('message')))
                return m['result']
            if 'method' in m:
                self.event(m['method'], m['params'])


class Page(Connection):
    """A page with an own login. errors: what went wrong since take_errors() (script errors, failed requests, ajax errors)."""

    def __init__(self, url, width=1600, height=2000, scripts=()):
        super().__init__(url)
        self.errors, self.requests, self.responses, self.dialogs, self.sent = [], {}, [], [], []
        self.last, self.expected, self.document = time.time(), None, None
        for domain in ('Page', 'Runtime', 'Log', 'Network'):
            self.command(domain + '.enable')
        self.command('Emulation.setDeviceMetricsOverride', width=width, height=height, deviceScaleFactor=1, mobile=False)
        for s in scripts:
            self.command('Page.addScriptToEvaluateOnNewDocument', source=s)

    def event(self, method, p):
        if method == 'Runtime.exceptionThrown':
            d = p['exceptionDetails']
            e = d.get('exception') or {}
            self.errors.append(dict(kind='script', text=(e.get('description') or str(e.get('value') or d.get('text'))).split('\n    at ')[0][:500], where=d.get('url') or ''))
        elif method == 'Runtime.consoleAPICalled' and p['type'] in ('error', 'assert'):
            self.errors.append(dict(kind='console', text=' '.join(str(a.get('value', a.get('description', ''))) for a in p['args'])[:500], where=''))
        elif method == 'Log.entryAdded' and p['entry']['level'] == 'error' and p['entry']['source'] != 'network':
            self.errors.append(dict(kind='log', text=p['entry']['text'][:500], where=p['entry'].get('url') or ''))
        elif method == 'Page.javascriptDialogOpening':
            self.dialogs.append('%s: %s' % (p['type'], p['message']))
            self.post('Page.handleJavaScriptDialog', accept=True)
        elif method == 'Page.frameNavigated' and not p['frame'].get('parentId'):
            self.document = p['frame']['loaderId']
            # those of the page before are never reported as finished
            self.requests = {k: v for k, v in self.requests.items() if v[1] == self.document}
        elif method == 'Network.requestWillBeSent':
            if p.get('type') in ('Document', 'XHR', 'Fetch', 'Script', 'Stylesheet') and not p['request']['url'].startswith('blob:'):
                # pictures and fonts do not change the state of a page; the browser does not report the end of a request for a blob
                self.requests[p['requestId']] = p['request']['url'], p['loaderId']
            self.sent.append(p['request']['method'] + ' ' + p['request']['url'])
            self.last = time.time()
        elif method == 'Network.responseReceived':
            r = p['response']
            if r['status'] >= 400:
                self.errors.append(dict(kind='http %d' % r['status'], text=r['url'], where=''))
            if 'xml' in r['mimeType']:
                self.responses.append(p['requestId'])
        elif method == 'Network.loadingFinished':
            self.requests.pop(p['requestId'], None)
            self.last = time.time()
        elif method == 'Network.loadingFailed':
            url = self.requests.pop(p['requestId'], ('picture or font',))[0]
            self.last = time.time()
            if not p.get('canceled'):
                self.errors.append(dict(kind='request failed', text='%s %s' % (p.get('errorText'), url), where=''))

    def take_errors(self):
        """the errors since the last call, with those of partial responses (answered with status 200)"""
        for r in self.responses:
            try:
                body = self.command('Network.getResponseBody', requestId=r)['body']
            except RuntimeError:
                continue  # gone with the page it belonged to
            if '<error>' in body:
                self.errors.append(dict(kind='ajax error', text=body[body.index('<error>'):][:500], where=''))
        self.responses = []
        e, self.errors = self.errors, []
        return e

    def evaluate(self, expression, timeout=60):
        r = self.command('Runtime.evaluate', timeout, expression=expression, returnByValue=True, awaitPromise=True)
        if 'exceptionDetails' in r:
            d = r['exceptionDetails']
            raise RuntimeError(((d.get('exception') or {}).get('description') or d.get('text') or '?')[:600])
        return r['result'].get('value')

    def navigate(self, url):
        r = self.command('Page.navigate', url=url)
        if r.get('errorText'):
            raise IOError('%s: %s' % (url, r['errorText']))
        # until this document is there the old one still answers
        self.expected = r.get('loaderId')

    def wait(self, busy, quiet=.15, timeout=30):
        """Waits until no request is open and the script expression busy is null, both for the time quiet. Returns None, or what it was still waiting for"""
        end, since, reason = time.time() + timeout, None, None
        while time.time() < end:
            self.pump(.02)
            try:
                if self.expected and self.document == self.expected:
                    self.expected = None
                reason = 'the new page' if self.expected else 'request ' + next(iter(self.requests.values()))[0] if self.requests else self.evaluate(busy)
            except RuntimeError as e:
                reason = str(e)  # the page is being replaced
            now = time.time()
            if reason:
                since = None
            elif since is None:
                since = now
            elif now - max(since, self.last) >= quiet:
                return None
        self.requests.clear()
        return reason or 'changes all the time'

    def mouse(self, x, y):
        for type in ('mouseMoved', 'mousePressed', 'mouseReleased'):
            self.command('Input.dispatchMouseEvent', type=type, x=x, y=y, **({} if type == 'mouseMoved' else dict(button='left', clickCount=1)))

    def park(self):
        """takes the mouse off the elements, so that no tooltip stays"""
        self.command('Input.dispatchMouseEvent', type='mouseMoved', x=1, y=1)

    def type(self, text):
        """types a text as from the keyboard: components react to the keys, or to the input only after a key was pressed"""
        for c in text:
            # a code only where it is the same for all keyboards; the numbers of other characters are those of other keys
            code = dict(windowsVirtualKeyCode=ord(c.upper()), code=('Digit' if c.isdigit() else 'Key') + c.upper()) if re.match('[a-zA-Z0-9]', c) else {}
            self.command('Input.dispatchKeyEvent', type='keyDown', key=c, text=c, **code)
            self.command('Input.dispatchKeyEvent', type='keyUp', key=c, **code)

    def key(self, key, number):
        """presses a key that is no character; its name and its code are the same"""
        for type in ('rawKeyDown', 'keyUp'):
            self.command('Input.dispatchKeyEvent', type=type, key=key, code=key, windowsVirtualKeyCode=number)

    def screenshot(self, path):
        # the window only (it is high enough for most pages): captureBeyondViewport would resize the page
        data = self.command('Page.captureScreenshot', format='webp', quality=50)['data']
        with open(path, 'wb') as f:
            f.write(base64.b64decode(data))
