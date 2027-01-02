"""Compares two runs of walk.py and writes a report to read in two minutes.

  py compare.py <baseline run> <run to check> [-o report.md] [--all]

Exit code 0: nothing new. 1: the run to check has new failures, errors or differences. --all: no limits on the lists.

  failures    steps with a problem that had none in the baseline, steps that are missing
  errors      script errors, failed requests, error messages on the page that the baseline does not have
  text        steps whose visible words or values of the controls differ
  tables      steps of the pass "columns" with other rows, another order, other columns, counts or marks
  elements    component ids of the .xhtml files that are gone
  times       steps, and the run as a whole, that became much slower
"""
import argparse
import collections
import json
import os
import re
import statistics
import sys

import views as views_module

ID = re.compile(r'\d{5,}')
WORD = re.compile(r'\S+')
SPACE = re.compile(r'\s+')
ADDRESS = re.compile(r'https?://\d+\.\d+\.\d+\.\d+')


def load(folder):
    steps = collections.OrderedDict()
    with open(os.path.join(folder, 'run.json')) as f:
        run = json.load(f)
    with open(os.path.join(folder, 'steps.jsonl'), encoding='utf-8') as f:
        for line in f:
            # pages show links with their own address, and the test data has the one of the VM it was made on
            s = json.loads(ADDRESS.sub('<url>', line.replace(run['url'], '<url>')))
            if 'Search.xhtml' in s['view'] or s['step'].startswith('user/user walk_user'):
                # counts the logins and searches of the walk itself, which two lanes do at the same time
                s['text'] = [re.sub(r'^Journal \(\d+\)$', 'Journal', t) for t in s['text']]
            elif 'association_lists:' in s['step'] and 'Journal entries per hour' in s['text']:
                # charts of the same entries: the legend and the numbers of the axis
                s['text'] = [re.sub(r'^User \(\d+\)$', 'User', t) for t in s['text'] if not t.isdigit()]
            steps[s['step']] = s
    return steps, run


def errors(step):
    """what went wrong in a step besides its problem, without what differs in every run or version"""
    result = collections.Counter()
    for e in step['errors']:
        text = re.sub(r'https?://[^/]+', '', e['text'])
        result['%s: %s' % (e['kind'], ID.sub('#', re.sub(r'[?&](v|pfdrid|conversationId)=[^&]*', '', text))[:300])] += 1
    for m in step['messages']:
        result['message on the page: ' + ID.sub('#', m)[:300]] += 1
    for a in step['alerts']:
        result['alert: ' + a[:300]] += 1
    return result


def difference(a, b):
    """(gone, new) lines of two lists, in any order; ([], []) if only the division of the same words into elements differs"""
    ca, cb = collections.Counter(a), collections.Counter(b)
    gone, new = ca - cb, cb - ca
    # the code editors divide their text within words to colour it, and place the line numbers differently
    ta, tb = (SPACE.sub('', ''.join(x)) for x in (a, b))
    if sorted(ta) == sorted(tb) and all(SPACE.sub('', x) in tb for x in gone) and all(SPACE.sub('', x) in ta for x in new):
        return [], []
    if collections.Counter(WORD.findall(' '.join(gone.elements()))) == collections.Counter(WORD.findall(' '.join(new.elements()))):
        return [], []
    order = lambda lines, c: [x for x in dict.fromkeys(lines) if x in c]
    return order(a, gone), order(b, new)


