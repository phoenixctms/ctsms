"""gaps.py [lang...] [--write]: for an update run (see README): per translated language, the keys that are missing or whose English changed after
the language's translation commit (while its own text did not), and the e-mail templates that are missing or stale.
--write prepares work/<lang>: partNN.txt with only those items, fix00.out keeping all others ('='), as for a normal batch."""
import json, os, re, subprocess, sys
T = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, T)
from common import *
from props import parse_text

sys.stdout.reconfigure(encoding='utf-8')
args = [a for a in sys.argv[1:] if not a.startswith('--')]
write = '--write' in sys.argv


def git(*a):
    return subprocess.run(['git', *a], cwd=REPO, capture_output=True).stdout


def at(rev, path):
    b = git('show', rev + ':' + path.replace('\\', '/'))
    return parse_text(b.decode('utf-8'))[1] if b else {}


def last_change(path):
    return git('log', '-1', '--format=%H', 'origin/master', '--', path).decode().strip()


langs = args or [l for l, (n, m, note) in LANGUAGES.items() if m != 'manual']
summary = []
for lang in langs:
    name = LANG_NAMES[lang]
    base = []
    for line in git('log', '--format=%H %ad %s', '--date=short', 'origin/master').decode('utf-8').split('\n'):
        if ': all UI and notification' in line and name in line.split(': all UI')[0]:
            base = line.split()[:2]
            break
    if not base:
        summary.append((lang, None, None, None, None))
        continue
    rev, day = base
    delta = set()
    missing = stale = 0
    for st in families():
        if st in TEMPLATE_BUNDLES:
            continue
        _, en_now = load(st)
        _, tr_now = load(st, lang)
        en_then = at(rev, st + '.properties')
        tr_then = at(rev, st + '_' + lang + '.properties')
        for k, v in en_now.items():
            if k in NOT_TRANSLATED or not re.search(r'[^\W\d_]', PH.sub('', v)):
                continue
            if k not in tr_now:
                delta.add((st, k)); missing += 1
            elif en_then.get(k) != v and tr_then.get(k) == tr_now.get(k):
                delta.add((st, k)); stale += 1
    vsl = []
    for t in templates():
        own = t + '-' + lang + '.vsl'
        if not os.path.exists(os.path.join(REPO, own)):
            vsl.append(os.path.basename(t))
        elif git('log', '-1', '--format=%H', rev + '..origin/master', '--', t + '.vsl').strip() and \
                not git('log', '-1', '--format=%H', rev + '..origin/master', '--', own).strip():
            vsl.append(os.path.basename(t))
    summary.append((lang, day, missing, stale, vsl))
    if write and (delta or vsl):
        wd = work_dir(lang)
        subprocess.check_call([sys.executable, os.path.join(T, 'extract.py'), lang], cwd=T, stdout=subprocess.DEVNULL)
        items = json.load(open(os.path.join(wd, 'items.json')))
        blocks = {}
        for f in sorted(os.listdir(wd)):
            if re.match(r'part\d+\.txt$', f):
                for b in open(os.path.join(wd, f), encoding='utf-8').read().split('\n\n'):
                    m = re.match(r'#(\d+) \[', b)
                    if m:
                        blocks[m.group(1)] = b.strip('\n')
                os.remove(os.path.join(wd, f))
        keep, todo = [], []
        for iid, key in items.items():
            (todo if tuple(key) in delta else keep).append(iid)
        open(os.path.join(wd, 'fix00.out'), 'w', encoding='utf-8', newline='\n').write(''.join('#%s =\n' % i for i in keep))
        parts, size = [[]], 0
        for iid in todo:
            b = blocks[iid]
            if size + len(b) > 45000 and parts[-1]:
                parts.append([]); size = 0
            parts[-1].append(b); size += len(b)
        for i, p in enumerate(parts, 1):
            if p:
                open(os.path.join(wd, 'part%02d.txt' % i), 'w', encoding='utf-8', newline='\n').write('\n\n'.join(p) + '\n')
        json.dump(vsl, open(os.path.join(wd, 'vsl_todo.json'), 'w'))
for lang, day, missing, stale, vsl in summary:
    if day is None:
        print('%s: no translation commit found' % lang)
    else:
        print('%s (translated %s): %d missing, %d changed English, %d templates %s' % (lang, day, missing, stale, len(vsl), ' '.join(vsl)))
