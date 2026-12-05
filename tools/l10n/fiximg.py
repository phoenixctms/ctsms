"""fiximg.py <lang>: in the regenerated web labels_<lang> files, write '<img src\\="' where the
committed (HEAD) version of that key's line had it, so the img tags stay byte for byte (ctsms#607)."""
import os, re, subprocess, sys
from common import *

BSL = chr(92)
lang = sys.argv[1]
n = 0
for st in families():
    if not st.startswith('web/'):
        continue
    rel = st + '_' + lang + '.properties'
    try:
        old = subprocess.check_output(['git', 'show', 'HEAD:' + rel], cwd=REPO, stderr=subprocess.DEVNULL).decode('utf-8')
    except subprocess.CalledProcessError:
        continue
    esc_keys = set()
    for l in old.split('\n'):
        if '<img src' + BSL + '="' in l:
            esc_keys.add(re.match(r'([^=:\s]+)', l).group(1))
    p = os.path.join(REPO, rel)
    raw = open(p, 'rb').read().decode('utf-8')
    lines = raw.split('\n')
    for i, l in enumerate(lines):
        m = re.match(r'([^=:\s]+)=', l)
        if m and m.group(1) in esc_keys and '<img src="' in l:
            lines[i] = l.replace('<img src="', '<img src' + BSL + '="')
            n += 1
    open(p, 'wb').write('\n'.join(lines).encode('utf-8'))
print(lang, 'img src escapes restored', n)