def table_differences(a, b):
    """what differs between two tables (columns.py), exactly: a row in another place counts"""
    result = []
    for k, what in (('sorted', 'order mark'), ('entered', 'text entered'), ('count', 'row count'), ('page', 'page'), ('pages', 'number of pages'), ('perPage', 'rows per page'), ('cells', 'cells')):
        if a.get(k) != b.get(k):
            result.append('%s: %s -> %s' % (what, json.dumps(a.get(k), ensure_ascii=False), json.dumps(b.get(k), ensure_ascii=False)))
    if ('rows' in a) != ('rows' in b):
        return result + ['no table']
    if 'rows' not in a:
        return result
    ca, cb, ra, rb = a['columns'], b['columns'], a['rows'], b['rows']
    if ca != cb:
        gone, new = [c for c in ca if c not in cb], [c for c in cb if c not in ca]
        result.append('columns: gone %s, new %s' % (gone, new) if gone or new else 'columns in another order: %s -> %s' % (ca, cb))
    elif ra != rb:
        if sorted(ra) == sorted(rb):
            column = [ca.index(c) for c, _ in a['sorted'][:1] if all(len(r) == len(ca) for r in ra)]
            equal = column and [r[column[0]] for r in ra] == [r[column[0]] for r in rb]
            result.append('rows in another order' + (', only among those with the same value in the column' if equal else ''))
        elif len(ra) != len(rb):
            result.append('%d rows -> %d' % (len(ra), len(rb)))
        else:
            cells = collections.OrderedDict()
            for x, y in zip(ra, rb):
                for n in range(max(len(x), len(y))):
                    p, q = (r[n] if n < len(r) else None for r in (x, y))
                    if p != q:
                        cells.setdefault(ca[n] if n < len(ca) else 'cell %d' % n, []).append((p, q))
            result.append('other cells: ' + '; '.join('%s %r -> %r%s' % (c, *v[0], ' (%d rows)' % len(v) if len(v) > 1 else '') for c, v in list(cells.items())[:3]) + (' and %d more columns' % (len(cells) - 3) if len(cells) > 3 else ''))
    if a['keys'] != b['keys'] and None not in a['keys'] + b['keys'] and ra == rb:
        result.append('keys of the rows: %s -> %s' % (a['keys'][:5], b['keys'][:5]))
    return result


def group(entries):
    """[(what, steps)] of (step, what), the most frequent first"""
    g = collections.OrderedDict()
    for step, what in entries:
        g.setdefault(what, []).append(step)
    return sorted(g.items(), key=lambda x: -len(x[1]))


def reached(views, steps):
    """the .xhtml files of which a step has shown something, and those without an id, of which that cannot be told"""
    by_page = collections.defaultdict(set)
    for s in steps.values():
        by_page[s['view']].update(i.split(':')[-1] for i in s['ids'])
    found, silent = set(), {n for n, v in views.items() if not v['ids'] and not n.startswith('META-INF/templates')}
    for page, ids in by_page.items():
        files = views_module.closure(views, page)
        owners = collections.Counter(i for f in files for i in set(views[f]['ids']))
        found.add(page)
        for f in files:
            own = [i for i in views[f]['ids'] if owners[i] == 1]
            if any(i in ids for i in own) or (not own and views[f]['ids'] and all(i in ids for i in views[f]['ids'])):
                found.add(f)
    return found, silent - found


