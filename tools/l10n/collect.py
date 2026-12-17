"""collect.py <lang> : read work/<lang>/partNN.out, validate against EN, write work/<lang>/result.json
and work/<lang>/errors.txt (items to redo, in the input format plus the error)."""
import json, os, re, sys, glob
from common import *

BSL = chr(92)


def dec(v):
    return v.replace(BSL + 'n', '\n')


def fix_ws(en, tr):
    lead = en[:len(en) - len(en.lstrip(' '))]
    trail = en[len(en.rstrip(' ')):]
    return lead + tr.strip(' ') + trail if tr.strip() else tr


HTML_TAGS = 'a|b|i|u|p|br|hr|em|strong|span|div|img|ul|ol|li|table|tr|td|th|tbody|thead|sup|sub|pre|code|font|h[1-6]'


def ph_sig(s):
    """Name, format type and format style of each placeholder; the style of a choice holds texts, see choice_sel."""
    out = []
    for m in re.finditer(r'\{(\d+|[A-Za-z_]+)(?:,\s*(\w+)\s*(?:,([^{}]*))?)?', s):
        out.append((m.group(1), m.group(2) or '', '' if m.group(2) == 'choice' else m.group(3) or ''))
    return sorted(out)


def choice_sel(s):
    if not re.search(r',\s*choice\s*,', s):
        return []
    return sorted(re.findall(r'(?:\||,\s*choice\s*,)\s*(-?[\d.]+[#<\u2264])', s))


def braces(s):
    return s.count('{') - s.count('}')


def tags(s):
    return sorted([t.lower() for t in re.findall(r'</?(' + HTML_TAGS + r')(?=[\s/>])', s, re.I)])


def unquoted_apos(s):
    """Apostrophes that start or end a quotation of MessageFormat: one is left of each run with an odd length."""
    return len([r for r in re.findall(r"'+", s) if len(r) % 2])


def check(en, tr, mf):
    errs = []
    if not tr.strip() and en.strip():
        return ['empty translation']
    if [p for p in ph_sig(en) if p[0] != 'article'] != [p for p in ph_sig(tr) if p[0] != 'article']:
        errs.append('placeholders differ: EN %s vs %s' % (ph_sig(en), ph_sig(tr)))
    if mf and braces(en) != braces(tr):
        errs.append('braces { } not closed')
    if choice_sel(en) != choice_sel(tr):
        errs.append('choice selectors differ')
    if tags(en) != tags(tr):
        errs.append('HTML tags differ: EN %s vs %s' % (tags(en), tags(tr)))
    if en.count('\n') != tr.count('\n'):
        errs.append('number of \\n differs (EN %d, yours %d)' % (en.count('\n'), tr.count('\n')))
    if mf and unquoted_apos(tr) != unquoted_apos(en):
        errs.append('MF item: every apostrophe must be doubled')
    if not mf and "''" in tr and "''" not in en:
        errs.append('not an MF item: write a single apostrophe')
    if en.endswith(':') and not tr.rstrip().endswith((':', '：')):
        errs.append('EN ends with ":", keep it')
    if en[:1] == ' ' and tr[:1] != ' ' or en[-1:] == ' ' and tr[-1:] != ' ':
        errs.append('keep the leading/trailing space')
    if re.search(r'\s\.$', tr) and not re.search(r'\s\.$', en):
        errs.append('stray " ." at the end')
    for tok in re.findall(r'\$!?\{?[A-Za-z_][\w.]*\}?', en):
        if tok not in tr:
            errs.append('variable %s missing' % tok)
    return errs


def run(lang):
    wd = work_dir(lang)
    items = json.load(open(os.path.join(wd, 'items.json')))
    inputs = {}
    for p in sorted(glob.glob(os.path.join(wd, 'part*.txt'))):
        for block in open(p, encoding='utf-8').read().split('\n\n'):
            m = re.match(r'#(\d+) ', block)
            if m:
                inputs[m.group(1)] = block.strip()
    res = {}
    resp = os.path.join(wd, 'result.json')
    if os.path.exists(resp):
        res = json.load(open(resp, encoding='utf-8'))
    outs = sorted(glob.glob(os.path.join(wd, 'part*.out'))) + sorted(glob.glob(os.path.join(wd, 'fix*.out')))
    cache = {}
    for o in outs:
        for line in open(o, encoding='utf-8').read().split('\n'):
            m = re.match(r'#(\d+)\s?(.*)$', line.rstrip('\r'))
            if m and m.group(1) in items:
                res[m.group(1)] = m.group(2).rstrip() if m.group(2).strip() != '=' else '='
    errors = []
    ok = 0
    for iid, (st, k) in items.items():
        if st not in cache:
            cache[st] = (load(st)[1], load(st, lang)[1])
        B, CUR = cache[st]
        en = B[k]
        mf = is_msgformat(en) or "''" in en
        if iid not in res:
            errors.append((iid, ['missing in output']))
            continue
        tr = res[iid]
        if tr == '=':
            if k not in CUR:
                errors.append((iid, ['"=" but there is no CUR']))
                continue
            tr = CUR[k]
        else:
            tr = fix_ws(en, dec(tr))
        e = check(en, tr, mf)
        if e:
            errors.append((iid, e))
        else:
            ok += 1
    json.dump(res, open(resp, 'w', encoding='utf-8'), ensure_ascii=False)
    with open(os.path.join(wd, 'errors.txt'), 'w', encoding='utf-8', newline='\n') as f:
        for iid, e in errors:
            f.write(inputs.get(iid, '#' + iid) + '\nERROR: ' + '; '.join(e) + '\n')
            if iid in res and res[iid] != '=':
                f.write('YOURS: ' + res[iid] + '\n')
            f.write('\n')
    print(lang, 'ok', ok, 'errors', len(errors), 'of', len(items))
    return errors


if __name__ == '__main__':
    sys.stdout.reconfigure(encoding='utf-8')
    run(sys.argv[1])
