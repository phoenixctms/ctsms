"""Downloads stored files of every kind in the pages (headless Edge or Chrome) and compares them with what the API answers:

  py ui_download.py https://192.168.1.165

To be run after the suites, which store the files. Uses the browser of the page walk."""
import json
import os
import re
import shutil
import sys
import tempfile
import time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'pagewalk'))
import cdp  # noqa: E402
import walk  # noqa: E402
import views as views_module  # noqa: E402
from client import Server, sha  # noqa: E402

LINKS = "[].slice.call(document.querySelectorAll('a[id*=filedownload]')).filter(function(a){return a.offsetWidth&&!/ui-state-disabled/.test(a.className)&&a.textContent.trim()})"


def main():
    url = sys.argv[1].rstrip('/')
    e = json.load(open(os.path.join(HERE, '..', 'pagewalk', 'data', 'entities.json'), encoding='utf-8'))
    s = Server('tested', url, 'walk', 'walk-password', e)
    s.login()
    trial = e['trial']
    tags = s.peek('/trial/%d/list/probandlistentrytag?s=100' % trial)['rows']
    tag = next((t['id'] for t in tags if t['field']['fieldType']['type'] == 'FILE'), None)
    files = s.peek('/trial/%d/files?s=1000&a=id' % trial)['rows']
    job = max((j for j in s.peek('/trial/%d/jobs?s=1000' % trial)['rows'] if j['hasFile']), key=lambda j: j['id'], default=None)

    def value_file(root, get):
        return '/%s/%d/file' % (root, s.peek(get)['rows'][0]['id'])
    views = views_module.parse()

    def tab(view, name):
        return views_module.entity_tabs(views, view).index(name)
    # kind: (page, text of the row to select first, what the API gives)
    cases = {
        'photo of a proband': ('/proband/proband.jsf?probandid=%d&tab=%d' % (e['proband2'], tab('proband/proband.xhtml', 'probandimage')), None, '/proband/%d/image' % e['proband2']),
        'photo of a person': ('/staff/staff.jsf?staffid=%d&tab=%d' % (e['staff2'], tab('staff/staff.xhtml', 'staffimage')), None, '/staff/%d/image' % e['staff2']),
        'picture of an input field': ('/inputfield/inputField.jsf?inputfieldid=%d&tab=0' % e['field_sketch'], None, '/inputfield/%d/image' % e['field_sketch']),
        'inquiry value': ('/proband/proband.jsf?probandid=%d&tab=%d' % (e['proband3'], tab('proband/proband.xhtml', 'inquiryvalues')), None,
                          value_file('inquiryvalue', '/proband/%d/inquiryvalue/%d' % (e['proband3'], e['inquiry_file']))),
        'job': ('/trial/trial.jsf?trialid=%d&tab=%d' % (trial, tab('trial/trial.xhtml', 'trialjobs')), job and str(job['id']), job and '/job/%d/file' % job['id']),
    }
    cases['eCRF value'] = ('/proband/proband.jsf?probandid=%d&tab=%d' % (e['proband5'], tab('proband/proband.xhtml', 'probandecrfstatusentries')), None,
                           value_file('ecrffieldvalue', '/ecrfstatusentry/%d/ecrffieldvalue/%d?visit_id=%d' % (e['entry5'], e['ecrf0_file'], e['visit0'])))
    if tag:
        cases['proband list attribute'] = ('/proband/proband.jsf?probandid=%d&tab=%d' % (e['proband3'], tab('proband/proband.xhtml', 'trialparticipations')), 'PW trial',
                                           value_file('probandlistentrytagvalue', '/probandlistentry/%d/tagvalue/%d' % (e['entry3'], tag)))
    for f in files:
        if f['logicalPath'].startswith(('/rest/', '/download')):
            cases['file %s %s' % (f['logicalPath'].split('-')[0], f['title'])] = ('/trial/trial.jsf?trialid=%d&tab=%d' % (trial, tab('trial/trial.xhtml', 'trialfiles')), str(f['id']), '/file/%d' % f['id'])
    only = sys.argv[2] if len(sys.argv) > 2 else ''
    top = tempfile.mkdtemp(prefix='resttest-')
    browser = cdp.Browser()
    bad = 0
    try:
        run = walk.Run(tempfile.mkdtemp(prefix='resttest-run-'), url, 0)
        lane = walk.Lane(run, browser, 'walk', 'walk-password')
        page = lane.page
        lane.login()
        for kind, (path, row, api) in cases.items():
            if not re.search(only, kind):
                continue
            # a folder for each, files of two kinds may have the same name
            folder = tempfile.mkdtemp(dir=top)
            page.command('Page.setDownloadBehavior', behavior='allow', downloadPath=folder)
            page.navigate(url + path)
            lane.settle()
            if kind == 'inquiry value':
                lane.click('menu', 'tabView:inquiryvalue_form:inquiriestrial')
                lane.settle()
                lane.click('item', next(x for x in lane.js('list', 'item') if 'PW trial' in x))
                lane.settle()
            if kind == 'eCRF value':
                for text in ('PW trial', 'PW all fields'):  # the trial, then the first visit of the eCRF
                    lane.click('row', next(r for r in lane.js('list', 'row') if text in r))
                    lane.settle()
            if kind.startswith('file '):
                # the same call as by a click in the tree of files, whose folders are closed
                page.evaluate("selectFileByTreeNode(prepareRemoteCommandParameters({fileid:%s}))" % row)
                lane.settle()
            elif row and not page.evaluate(LINKS + '.length'):
                lane.click('row', next((r for r in lane.js('list', 'row') if row in r), row))
                lane.settle()
            if kind == 'proband list attribute':
                lane.click('tab', next((t for t in lane.js('list', 'tab') if t.endswith('probandListEntryTagValues')), 'probandListEntryTagValues'))
                lane.settle()
            expected = s.send('GET', api) if api else None
            # fields are shown by pages: that of the file by its name
            query = page.evaluate("(document.querySelector('input[id$=field_query]')||{}).id")
            if query and not page.evaluate(LINKS + '.length'):
                lane.js('field', query)
                page.type('PW file')
                page.key('End', 35)  # the page filters a moment after the last key
                end = time.time() + 10
                while time.time() < end and not page.evaluate(LINKS + '.length'):
                    page.pump(.1)
                lane.settle()
            n = page.evaluate(LINKS + '.length')
            result = 'no link (rows: %s)' % lane.js('list', 'row')[:5] if not n else 'no file to compare' if not expected else None
            for i in range(n if expected else 0):
                before = set(os.listdir(folder))
                page.evaluate('window.resttest=1;' + LINKS + '[%d].click()' % i)
                end = time.time() + 30
                new = set()
                while time.time() < end and not new:
                    page.pump(.1)
                    new = {x for x in os.listdir(folder) if x not in before and not x.endswith('.crdownload')}
                if not new:
                    # the mark is gone if the answer was a page
                    result = 'nothing downloaded, %s, folder: %s' % ('the browser got no page either' if page.evaluate('window.resttest') else 'the server answered with a page', os.listdir(folder))
                    continue
                name = new.pop()
                data = open(os.path.join(folder, name), 'rb').read()
                os.remove(os.path.join(folder, name))
                if data == expected.body:
                    result = 'ok, %d bytes, %s' % (len(data), ascii(name))
                    break
                result = 'another file: %d bytes, sha256 %s, %s; expected %d bytes, %s' % (len(data), sha(data)[:12], ascii(name), len(expected.body), sha(expected.body)[:12])
            errors = page.take_errors()
            bad += not result.startswith('ok')
            print('%s: %s%s' % (kind, result, '; errors: %s' % errors if errors else ''), flush=True)
    finally:
        browser.close()
        shutil.rmtree(top, ignore_errors=True)
    sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
