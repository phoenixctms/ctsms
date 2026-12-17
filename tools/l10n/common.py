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
MODELS = ('opus', 'sonnet', 'manual')


def languages():
    """languages.txt: code -> (name, translator model, note). Every supported language must be listed."""
    result = {}
    for line in open(os.path.join(TOOLS, 'languages.txt'), encoding='utf-8'):
        if not line.strip() or line.startswith('#'):
            continue
        code, name, model, note = [c.strip() for c in (line.rstrip('\n') + ' |').split('|')[:4]]
        if model not in MODELS:
            raise Exception('languages.txt: %s has translator model %r, not one of %s' % (code, model, ', '.join(MODELS)))
        result[code] = (name, model, note)
    missing = [l for l in LOCS if l not in result]
    if missing:
        raise Exception('languages.txt lacks the supported languages ' + ', '.join(missing))
    return result


LANGUAGES = languages()
LANG_NAMES = {code: v[0] for code, v in LANGUAGES.items()}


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

# keys whose value is data, not text: every language keeps the English value (extract.py leaves them out, so build.py writes
# the English value). The country presets must name a country of master-data countries.txt (English, e.g. AUSTRIA), like the
# inland setting the letters compare the address country with.
NOT_TRANSLATED = {'proband_citizenship_preset', 'proband_address_country_name_preset', 'staff_citizenship_preset',
                  'staff_address_country_name_preset'}

# bundles whose values are the e-mail template files the code loads as they are (NotificationDaoImpl, OTP registration):
# a language names its own <template>-<lang>.vsl if it exists, otherwise the English template; never translated
TEMPLATE_BUNDLES = ('core/src/main/resources/ctsms-notificationmessagetemplates',
                    'core/src/main/resources/ctsms-otpregistrationinfomessagetemplates',
                    'core/src/main/resources/ctsms-otpmessagetemplates')


def template_file(en, lang):
    """The template file a language's template bundle names for the English value, e.g. ctsms-notification-newcourse-fr.vsl."""
    if en.endswith('.vsl'):
        own = en[:-len('.vsl')] + '-' + lang + '.vsl'
        if os.path.exists(os.path.join(REPO, 'core', 'src', 'main', 'resources', own)):
            return own
    return en


def is_text(key, en):
    """The English value has something to translate: letters outside of placeholders, and the key is not data."""
    return re.search(r'[^\W\d_]', PH.sub('', en)) is not None and key not in NOT_TRANSLATED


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
