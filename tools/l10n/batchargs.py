"""batchargs.py <lang>...: prints the args of translate-batch.js for these languages (run extract.py first):
{"tools": ..., "langs": [{"code", "name", "model", "parts"}]}, with the translator model of languages.txt."""
import glob, json, os, sys
from common import *

langs = []
for lang in sys.argv[1:]:
    if lang not in LANGUAGES:
        sys.exit('%s is not in languages.txt' % lang)
    name, model, _ = LANGUAGES[lang]
    if model == 'manual':
        sys.exit('%s (%s) is written by hand, not by the translator agents' % (lang, name))
    parts = sorted(os.path.basename(p)[:-4] for p in glob.glob(os.path.join(work_dir(lang), 'part*.txt')))
    if not parts:
        sys.exit('no parts for %s: run extract.py %s first' % (lang, lang))
    langs.append({'code': lang, 'name': name, 'model': model, 'parts': parts})
print(json.dumps({'tools': TOOLS, 'langs': langs}, ensure_ascii=False))
