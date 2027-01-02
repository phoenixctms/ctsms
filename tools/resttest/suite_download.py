"""Files, PDFs and pictures: ranges, conditions, HEAD, other users, files of every kind and size."""
import json

from suite_upload import ALL_BYTES, MB, NAMES, content_type, multipart, part, png, quoted


def run(s, doc):
    e = s.entities
    kinds = {
        'text': ('text/plain', 'Gr\u00fc\u00dfe'.encode('utf-8'), 'a.txt'), 'html': ('text/html', b'<html><script>alert(1)</script></html>', 'a.html'), 'svg': ('image/svg+xml', b'<svg xmlns="http://www.w3.org/2000/svg"/>', 'a.svg'),
        'json': ('application/json', b'{"b": 1, "a": "\xc3\x9c"}', 'a.json'), 'json invalid': ('application/json', b'{{{', 'b.json'), 'xml': ('application/xml', b'<a>\xc3\x9c</a>', 'a.xml'),
        'binary': ('application/octet-stream', ALL_BYTES * 50, 'a.bin'), 'zip': ('application/zip', b'PK\5\6' + b'\0' * 18, 'a.zip'), 'csv': ('text/csv', b'a;b\r\n1;\xfc\r\n', 'a.csv'),
        'xlsx': ('application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', ALL_BYTES, 'a.xlsx'), 'pdf': ('application/pdf', b'%PDF-1.4\nnot really', 'a.pdf'), 'large': ('image/png', png(size=9 * MB), 'large.png'),
    }
    modules = {'TRIAL_DOCUMENT': ('trialId', 'trial'), 'PROBAND_DOCUMENT': ('probandId', 'proband4'), 'STAFF_DOCUMENT': ('staffId', 'staff3'), 'COURSE_DOCUMENT': ('courseId', 'course1'),
               'INVENTORY_DOCUMENT': ('inventoryId', 'inventory2'), 'MASS_MAIL_DOCUMENT': ('massMailId', 'mail1'), 'DEPARTMENT_DOCUMENT': ('departmentId', 'department')}
    files = {}

    def store(label, module, mime, content, name, public=True):
        field, entity = modules[module]
        v = {'module': module, field: e[entity], 'logicalPath': '/download-%s/' % s.run, 'title': label, 'active': True, 'publicFile': public, 'allDepartments': True, 'departmentIds': []}
        a = s.call('download: store ' + label, 'POST', '/file', multipart([part('json', json.dumps(v).encode()), part('data', content, quoted(name), mime)]), content_type())
        if a.ok:
            files[label] = (a.json()['id'], content)

    for k, (mime, content, name) in kinds.items():
        store(k, 'TRIAL_DOCUMENT', mime, content, name)
    store('not public', 'TRIAL_DOCUMENT', 'text/plain', b'secret', NAMES['cyrillic'], False)
    for m in modules:
        store(m, m, 'image/png', png(), NAMES['all'])
    jobs = []
    for label, (i, content) in files.items():
        def read(label=label, i=i, content=content):
            a = s.get('download: file ' + label, '/file/%d' % i)
            s.fact('download: %s is what was sent' % label, a.body == content)
            s.call('download: HEAD file ' + label, 'HEAD', '/file/%d' % i)
            s.get('download: public file %s, no login' % label, '/tools/file/%d' % i, auth=False)
        jobs.append(read)
    for name, p in (('path', '/download-%s/a.txt' % s.run), ('unknown', '/download/none.txt'), ('missing', None)):
        jobs.append(lambda name=name, p=p: s.get('download: trial file by path, ' + name, '/tools/trial/%d/file%s' % (e['trial'], '?logical_path=' + p if p else ''), auth=False))
    sources = {
        'file': '/file/%d' % files['binary'][0], 'public file': '/tools/file/%d' % files['binary'][0], 'picture of a proband': '/proband/%d/image' % e['proband0'], 'picture of a person': '/staff/%d/image' % e['staff0'],
        'picture of a field': '/inputfield/%d/image' % e['field_sketch'], 'eCRF PDF': '/ecrfstatusentry/%d/ecrfpdf/%d?visit_id=%d' % (e['entry0'], e['ecrf0'], e['visit0']),
        'ics': '/dutyrosterturn/ics', 'randomization list': '/trial/%d/randomizationlist/generate?mode=BLOCK&n=4' % e['trial'], 'JSON': '/trial/%d' % e['trial'],
    }
    requests = {
        'Range first bytes': {'Range': 'bytes=0-9'}, 'Range middle': {'Range': 'bytes=10-19'}, 'Range to the end': {'Range': 'bytes=100-'}, 'Range last bytes': {'Range': 'bytes=-10'},
        'Range several': {'Range': 'bytes=0-1,5-6'}, 'Range behind the end': {'Range': 'bytes=99999999-'}, 'Range malformed': {'Range': 'nonsense'},
        'If-Modified-Since': {'If-Modified-Since': 'Fri, 01 Jan 2100 00:00:00 GMT'}, 'If-None-Match': {'If-None-Match': '*'}, 'Accept-Encoding': {'Accept-Encoding': 'gzip, deflate, br'},
        'Cache-Control': {'Cache-Control': 'no-cache', 'Pragma': 'no-cache'}, 'Connection close': {'Connection': 'close'},
    }
    for source, p in sources.items():
        jobs.append(lambda source=source, p=p: s.call('download: HEAD ' + source, 'HEAD', p))
        for r, h in requests.items():
            jobs.append(lambda source=source, p=p, r=r, h=h: s.get('download: %s, %s' % (source, r), p, h))
    s.parallel(jobs, 4)
