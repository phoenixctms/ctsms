"""The main client of the API, the bulk-processor: jobs that it runs on the server, one after the other. It reads its input file,
values and PDFs over the API and uploads what it makes as files of the trial."""
import json
import re
import time

from suite_upload import content_type, multipart, part, quoted

TIMEOUT = 300


def run(s, doc):
    trial = s.entities['trial']
    types = {t['nameL10nKey']: t for t in s.peek('/selectionset/trialjobtypes?trialId=%d&trialJobTypeId=' % trial)}
    files = {}

    def job(kind, content=None, name=None, mime=None):
        known = {f['id'] for f in s.peek('/trial/%d/files?s=1000' % trial)['rows']}
        value = {'typeId': types[kind]['id'], 'trialId': trial, 'emailRecipients': None}
        if content is None:
            a = s.call('client: add job ' + kind, 'POST', '/job', value)
        else:
            a = s.call('client: add job ' + kind, 'POST', '/job', multipart([part('json', json.dumps(value).encode()), part('data', content, quoted(name), mime)]), content_type())
        if not a.ok:
            return
        i = a.json()['id']
        end = time.time() + TIMEOUT
        while True:
            j = s.peek('/job/%d' % i)
            if j['status']['jobStatus'] in ('OK', 'FAILED'):
                break
            if time.time() > end:
                raise TimeoutError('job %s still runs after %d s' % (kind, TIMEOUT))
            time.sleep(2)
        s.fact('client: status of job ' + kind, j['status']['jobStatus'])
        s.fact('client: job %s is done' % kind, j['status']['jobStatus'] == 'OK')
        s.fact('client: output of job ' + kind, lines(j['jobOutput']))
        made = sorted((f for f in s.peek('/trial/%d/files?s=1000' % trial)['rows'] if f['id'] not in known), key=lambda f: (f['logicalPath'], f['title'], f['fileName']))
        s.fact('client: number of files of job ' + kind, len(made))
        for n, f in enumerate(made):
            s.get('client: file %d of job %s, head' % (n, kind), '/file/%d/head' % f['id'])
            b = s.get('client: file %d of job %s' % (n, kind), '/file/%d' % f['id'])
            files.setdefault(kind, []).append((f['fileName'], f['contentType']['mimeType'], b.body))

    job('export_inquiry_data_xls')
    job('export_inquiry_data_csv')
    job('export_ecrf_data_xls')
    job('export_ecrf_data_csv')
    job('export_ecrf_data_files')
    job('export_ecrf_pdfs')
    for source, target in (('export_inquiry_data_csv', 'import_inquiry_data'), ('export_ecrf_data_csv', 'import_ecrf_data')):
        # the values of all columns in one row per subject, as the import wants them
        name, mime, content = next(f for f in files[source] if f[0].endswith('.csv'))
        s.fact('client: %s has the value to change' % source, content.count(b'"text 0"') > 0)
        job(target, content.replace(b'"text 0"', '"imported \u00dc"'.encode('utf-8')), name, mime)

    s.get('client: inquiry values after the import', '/proband/%d/inquiryvalues/%d?sort=true&load_all_js_values=false&s=500' % (s.entities['proband0'], trial))
    s.get('client: eCRF values after the import', '/ecrfstatusentry/%d/%d/ecrffieldvalues?visit_id=%d&load_all_js_values=false&s=500' % (s.entities['entry0'], s.entities['ecrf0'], s.entities['visit0']))


def lines(output):
    """without durations, processes, threads and folders; sorted, as several threads write it"""
    without = re.compile(r'\d+(\.\d+)? ?(seconds|secs|ms)|\[\d+\]|\d\d:\d\d:\d\d(\.\d+)?|(?<=_)\d+(?=\.log)|(?<=/tmp/)\w+|(?<=https://)[^/]+')
    return sorted(without.sub('*', l) for l in (output or '').splitlines())
