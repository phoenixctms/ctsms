"""Minimal client for the ctsms REST API (standard library only).

Settings from environment variables, nothing is committed:
  CTSMS_REST_URL       base URL of the REST API, e.g. https://192.168.1.161/rest/ (default http://localhost:8080/ctsms-web/rest/)
  CTSMS_REST_USER      user name (basic auth)
  CTSMS_REST_PASSWORD  password
  CTSMS_REST_INSECURE  1 to accept a self-signed certificate (test VMs)
"""
import base64
import json
import os
import ssl
import sys
import urllib.error
import urllib.request

BASE = os.environ.get('CTSMS_REST_URL', 'http://localhost:8080/ctsms-web/rest/')
if not BASE.endswith('/'):
    BASE += '/'
CTX = ssl._create_unverified_context() if os.environ.get('CTSMS_REST_INSECURE') == '1' else None


def _auth():
    user = os.environ.get('CTSMS_REST_USER')
    password = os.environ.get('CTSMS_REST_PASSWORD')
    if not user or password is None:
        sys.exit('set CTSMS_REST_USER and CTSMS_REST_PASSWORD')
    return 'Basic ' + base64.b64encode(('%s:%s' % (user, password)).encode('utf-8')).decode('ascii')


def request(method, path, body=None, accept='application/json', timeout=300):
    """Returns (status, body bytes); an HTTP error status is returned, not raised."""
    data = json.dumps(body).encode('utf-8') if body is not None else None
    req = urllib.request.Request(BASE + path, data=data, method=method,
                                 headers={'Authorization': _auth(), 'Accept': accept, 'Content-Type': 'application/json'})
    try:
        with urllib.request.urlopen(req, context=CTX, timeout=timeout) as resp:
            return resp.status, resp.read()
    except urllib.error.HTTPError as e:
        return e.code, e.read()


def call(method, path, body=None):
    """JSON request; exits with the error response on a status >= 400."""
    status, data = request(method, path, body)
    if status >= 400:
        sys.exit('%s %s -> %s %s' % (method, path, status, data.decode('utf-8', 'replace')[:2000]))
    return json.loads(data) if data else None


def rows(page):
    """The rows of a paged list response."""
    return page['rows'] if isinstance(page, dict) and 'rows' in page else page
