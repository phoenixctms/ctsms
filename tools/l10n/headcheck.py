"""headcheck.py [lang...]: the query agent reads the title, description and note of the model's answer by the heading labels
search_query_text_llm_*_heading of all languages (QueryTextAnswer). Every label whose English names such a heading (Title:,
Description:, Note:), i.e. the prompt templates and hints of the query agent (search_query_text_*), must name the heading of
its own language. Prints the labels that do not."""
import os, re, sys
from common import *
from props import parse

sys.stdout.reconfigure(encoding='utf-8')
base = os.path.join(REPO, 'web/src/main/resources/org/phoenixctms/ctsms/web/labels')
_, EN = parse(base + '.properties')
HEAD = {'Title:': 'search_query_text_llm_title_heading', 'Description:': 'search_query_text_llm_description_heading',
        'Note:': 'search_query_text_llm_note_heading'}
total = 0
for lang in sys.argv[1:] or LOCS:
    _, L = parse(base + '_' + lang + '.properties')
    bad = 0
    for en_word, hk in HEAD.items():
        word = re.sub(r'[ \t]*[:：][ \t]*$', '', L.get(hk, EN[hk]))
        for k, v in EN.items():
            if not k.startswith('search_query_text_') or k.endswith('_heading') or en_word not in v:
                continue
            tr = L.get(k)
            if tr is None:
                continue
            if not re.search(re.escape(word) + r'[ \t]*[:：]', tr, re.I):
                bad += 1
                print(lang, k, 'misses', repr(word + ':'))
    print(lang, 'bad', bad)
    total += bad
sys.exit(1 if total else 0)
