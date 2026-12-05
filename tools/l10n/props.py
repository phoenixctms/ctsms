import re

BS = '\\'


def unescape(v):
    out = []
    i = 0
    while i < len(v):
        c = v[i]
        if c == BS and i + 1 < len(v):
            n = v[i + 1]
            if n == 'u' and i + 5 < len(v) + 0 and re.match(r'[0-9a-fA-F]{4}', v[i + 2:i + 6]):
                out.append(chr(int(v[i + 2:i + 6], 16)))
                i += 6
                continue
            out.append({'n': '\n', 't': '\t', 'r': '\r', 'f': '\f'}.get(n, n))
            i += 2
            continue
        out.append(c)
        i += 1
    return ''.join(out)


def parse(path):
    return parse_text(open(path, 'rb').read().decode('utf-8'))


def parse_text(raw):
    lines = raw.split('\n')
    d = {}
    order = []
    i = 0
    while i < len(lines):
        l = lines[i].rstrip('\r')
        i += 1
        s = l.lstrip()
        if not s or s[0] in '#!':
            continue
        l = s
        while (len(l) - len(l.rstrip(BS))) % 2 == 1 and i < len(lines):
            l = l[:-1] + lines[i].rstrip('\r').lstrip()
            i += 1
        # key
        k = []
        j = 0
        while j < len(l):
            c = l[j]
            if c == BS and j + 1 < len(l):
                k.append(l[j:j + 2])
                j += 2
                continue
            if c in '=: \t':
                break
            k.append(c)
            j += 1
        key = ''.join(k)
        while j < len(l) and l[j] in ' \t':
            j += 1
        if j < len(l) and l[j] in '=:':
            j += 1
        while j < len(l) and l[j] in ' \t':
            j += 1
        val = l[j:]
        uk = unescape(key)
        if uk not in d:
            order.append(uk)
        d[uk] = unescape(val)
    return order, d


def esc_value(v, ascii_only=False):
    out = []
    for idx, c in enumerate(v):
        if c == BS:
            out.append(BS + BS)
        elif c == '\n':
            out.append(BS + 'n')
        elif c == '\t':
            out.append(BS + 't')
        elif c == '\r':
            out.append(BS + 'r')
        elif c == ' ' and idx == 0:
            out.append(BS + ' ')
        elif ascii_only and ord(c) > 126:
            out.append(BS + 'u%04x' % ord(c))
        else:
            out.append(c)
    return ''.join(out)


def esc_key(k):
    out = []
    for c in k:
        if c in '=: \t#!' or c == BS:
            out.append(BS + c)
        elif ord(c) > 126:
            out.append(BS + 'u%04x' % ord(c))
        else:
            out.append(c)
    return ''.join(out)
