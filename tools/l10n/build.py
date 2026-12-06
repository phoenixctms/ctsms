"""build.py <lang> : write the <lang> .properties files from the English layout plus work/<lang>/result.json.
Only items that passed collect.py are expected; aborts if any extracted item lacks a valid result."""
import json, os, re, sys
from common import *
from props import esc_value, esc_key
from collect import dec, check, fix_ws

BSL = chr(92)


def logical_lines(raw):
    """yield (kind, text_lines, key) for the base file: kind 'c' copy, 'k' key."""
    lines = raw.split('\n')
    i = 0
    while i < len(lines):
        l = lines[i].rstrip('\r')
        i += 1
        s = l.lstrip()
        if not s or s[0] in '#!':
            yield 'c', l, None
            continue
        full = s
        while (len(full) - len(full.rstrip(BSL))) % 2 == 1 and i < len(lines):
            full = full[:-1] + lines[i].rstrip('\r').lstrip()
            i += 1
        yield 'k', full, full


STATE_IMG = re.compile(r'(tooltips/)(course_participation_states_[a-z_]+?|ecrf_states|enrollment_states_(?:animal|person)|mass_mail_states|privacy_consent_states|trial_states)(?:_[a-z]{2})?(\.png)')


def localize_images(tr, lang):
    # ctsms#607: state diagram tooltips show <name>_<lang>.png; digital_signature.png and
    # ecrffield_{1}_states.png stay as in English
    return STATE_IMG.sub(lambda m: m.group(1) + m.group(2) + '_' + lang + m.group(3), tr)


def key_of(line):
    k = []
    j = 0
    while j < len(line):
        c = line[j]
        if c == BSL and j + 1 < len(line):
            k.append(line[j:j + 2]); j += 2; continue
        if c in '=: \t':
            break
        k.append(c); j += 1
    from props import unescape
    return unescape(''.join(k))


def build(lang, dry=False):
    wd = work_dir(lang)
    items = json.load(open(os.path.join(wd, 'items.json')))
    res = json.load(open(os.path.join(wd, 'result.json'), encoding='utf-8'))
    bykey = {}
    for iid, (st, k) in items.items():
        bykey[(st, k)] = iid
    bad = 0
    written = []
    for st in families():
        order, B = load(st)
        if not B:
            outp = os.path.join(REPO, st + '_' + lang + '.properties')
            if not os.path.exists(outp) and os.path.exists(os.path.join(REPO, st + '_fr.properties')):
                written.append((outp, open(os.path.join(REPO, st + '.properties'), 'rb').read().decode('utf-8')))
            continue
        _, CUR = load(st, lang)
        basep = os.path.join(REPO, st + '.properties')
        raw = open(basep, 'rb').read().decode('utf-8')
        outp = os.path.join(REPO, st + '_' + lang + '.properties')
        ref = open(outp, 'rb').read() if os.path.exists(outp) else raw.encode('utf-8')
        eol = '\r\n' if b'\r\n' in ref[:2000] else '\n'
        out = []
        for kind, text, _ in logical_lines(raw):
            if kind == 'c':
                out.append(text)
                continue
            k = key_of(text)
            en = B[k]
            iid = bykey.get((st, k))
            if iid is None:
                tr = en
            else:
                r = res.get(iid)
                if r is None:
                    bad += 1; continue
                tr = CUR[k] if r == '=' else fix_ws(en, dec(r))
                mf = is_msgformat(en) or "''" in en
                if check(en, tr, mf):
                    bad += 1; continue
            if st in TEMPLATE_BUNDLES:
                tr = template_file(en, lang)  # the language's own e-mail template, never a translated name
            tr = localize_images(tr, lang)
            line = esc_key(k) + '=' + esc_value(tr, ascii_only=(lang == 'de'))
            if 'src' + BSL + '="' in text:
                line = line.replace('<img src="', '<img src' + BSL + '="')
            out.append(line)
        # base trailing newline state: split gives '' as last element when raw ends with \n
        text = eol.join(out)
        from props import parse_text
        _, chk = parse_text(text)
        for k in B:
            if k not in chk:
                raise Exception('roundtrip lost %s %s' % (st, k))
        written.append((outp, text))
    if bad:
        print(lang, 'NOT written,', bad, 'items without valid result')
        return False
    if not dry:
        for p, t in written:
            open(p, 'wb').write(t.encode('utf-8'))
    print(lang, 'written', len(written), 'files')
    return True


if __name__ == '__main__':
    build(sys.argv[1], dry='--dry' in sys.argv)
