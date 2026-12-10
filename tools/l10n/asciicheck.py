"""asciicheck.py [repository...]: the English (root) and German bundles must be plain ASCII with \\uXXXX escapes. They are edited by
hand, and an editor that saves .properties as ISO-8859-1 (Eclipse's default) breaks raw umlauts: ctsms reads the bundles as
UTF-8. Lists the lines with other characters, broken (doubly encoded) umlauts and the replacement character, of the files tracked
by git in this repository or the given ones (e.g. the config repositories); exit code 1 if there are any.
--fix writes valid UTF-8 characters as \\uXXXX."""
import os, re, subprocess, sys
from common import REPO, LOCS

sys.stdout.reconfigure(encoding='utf-8')
OTHER = set(LOCS) - {'de'}
BACKSLASH = chr(92)


def bundles(repo):
    files = subprocess.check_output(['git', 'ls-files', '-z', '*.properties'], cwd=repo).decode('utf-8').split('\0')
    for f in files:
        m = re.search(r'_([a-z]{2})\.properties$', f)
        if f and not (m and m.group(1) in OTHER):
            yield f


def escape(text):
    out = []
    for c in text:
        if ord(c) < 128:
            out.append(c)
        else:
            units = c.encode('utf-16-be')
            out.extend(BACKSLASH + 'u%02X%02X' % (units[i], units[i + 1]) for i in range(0, len(units), 2))
    return ''.join(out)


fix = '--fix' in sys.argv
checked = bad = 0
for repo in [a for a in sys.argv[1:] if a != '--fix'] or [REPO]:
    for f in bundles(repo):
        p = os.path.join(repo, f)
        if not os.path.exists(p):
            continue
        checked += 1
        data = open(p, 'rb').read()
        lines = data.split(b'\n')
        changed = False
        for i, l in enumerate(lines):
            reason = None
            if any(b > 127 for b in l):
                try:
                    text = l.decode('utf-8')
                    reason = 'not ASCII'
                    if fix:
                        lines[i] = escape(text).encode('ascii')
                        changed = True
                except UnicodeDecodeError:
                    reason = 'not UTF-8 (saved as ISO-8859-1?)'
            elif BACKSLASH.encode() + b'ufffd' in l.lower() or re.search(rb'\\u00c3\\u00[89ab]', l.lower()):
                reason = 'broken character'
            if reason:
                bad += 1
                print('%s:%d: %s: %s' % (f, i + 1, reason, l.decode('utf-8', 'replace').strip()[:120]))
        if changed:
            open(p, 'wb').write(b'\n'.join(lines))
print('%d files checked, %d lines %s' % (checked, bad, 'found (fixed where UTF-8)' if fix else 'found'))
sys.exit(1 if bad else 0)
