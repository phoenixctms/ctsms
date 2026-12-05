"""Shared paths and helpers of the l10n tools (see README.md)."""
import os, re, subprocess, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from props import parse

# this folder, the repository root (two levels up) and the work folder of the batches (not committed)
TOOLS = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(TOOLS))
WORK = os.environ.get('CTSMS_L10N_WORK') or os.path.join(TOOLS, 'work')
GLOSSARY = os.path.join(TOOLS, 'glossary')
SETTINGS = os.path.join(REPO, 'core', 'src', 'main', 'resources', 'ctsms-settings.properties')


def supported_locales():
    """The translated languages: the supported_locales setting without English (the root bundles)."""
    return [l for l in parse(SETTINGS)[1]['supported_locales'].split(',') if l.strip() and l.strip() != 'en']


LOCS = supported_locales()
LANG_NAMES = {
    'de': 'German', 'da': 'Danish', 'es': 'Spanish', 'fi': 'Finnish', 'fr': 'French', 'hr': 'Croatian',
    'hu': 'Hungarian', 'it': 'Italian', 'ja': 'Japanese', 'ko': 'Korean', 'nl': 'Dutch',
    'pt': 'Portuguese', 'ro': 'Romanian', 'sk': 'Slovak', 'sl': 'Slovenian', 'sv': 'Swedish',
    'tr': 'Turkish', 'uk': 'Ukrainian', 'ru': 'Russian', 'ln': 'Lingala', 'sw': 'Swahili',
    'yo': 'Yoruba', 'ig': 'Igbo', 'ff': 'Fula (Fulfulde)', 'ar': 'Arabic', 'kg': 'Kikongo (Kongo)',
    'hi': 'Hindi', 'zh': 'Chinese (Simplified)', 'cs': 'Czech', 'pl': 'Polish', 'lv': 'Latvian',
    'lt': 'Lithuanian'}


def work_dir(lang):
    return os.path.join(WORK, lang)


def families():
    """The bundle families (path without .properties) that have translations: a root bundle with a _fr or _de file."""
    files = subprocess.check_output(['git', 'ls-files', '*.properties'], cwd=REPO).decode().split('\n')
    fs = set(files)
    out = []
    for f in files:
        if f.endswith('.properties') and not re.search(r'_[a-z]{2}\.properties$', f):
            stem = f[:-len('.properties')]
            if stem + '_fr.properties' in fs or stem + '_de.properties' in fs:
                out.append(stem)
    return sorted(out)


def short(stem):
    s = stem.replace('\\', '/')
    if s.startswith('web/'):
        parts = s.split('/')
        sub = parts[-2]
        return 'web-' + (sub + '-' if sub != 'web' else '') + parts[-1]
    return s.split('/')[-1]


def load(stem, lang=None):
    p = os.path.join(REPO, stem + ('_' + lang if lang else '') + '.properties')
    if not os.path.exists(p):
        return [], {}
    return parse(p)


PH = re.compile(r'\{[^{}]*\}')


def is_msgformat(en):
    return re.search(r'\{\d', en) is not None


def templates():
    """The Velocity templates (path without .vsl) that have translations."""
    files = subprocess.check_output(['git', 'ls-files', '*.vsl'], cwd=REPO).decode().split('\n')
    fs = set(files)
    out = []
    for f in files:
        if f.endswith('.vsl') and not re.search(r'-[a-z]{2}\.vsl$', f) and f[:-4] + '-fr.vsl' in fs:
            out.append(f[:-4])
    return sorted(out)
