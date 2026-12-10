"""vslcheck.py <lang> [--install] : check work/<lang>/vsl/*.vsl against the English templates
(same line count, same Velocity tokens per line); --install copies valid ones into the repo."""
import os, re, sys, shutil
from common import *

# a Velocity name can contain '-': $x-suffix is another variable, it has to be ${x}-suffix
TOK = re.compile(r'\$!?\{[^}]*\}|\$!?[A-Za-z][A-Za-z0-9_-]*(?:\.[A-Za-z][A-Za-z0-9_-]*(?:\([^()]*\))?)*|#\{?(?:if|elseif|else|end|set|foreach|break|stop|macro|parse|include)\}?(?:\s*\((?:[^()]|\([^()]*\))*\))?|##.*$|#\*|\*#')


def toks(line):
    t = [re.sub(r'^(\$!?)\{(.*)\}$', r'\1\2', x) for x in TOK.findall(line)]  # ${x} is the same as $x
    return [x for x in t if x.startswith('#')] + sorted(x for x in t if not x.startswith('#'))


def check_file(en_path, tr_path):
    en = open(en_path, encoding='utf-8').read().split('\n')
    tr = open(tr_path, encoding='utf-8').read().split('\n')
    errs = []
    if len(en) != len(tr):
        errs.append('line count %d, EN has %d' % (len(tr), len(en)))
        return errs
    for i, (a, b) in enumerate(zip(en, tr), 1):
        if toks(a) != toks(b):
            errs.append('line %d: Velocity tokens %s, EN has %s' % (i, toks(b), toks(a)))
    return errs


def run(lang, install=False):
    vd = os.path.join(work_dir(lang), 'vsl')
    os.makedirs(vd, exist_ok=True)
    bad = 0
    lines = []
    for t in templates():
        name = os.path.basename(t) + '-' + lang + '.vsl'
        p = os.path.join(vd, name)
        if not os.path.exists(p):
            lines.append(name + ': missing'); bad += 1; continue
        e = check_file(os.path.join(REPO, t + '.vsl'), p)
        if e:
            bad += 1
            lines.append(name + ':\n  ' + '\n  '.join(e))
        elif install:
            dst = os.path.join(REPO, t + '-' + lang + '.vsl')
            data = open(p, 'rb').read().replace(b'\r\n', b'\n')
            en = open(os.path.join(REPO, t + '.vsl'), 'rb').read()
            if b'\r\n' in en:
                data = data.replace(b'\n', b'\r\n')
            open(dst, 'wb').write(data)
    with open(os.path.join(work_dir(lang), 'vsl_errors.txt'), 'w', encoding='utf-8') as f:
        f.write('\n'.join(lines) + '\n')
    print(lang, 'templates bad', bad, 'of', len(templates()))
    return bad


if __name__ == '__main__':
    sys.stdout.reconfigure(encoding='utf-8')
    run(sys.argv[1], '--install' in sys.argv)
