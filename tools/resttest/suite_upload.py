"""Every multipart upload of the API: 8 forms and the 3 value uploads, each with the same cases. What was stored is read back
through the API and compared with what was sent."""
import json
import struct
import zlib

from client import query, sha, to_in

MB = 1024 * 1024
BOUNDARY = b'----resttest7d1b2c'
ALL_BYTES = bytes(range(256))
TEXT = 'Gr\u00fc\u00dfe, \u041f\u0440\u0438\u0432\u0435\u0442, "quoted"; \u20ac \U0001F600'
NAMES = {
    'plain': 'plain.png', 'spaces': 'with two  spaces.png', 'umlauts': '\u00dcbergr\u00f6\u00dfe \u00e4\u00f6\u00fc.png', 'cyrillic': '\u041f\u0440\u0438\u043c\u0435\u0440 \u0444\u0430\u0439\u043b\u0430.png',
    'quote': 'quo"te.png', 'semicolon': 'semi;colon.png', 'all': '\u00c4 "\u0424";\u00df & 100%.png', 'percent': '100%25 a+b.png', 'path': 'C:\\folder\\file.png', 'emoji': '\U0001F600.png',
}


def png(width=400, height=500, size=0):
    """a valid picture, filled up with every byte value behind its end"""
    def chunk(kind, data):
        return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))
    rows = b''.join(b'\0' + bytes((x % 256, y % 256, 128)[i] for x in range(width) for i in range(3)) for y in range(height))
    data = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 2, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(rows)) + chunk(b'IEND', b'')
    return data + (ALL_BYTES * ((size - len(data)) // 256 + 1))[:max(0, size - len(data))]


def quoted(name):
    """as browsers and curl before 7.81 do: in UTF-8, quotes and backslashes escaped"""
    return b'filename="' + name.replace('\\', '\\\\').replace('"', '\\"').encode('utf-8') + b'"'


def extended(name):
    return b"filename*=UTF-8''" + ''.join(c if c.isascii() and c.isalnum() or c in '.-_' else ''.join('%%%02X' % b for b in c.encode('utf-8')) for c in name).encode()


def part(name, content, filename=b'', mime=None, extra=b''):
    head = b'Content-Disposition: form-data; name="' + name.encode() + b'"' + (b'; ' + filename if filename else b'') + b'\r\n'
    if mime:
        head += b'Content-Type: ' + mime.encode() + b'\r\n'
    return head + extra + b'\r\n' + content


def multipart(parts, end=b'--\r\n', newline=b'\r\n'):
    body = b''.join(b'--' + BOUNDARY + b'\r\n' + p + b'\r\n' for p in parts) + b'--' + BOUNDARY + end
    return body if newline == b'\r\n' else body.replace(b'\r\n', newline)


class Form:
    limit = 5 * MB
    data = 'data'
    mime = 'image/png'

    def __init__(self, name, method, path, json_part, read, limit=None, text=None, data=None, mime=None, done=None):
        self.name, self.method, self.path, self.json_part, self.read = name, method, path, json_part, read
        self.text = text  # the field of the JSON for the text with all kinds of characters
        self.limit = limit or self.limit
        self.data = data or self.data
        self.mime = mime or self.mime
        self.done = done  # called with the answer when a case is through


def forms(s):
    e = s.entities
    doc = s.doc
    trial = e['trial']
    file_in = {'module': 'TRIAL_DOCUMENT', 'trialId': trial, 'logicalPath': '/rest/', 'title': 'rest', 'comment': 'rest', 'active': True, 'publicFile': True, 'allDepartments': True,
               'departmentIds': []}
    file_read = lambda a: ('/file/%d/head' % a['id'], '/file/%d' % a['id'])
    small = [part('json', json.dumps(file_in).encode()), part('data', png(), quoted('first.png'), 'image/png')]
    file_id = s.send('POST', '/file', multipart(small), content_type()).json()['id']

    def file_update():
        f = s.peek('/file/%d/head' % file_id)
        return dict(file_in, id=file_id, version=f['version'])

    input_field = s.peek('/inputfield/%d' % e['field_sketch'])
    input_in = to_in(input_field, doc['components']['schemas']['InputFieldInVO']['properties'], drop=('id', 'version', 'datas', 'mimeType', 'fileName'))
    input_in['fieldType'] = 'SKETCH'
    count = [0]

    def field_new():
        count[0] += 1
        return dict(input_in, name='rest field %s-%d' % (s.run, count[0]))

    field_id = s.send('POST', '/inputfield', multipart([part('json', json.dumps(dict(input_in, name='rest field ' + s.run)).encode()), part('data', png(), quoted('first.png'), 'image/png')]),
                      content_type()).json()['id']

    def field_update():
        return dict(input_in, name='rest field ' + s.run, id=field_id, version=s.peek('/inputfield/%d' % field_id)['version'])

    # a job that is not for cron is started at once, one JVM for each: 80 of them took all memory of a server with 12 GB
    types = [t for t in s.peek('/selectionset/trialjobtypes?trialId=%d&trialJobTypeId=' % trial) if t['daily']]
    in_type, out_type = (next((t for t in types if t[k]), None) for k in ('inputFile', 'outputFile'))
    if in_type is None or out_type is None:
        raise RuntimeError('no daily job types with files: run vm/settings.sh on the server first')
    job_in = {'typeId': in_type['id'], 'trialId': trial, 'emailRecipients': None}
    job_read = lambda a: ('/job/%d/file/head' % a['id'], '/job/%d/file' % a['id'])
    a = s.send('POST', '/job', json.dumps({'typeId': out_type['id'], 'trialId': trial, 'emailRecipients': None}).encode(), {'Content-Type': 'application/json'})
    if not a.ok:
        raise RuntimeError('job with an output file: %s' % a.body[:300])
    job_id = a.json()['id']

    def job_delete(a):
        # a trial has only one repeating job of a type
        d = s.send('DELETE', '/job/%d' % a['id'])
        if not d.ok:
            raise RuntimeError('job not deleted: %s' % d.body[:300])

    def job_update():
        j = s.peek('/job/%d' % job_id)
        return {'id': job_id, 'version': j['version'], 'status': 'OK', 'jobOutput': 'rest'}

    def image(kind, entity, **more):
        path = '/%s/%d/image' % (kind, e[entity])
        return Form('PUT /%s/' % kind, 'PUT', '/%s/' % kind, lambda: dict(more, id=e[entity], version=s.peek(path + '/head')['version']), lambda a: (path + '/head', path))

    # an attribute of the proband list with a file field; the test data has none
    tags = s.peek('/trial/%d/list/probandlistentrytag' % trial)['rows']
    position = max(t['position'] for t in tags) + 10
    tag = to_in(s.peek('/probandlistentrytag/%d' % e['tag0']), doc['components']['schemas']['ProbandListEntryTagInVO']['properties'], drop=('id', 'version'))
    tag.update(fieldId=e['field_file'], position=position, ref='rest_' + s.run, externalId=None, jsVariableName=None, jsValueExpression=None, jsOutputExpression=None, title='rest', comment=None, stratification=False,
               randomize=False)
    a = s.send('POST', '/probandlistentrytag', json.dumps(tag).encode(), {'Content-Type': 'application/json'})
    if not a.ok:
        raise RuntimeError('proband list attribute: %s' % a.body[:300])
    s.tag_file = a.json()['id']

    def value(name, path, get, ids):
        def json_part():
            a = s.send('GET', get)
            rows = a.json().get('rows') or [{}]
            v = rows[0] if isinstance(rows, list) else rows
            return [dict(ids, id=v.get('id'), version=v.get('version'))]
        return Form(name, 'PUT', path, json_part, lambda a: ('%s%d/file/head' % (path, a['rows'][0]['id']), '%s%d/file' % (path, a['rows'][0]['id'])), data='data_0', mime='text/plain')  # the only type the test data's field allows

    return [
        Form('POST /file', 'POST', '/file', lambda: dict(file_in), file_read, 30 * MB, 'comment'),
        Form('PUT /file', 'PUT', '/file', file_update, file_read, 30 * MB, 'title'),
        Form('POST /inputfield/', 'POST', '/inputfield/', field_new, lambda a: ('/inputfield/%d/image/head' % a['id'], '/inputfield/%d/image' % a['id']), text='title'),
        Form('PUT /inputfield/', 'PUT', '/inputfield/', field_update, lambda a: ('/inputfield/%d/image/head' % a['id'], '/inputfield/%d/image' % a['id']), text='title'),
        Form('POST /job/', 'POST', '/job/', lambda: dict(job_in), job_read, done=job_delete),
        Form('PUT /job/', 'PUT', '/job/', job_update, job_read, text='jobOutput'),
        image('proband', 'proband2'), image('staff', 'staff2', showCv=True),
        value('PUT /ecrffieldvalue/', '/ecrffieldvalue/', '/ecrfstatusentry/%d/ecrffieldvalue/%d?visit_id=%d' % (e['entry5'], e['ecrf0_file'], e['visit0']),
              {'listEntryId': e['entry5'], 'ecrfFieldId': e['ecrf0_file'], 'visitId': e['visit0'], 'repeatIndex': None, 'index': None}),
        value('PUT /inquiryvalue/', '/inquiryvalue/', '/proband/%d/inquiryvalue/%d' % (e['proband3'], e['inquiry_file']), {'probandId': e['proband3'], 'inquiryId': e['inquiry_file']}),
        value('PUT /probandlistentrytagvalue/', '/probandlistentrytagvalue/', '/probandlistentry/%d/tagvalue/%d' % (e['entry3'], s.tag_file), {'listEntryId': e['entry3'], 'tagId': s.tag_file}),
    ]


def content_type(value=None):
    return {'Content-Type': value or 'multipart/form-data; boundary=' + BOUNDARY.decode()}


def run(s, doc):
    s.doc = doc
    s.parallel([lambda f=f: cases(s, f) for f in forms(s)], 4)


def cases(s, f):
    def js(**more):
        v = f.json_part()
        if isinstance(v, list):
            v[0].update(more)
        else:
            v.update(more)
        return part('json', json.dumps(v, ensure_ascii=False).encode('utf-8'))

    def send(case, parts, content=None, name=None, headers=None, body=None):
        """parts: functions, as the version of the entity changes with every call"""
        label = '%s, %s' % (f.name, case)
        if body is None:
            body = multipart([p() if callable(p) else p for p in parts])
        a = s.call(label, f.method, f.path, body, content_type() if headers is None else headers)
        if a.ok:
            head, stream = f.read(a.json())
            h = s.get(label + ', read back head', head)
            b = s.get(label + ', read back', stream)
            if content is not None:
                s.fact(label + ': read back what was sent', b.ok and b.body == content)
            if name is not None and h.ok and h.body:
                s.fact(label + ': file name kept', h.json().get('fileName') == name)
            if f.done:
                f.done(a.json())
        return a

    def data(content, name=quoted('small.png'), mime=f.mime):
        return part(f.data, content, name, mime)

    small = png()
    send('small file', [js, data(small)], small, 'small.png')
    send('empty file', [js, data(b'')])
    send('every byte value', [js, data(png(size=1000), quoted('bytes.png'))], png(size=1000), 'bytes.png')
    send('no picture, every byte value', [js, data(ALL_BYTES * 3, quoted('bytes.bin'), 'application/octet-stream')], ALL_BYTES * 3)
    send('content like a boundary', [js, data(png() + b'\r\n--' + BOUNDARY[:-2] + b'\r\n\r\n--\r\n', quoted('boundary.png'))], png() + b'\r\n--' + BOUNDARY[:-2] + b'\r\n\r\n--\r\n')
    for case, size in (('above 2 MB', 2 * MB + 12345), ('at the limit', f.limit), ('1 byte above the limit', f.limit + 1), ('1 MB above the limit', f.limit + MB)):
        content = png(size=size)
        send(case, [js, data(content, quoted('large.png'))], content)
    for kind, name in NAMES.items():
        send('filename, ' + kind, [js, data(small, quoted(name))], small, name)
        send('filename*, ' + kind, [js, data(small, extended(name))], small, name)
    send('filename and filename*', [js, data(small, quoted('fallback.png') + b'; ' + extended(NAMES['cyrillic']))], small, NAMES['cyrillic'])
    send('filename* and filename', [js, data(small, extended(NAMES['cyrillic']) + b'; ' + quoted('fallback.png'))], small, NAMES['cyrillic'])
    send('filename in latin-1', [js, data(small, b'filename="' + NAMES['umlauts'].encode('latin-1') + b'"')], small, NAMES['umlauts'])
    send('filename* in latin-1', [js, data(small, b"filename*=ISO-8859-1''%DCber.png")], small, '\u00dcber.png')
    send('filename* with a language', [js, data(small, b"filename*=UTF-8'de'%C3%9Cber.png")], small, '\u00dcber.png')
    send('filename* malformed', [js, data(small, b'filename*=%ZZ.png')], small)
    send('filename without quotes', [js, data(small, b'filename=token.png')], small, 'token.png')
    send('filename percent encoded quote', [js, data(small, b'filename="quo%22te.png"')], small)
    send('filename empty', [js, data(small, b'filename=""')], small)
    send('no filename', [js, data(small, b'')], small)
    send('no content type of the file', [js, data(small, mime=None)], small)
    send('unknown content type of the file', [js, data(small, mime='application/x-resttest')], small)
    send('invalid content type of the file', [js, data(small, mime='nonsense')], small)
    send('content type of the file with a charset', [js, data(small, mime='image/png; charset=UTF-8')], small)
    send('json and xml as file', [js, part(f.data, b'{"a": [1, 2]}', quoted('a.json'), 'application/json')], b'{"a": [1, 2]}')
    if f.text:
        a = send('text of all kinds', [lambda: js(**{f.text: TEXT}), data(small)], small)
        s.fact(f.name + ': text of all kinds kept', a.ok and a.json().get(f.text) == TEXT)
        send('text of all kinds, json with charset', [lambda: js(**{f.text: TEXT}).replace(b'\r\n\r\n', b'\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n', 1), data(small)], small)
        latin = send('text, json in latin-1',
                     [lambda: js(**{f.text: '\u00dcber'}).replace(b'\r\n\r\n', b'\r\nContent-Type: application/json; charset=ISO-8859-1\r\n\r\n', 1).replace('\u00dcber'.encode('utf-8'), b'\xdcber'), data(small)], small)
        s.fact(f.name + ': text in latin-1 kept', latin.ok and latin.json().get(f.text) == '\u00dcber')
        send('text, json in UTF-8 that is declared as text/plain in latin-1',
             [lambda: js(**{f.text: '\u00dcber'}).replace(b'\r\n\r\n', b'\r\nContent-Type: text/plain; charset=ISO-8859-1\r\n\r\n', 1), data(small)], small)
    send('file before json', [data(small), js], small)
    send('json with a file name', [lambda: js().replace(b'name="json"', b'name="json"; filename="blob"', 1), data(small)], small)
    send('json missing', [data(small)])
    send('file missing', [js])
    send('no parts', [])
    send('json twice', [js, js, data(small)], small)
    send('file twice', [js, data(small), data(png(4, 4), quoted('second.png'))])
    send('unknown part', [js, data(small), part('other', b'text')], small)
    send('json empty', [part('json', b''), data(small)])
    send('json null', [part('json', b'null'), data(small)])
    send('json invalid', [part('json', b'{"id": '), data(small)])
    send('json of the wrong kind', [part('json', b'"text"'), data(small)])
    send('json with a wrong date', [lambda: js(fileTimestamp='yesterday', datePreset='yesterday', dateValue='yesterday'), data(small)], small)
    send('transfer encoding of the part', [js, part(f.data, b'aGVsbG8=', quoted('b64.png'), 'image/png', b'Content-Transfer-Encoding: base64\r\n')])
    full = lambda: multipart([js(), data(small)])
    send('wrong content type', None, headers=content_type('text/plain'), body=full())
    send('no content type', None, headers={}, body=full())
    send('content type without boundary', None, headers=content_type('multipart/form-data'), body=full())
    send('content type with another boundary', None, headers=content_type('multipart/form-data; boundary=other'), body=full())
    send('content type multipart/mixed', None, headers=content_type('multipart/mixed; boundary=' + BOUNDARY.decode()), body=full())
    send('boundary in quotes', None, small, 'small.png', headers=content_type('multipart/form-data; boundary="%s"' % BOUNDARY.decode()), body=full())
    send('content type in capitals', None, small, 'small.png', headers=content_type('Multipart/Form-Data; Boundary=' + BOUNDARY.decode()), body=full())
    send('end missing', None, headers=content_type(), body=multipart([js(), data(small)], end=b''))
    send('cut off in the file', None, headers=content_type(), body=multipart([js(), data(png(size=5000))])[:-3000])
    send('empty body', None, headers=content_type(), body=b'')
    send('text before the first part', None, small, 'small.png', headers=content_type(), body=b'preamble\r\n' + full() + b'epilogue')
    send('chunked', None, small, 'small.png', headers=content_type(), body=chunks(full(), 700))
    large = png(size=3 * MB)
    send('chunked, above 2 MB', None, large, headers=content_type(), body=chunks(multipart([js(), data(large)]), 65536))
    send('Accept text/html', None, headers=dict(content_type(), Accept='text/html'), body=full())
    # the same path with JSON: the file in the JSON
    v = f.json_part()
    content = {'fileName': NAMES['cyrillic'], 'mimeType': f.mime, 'datas': [x - 256 if x > 127 else x for x in small]}
    if f.data == 'data_0':
        v[0]['fileValue'] = content
    else:
        v.update(content)
    path = f.path.rstrip('/')
    a = s.call(f.name + ', as JSON', f.method, path, v)
    if a.ok and f.name not in ('PUT /proband/', 'PUT /staff/'):  # JSON of these is the entity, not its picture
        head, stream = f.read(a.json())
        h = s.get(f.name + ', as JSON, read back head', head)
        b = s.get(f.name + ', as JSON, read back', stream)
        s.fact(f.name + ', as JSON: read back what was sent', b.body == small and h.json()['fileName'] == NAMES['cyrillic'])
        if f.done:
            f.done(a.json())
    if f.data == 'data_0':
        send('file in the JSON of the form', [part('json', json.dumps(v).encode()), data(small)])
        send('part without an element', [js, data(small), part('data_7', small, quoted('x.png'), 'image/png')])
        send('same element twice', [js, data(small), part('data_00', small, quoted('x.png'), 'image/png')])


def chunks(data, size):
    return [data[i:i + size] for i in range(0, len(data), size)]