def main():
    sys.stdout.reconfigure(encoding='utf-8')
    a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    a.add_argument('baseline')
    a.add_argument('run')
    a.add_argument('-o', '--output')
    a.add_argument('--all', action='store_true')
    o = a.parse_args()
    (old, old_run), (new, new_run) = load(o.baseline), load(o.run)
    limit = 10 ** 9 if o.all else 25
    views = views_module.parse()
    # those of the baseline too: a component that is gone from the source must not go unnoticed
    known = {i for v in views.values() for i in v['ids']} | set(old_run.get('known', []))
    out = []

    def section(title, entries, line, empty='none'):
        out.append('\n## %s: %s\n' % (title, len(entries) or empty))
        out.extend(line(e) for e in entries[:limit])
        if len(entries) > limit:
            out.append('- ... %d more (--all)' % (len(entries) - limit))

    def steps_of(names):
        return '`%s`%s' % (names[0], ' and %d more' % (len(names) - 1) if len(names) > 1 else '')

    both = [n for n in new if n in old]
    failed = [(n, new[n]['problem']) for n in new if new[n]['problem'] and not (n in old and old[n]['problem'])]
    # an aborted or partial run must not look like a good one
    missing = [n for n in old if n not in new]
    added = [n for n in new if n not in old]
    fixed = [n for n in both if old[n]['problem'] and not new[n]['problem']]
    new_errors = [(n, e) for n in new for e in errors(new[n]) - (errors(old[n]) if n in old else collections.Counter())]
    gone_errors = [(n, e) for n in both for e in errors(old[n]) - errors(new[n])]
    texts, lost, tables = [], [], []
    for n in both:
        if new[n]['problem'] or old[n]['problem']:
            continue
        tables += [(n, d) for d in table_differences(old[n].get('table') or {}, new[n].get('table') or {})]
        # texts next to icons: not in runs made before they were recorded
        icons = 'icons' in old[n] and 'icons' in new[n]
        gone, more = difference(*(s['text'] + s['shown'] + (s['icons'] if icons else []) for s in (old[n], new[n])))
        va, vb = old[n]['values'], new[n]['values']
        changed = ['%s: %r -> %r' % (k, va.get(k), vb.get(k)) for k in sorted(set(va) | set(vb)) if va.get(k) != vb.get(k)]
        if gone or more or changed or old[n]['title'] != new[n]['title']:
            texts.append((n, ' / '.join(filter(None, ['gone: ' + ' | '.join(gone[:4])[:160] if gone else '', 'new: ' + ' | '.join(more[:4])[:160] if more else '', 'values: ' + ' | '.join(changed[:3])[:200] if changed else ''])) or 'title'))
        lost += [(n, i) for i in old[n]['ids'] if i not in set(new[n]['ids']) and i.split(':')[-1] in known]
    ratio = statistics.median([max(new[n]['ms'], 1) / max(old[n]['ms'], 1) for n in both if old[n]['ms'] > 100] or [1])
    # compared with what the step would take if the whole run was slower or faster by the same factor
    slow = sorted((n for n in both if new[n]['ms'] > 1500 and new[n]['ms'] > 3 * max(old[n]['ms'] * max(ratio, 1), 300)), key=lambda n: old[n]['ms'] - new[n]['ms'])
    aborted = (['baseline aborted'] if old_run['aborted'] else []) + (['run aborted'] if new_run['aborted'] else []) + (['run is partial: --only %s' % new_run['only']] if new_run['only'] else [])
    bad = bool(failed or missing or new_errors or texts or tables or lost or aborted)

    out.append('# Page walk: %s' % ('DIFFERENCES' if bad else 'equal'))
    out.append('')
    out.append('| | baseline | checked |\n|---|---|---|')
    for title, f in (('run', lambda r, s, d: d), ('PrimeFaces', lambda r, s, d: r['primefaces']), ('steps', lambda r, s, d: len(s)), ('failed steps', lambda r, s, d: sum(1 for x in s.values() if x['problem'])),
                     ('steps with errors', lambda r, s, d: sum(1 for x in s.values() if errors(x))), ('time', lambda r, s, d: '%d:%02d min' % divmod(r['seconds'], 60))):
        out.append('| %s | %s | %s |' % (title, f(old_run, old, os.path.basename(os.path.normpath(o.baseline))), f(new_run, new, os.path.basename(os.path.normpath(o.run)))))
    for x in aborted:
        out.append('\n**%s**' % x)
    section('Steps that fail now', group(failed), lambda e: '- %s: %s' % (steps_of(e[1]), e[0]))
    section('Steps that are missing', missing, lambda n: '- `%s`' % n)
    section('New errors', group(new_errors), lambda e: '- %s\n  in %s' % (e[0], steps_of(e[1])))
    section('Steps with other text or values', group(texts), lambda e: '- %s: %s' % (steps_of(e[1]), e[0]))
    section('Steps with another table', group(tables), lambda e: '- %s: %s' % (steps_of(e[1]), e[0]))
    section('Component ids that are gone', group(lost), lambda e: '- `%s` in %s' % (e[0], steps_of(e[1])))
    section('Much slower steps', slow, lambda n: '- `%s`: %d ms, was %d ms' % (n, new[n]['ms'], old[n]['ms']))
    out.append('\nA step takes %.2f times as long as in the baseline (median).' % ratio)
    section('For information: no longer failing', fixed, lambda n: '- `%s`: was %s' % (n, old[n]['problem']))
    section('For information: errors that are gone', group(gone_errors), lambda e: '- %s\n  in %s' % (e[0], steps_of(e[1])))
    section('For information: additional steps', added, lambda n: '- `%s`' % n)
    found, silent = reached(views, new)
    rest = sorted(n for n in set(views) - found - silent if not n.startswith('META-INF/templates/'))
    section('For information: .xhtml files the run has not shown', rest, lambda n: '- %s' % n)
    out.append('\n%d of %d .xhtml files shown; %d have no id to tell by.' % (len(found), len(views), len(silent)))
    text = '\n'.join(out) + '\n'
    if o.output:
        with open(o.output, 'w', encoding='utf-8') as f:
            f.write(text)
    print(text)
    sys.exit(1 if bad else 0)


if __name__ == '__main__':
    main()
