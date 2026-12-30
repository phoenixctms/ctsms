"""addemptynote.py <lang>...: adds search_query_text_llm_empty_note after search_query_text_llm_note_heading in the
labels of these languages ('en' = the root labels), if it is not there yet. The query agent treats a note that consists of one of
these |-separated words (e.g. "Note: none.") as no note (QueryTextAnswer). Add the words of a new language to WORDS first."""
import os, sys
from common import *
from props import esc_value

WORDS = {
    'en': 'none|nothing|n/a|na',
    'de': 'keine|keiner|keines|nichts',
    'fr': 'aucune|aucun|rien|néant|sans objet',
    'cs': 'žádná|žádný|nic|není',
    'pl': 'brak|nic|żadna|żaden',
    'es': 'ninguna|ninguno|nada',
    'lv': 'nav|nekas|neviena',
    'lt': 'nėra|nieko|jokių|jokia',
    'it': 'nessuna|nessuno|niente|nulla',
    'nl': 'geen|niets|n.v.t.',
    'el': 'κανένα|καμία|τίποτα|n/a|none',
    'bg': 'няма|нищо|n/a|na',
    'et': 'puudub|pole|ei midagi|pole saadaval',
    'ga': 'dada|tada|faic|níl ar fáil',
    'mt': 'xejn|l-ebda|ebda|mhux disponibbli|mhux applikabbli',
    'nb': 'ingen|ingenting|ikke noe|n/a',
    'is': 'ekkert|engin|enginn|ekki neitt',
    'sr': 'nema|ništa|nijedan|n/a|na',
    'bs': 'nema|ništa|nijedan|n/a|na',
    'mk': 'нема|ништо|ниедно|недостапно|n/a|na',
    'sq': 'asnjë|asgjë|n/a|na',
    'ca': 'cap|res|n/a|na',
    'eu': 'bat ere ez|ezer ez|ez dago|ez',
    'gl': 'ningún|ningunha|nada|non dispoñible',
    'cy': 'dim|dim byd|ddim|n/a|na',
    'lb': 'keen|keng|näischt|n/a|na',
}
KEY = 'search_query_text_llm_empty_note'
for lang in sys.argv[1:]:
    p = os.path.join(REPO, 'web/src/main/resources/org/phoenixctms/ctsms/web/labels' + ('' if lang == 'en' else '_' + lang) + '.properties')
    raw = open(p, 'rb').read().decode('utf-8')
    if KEY + '=' in raw:
        print(lang, 'already there')
        continue
    eol = '\r\n' if '\r\n' in raw else '\n'
    out = []
    done = False
    for l in raw.split(eol):
        out.append(l)
        if l.startswith('search_query_text_llm_note_heading='):
            # root and German labels are ASCII with escapes, the other languages raw UTF-8
            out.append(KEY + '=' + esc_value(WORDS[lang], ascii_only=(lang in ('en', 'de'))))
            done = True
    if not done:
        raise Exception('no search_query_text_llm_note_heading in ' + p)
    open(p, 'wb').write(eol.join(out).encode('utf-8'))
    print(lang, 'added')
