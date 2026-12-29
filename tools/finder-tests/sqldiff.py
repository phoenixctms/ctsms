#!/usr/bin/env python3
"""Compares two directories of finder snapshots, and sorts the differences of the SQL into kinds.

usage: python sqldiff.py <old directory> <new directory>

For the move of a DAO from one query API to another, where the SQL text changes but nothing else may. Prints a table of the kinds with an example each, and
everything it does not know a kind for. Fails if there is such a rest, or if anything but SQL text (results, counts, parameters, number of executions) differs.

The order of the joins is no kind on purpose: PostgreSQL is set up with join_collapse_limit = 1, so another order is another plan.
"""
import collections
import os
import re
import sys

IDENT = r'[A-Za-z_][\w]*'
COLUMN_ALIAS = r'(?:y\d+_|col_\d+_\d+_)'


def unique_aliases(sql):
    """Another name for the table alias of a subquery if one before has the same."""
    used, names = set(), set(re.findall(IDENT, sql))

    def rename(text):
        result, i = '', 0
        own = text
        for match in re.finditer(r'\(select ', text):
            if match.start() >= i:
                end = closing(text, match.start())
                own = own.replace(text[match.start():end + 1], '')
                i = end
        for alias in re.findall(r'(?:from|join)\s+\(?' + IDENT + r'\s+(' + IDENT + r'_)\b', own):
            if alias in used:
                number = 1
                while '%sx%d_' % (alias, number) in names:
                    number += 1
                name = '%sx%d_' % (alias, number)
                names.add(name)
                text = re.sub(r'\b' + alias + r'\b', name, text)
                alias = name
            used.add(alias)
        i = 0
        for match in re.finditer(r'\(select ', text):
            if match.start() >= i:
                end = closing(text, match.start())
                result += text[i:match.start() + 1] + rename(text[match.start() + 1:end])
                i = end
        return result + text[i:]
    return rename(sql)


def table_aliases(sql):
    """Names each table alias by its table (and a number, if the table is there more than once, in the order of the conditions and joins)."""
    sql = unique_aliases(sql)
    seen = collections.Counter()
    names = {}
    for table, alias in re.findall(r'(?:from|join)\s+\(?(' + IDENT + r')\s+(' + IDENT + r'_)\b', sql):
        seen[table] += 1
        names[alias] = table.lower() + (str(seen[table]) if seen[table] > 1 else '')
    return re.sub(r'\b(' + IDENT + r'_)\b(?=[.\s]|$)', lambda m: names.get(m.group(1), m.group(1)), sql)


def column_aliases(sql):
    """Without the aliases of the columns. Where the query sorts by one, the column it stands for (not in subqueries, they have aliases of their own)."""
    order = [match for match in re.finditer(r'\norder by .*', sql) if sql.count('(', 0, match.start()) == sql.count(')', 0, match.start())]
    first = sql.partition('\n')[0]
    if order and first.startswith('select '):
        start, text = order[-1].start(), order[-1].group()
        for column in split(first[len('select '):], ','):
            match = re.fullmatch(r'\s*(?:distinct )?(.*) as (' + COLUMN_ALIAS + r')\s*', column)
            # a number would be the position of a column
            if match and not match.group(1).strip().isdigit():
                text = re.sub(r'\b' + match.group(2) + r'(?= (?:asc|desc)\b)', match.group(1).replace('\\', r'\\'), text)
        sql = sql[:start] + text + sql[order[-1].end():]
    return re.sub(r' as ' + COLUMN_ALIAS, '', sql)


def select_list(sql):
    """The columns of each table, whatever their order: "a.ID, b.ID, a.{17 columns}" is "a.{18 columns}, b.ID". Without a number of columns, the names stay."""
    match = re.match(r'select ((?:[\w]+\.(?:\w+|\{\d+ columns\})(?:, )?)+)(?=\n|$| from)', sql)
    if not match or '{' not in match.group(1):
        return sql
    count, names = collections.Counter(), collections.defaultdict(list)
    for table, column in re.findall(r'(\w+)\.(\w+|\{\d+ columns\})', match.group(1)):
        number = re.match(r'\{(\d+)', column)
        if number:
            count[table] += int(number.group(1))
        else:
            names[table].append(column)
    columns = []
    for table in sorted(set(count) | set(names)):
        if table in count:
            columns.append('%s.{%d columns}' % (table, count[table] + len(names[table])))
        else:
            columns += ['%s.%s' % (table, column) for column in sorted(names[table])]
    return 'select ' + ', '.join(columns) + sql[match.end():]


def split(condition, operator):
    """Splits at an operator that is not within brackets."""
    parts, depth, start = [], 0, 0
    for match in re.finditer(r'[()]|' + (',' if operator == ',' else ' ' + operator + ' '), condition):
        if match.group() == '(':
            depth += 1
        elif match.group() == ')':
            depth -= 1
        elif depth == 0:
            parts.append(condition[start:match.start()])
            start = match.end()
    return parts + [condition[start:]]


def closing(text, start):
    """The position of the bracket that closes the one at start."""
    depth = 0
    for i in range(start, len(text)):
        depth += (text[i] == '(') - (text[i] == ')')
        if depth == 0:
            return i
    raise ValueError(text)


def simplify(condition):
    """The condition with only the brackets it needs: ("or" | "and" | None, text)"""
    condition = condition.strip()
    while condition.startswith('(') and closing(condition, 0) == len(condition) - 1:
        condition = condition[1:-1].strip()
    for operator, inner in (('or', None), ('and', 'or')):
        parts = split(condition, operator)
        if len(parts) > 1:
            parts = [simplify(part) for part in parts]
            return operator, (' ' + operator + ' ').join('(' + text + ')' if inner and part_operator == inner else text for part_operator, text in parts)
    if condition.startswith('not '):
        operator, text = simplify(condition[4:])
        return None, 'not (' + text + ')' if operator else 'not ' + text
    return None, condition


def brackets(sql):
    """Brackets that change nothing, in the conditions of the query and of its subqueries."""
    result, i = '', 0
    # the subqueries first:
    for match in re.finditer(r'\(select ', sql):
        if match.start() >= i:
            end = closing(sql, match.start())
            result += sql[i:match.start() + 1] + brackets(sql[match.start() + 1:end])
            i = end
    sql = result + sql[i:]
    if sql.startswith('('):
        return sql
    subqueries = []

    def keep(text):
        """Subqueries as single words, they have conditions of their own."""
        start = text.find('(select ')
        while start >= 0:
            end = closing(text, start)
            subqueries.append(text[start:end + 1])
            text = text[:start] + '#%d#' % (len(subqueries) - 1) + text[end + 1:]
            start = text.find('(select ')
        return text

    def simplify_match(match):
        condition = re.sub(r'(between \S+) and ', r'\1 AND ', match.group(2))
        return match.group(1) + simplify(condition)[1].replace(' AND ', ' and ')

    # the conditions of the joins and of the query:
    sql = re.sub(r'(\son )(.*?)(?=\s+(?:inner|left outer|right outer) join |\n(?:where|group by|order by|limit) |$)', simplify_match, keep(sql), flags=re.S)
    sql = re.sub(r'(\nwhere )(.*?)(?=\n(?:group by|order by|limit) |$)', simplify_match, sql, flags=re.S)
    while re.search(r'#\d+#', sql):
        sql = re.sub(r'#(\d+)#', lambda m: subqueries[int(m.group(1))], sql)
    return sql


def exists(sql):
    """What a subquery of "exists" selects does not matter. The one for a collection has no alias in the legacy API, and its columns none in front."""
    sql = re.sub(r'\bexists \(select [\w.]+(?=\s+from )', 'exists (select 1', sql)
    return re.sub(r'(exists \(select 1\s+from (\w+)) (\w+)(\s+where [\w.]+=)\3\.(\w+)\)', r'\1\4\5)', sql)


def negations(sql):
    """not (a=? or a is null) is a<>? and a is not null, and not a<? is a>=?, also with null values."""
    # HQL compares "like" with true, and the negation of that is "<> true", which is null for null values too
    sql = re.sub(r'\(([\w.]+ i?like \?)\)\s*<>\s*true\b', r'not \1', sql)
    sql = re.sub(r'\bnot ([\w.]+) in \(', r'\1 not in (', sql)
    start = 0
    while True:
        match = re.compile(r'\bnot (?=\(|[\w.]+=\?)').search(sql, start)
        if not match:
            return sql
        start = match.end()
        if sql[start] == '(':
            end = closing(sql, start) + 1
        else:
            end = sql.index('?', start) + 1
        operator, text = simplify(sql[start:end])
        parts = split(text, operator) if operator else [text]
        if all(re.fullmatch(r'[\w.]+(=\?|<\?| is null)', part) for part in parts):
            parts = [part.replace('=?', '<>?').replace('<?', '>=?').replace(' is null', ' is not null') for part in parts]
            sql = sql[:match.start()] + '(' + (' and ' if operator == 'or' else ' or ').join(parts) + ')' + sql[end:]


# the calculated dates of the visit schedule: a column of the type timestamp plus intervals
TAG_DATE = r"\w+\.timestamp_value \+ coalesce\(\w+\.offset_seconds,0\) \* interval '\d+'"
TAG_DATE_STOP = TAG_DATE + r" \+ coalesce\(\w+\.duration,0\) \* interval '\d+'"
INT8 = r"max\(\w+\.id\)|count\(\*\)|sum\(case when [\w.]+ = '\d+' then 1 else 0 end\)|\w+\.proband_fk"
TIMESTAMP = (r"date_trunc\('\d+', \w+\.modified_timestamp\)|" + TAG_DATE + '|' + TAG_DATE_STOP + r'|least\(min\(\w+\.start\), min\(' + TAG_DATE + r'\)\)'
             + r'|greatest\(max\(\w+\.stop\), max\(' + TAG_DATE + r'\), max\(' + TAG_DATE_STOP + r'\)\)')


def casts(sql):
    """
    A cast to the type the expression has: only of ids and counts, which are int8, of a sum of 1 and 0, of an hour of a column that is a timestamp, and of the dates of the
    visit schedule.
    """
    return re.sub(r'cast\((' + INT8 + r') as int8\)|cast\((' + TIMESTAMP + r') as timestamp\)', lambda match: match.group(1) or match.group(2), sql, flags=re.I)


def sizes(sql):
    """The size of a collection: the legacy API counts the rows and has the value first, HQL counts the column of the condition, which is not null then."""
    sql = re.sub(r'\(select count\((\w+\.\w+)\)(\s+from \w+ \w+\s+where [\w.]+=)\1\)([=>])\?',
                 lambda m: '?%s(select count(*)%s%s)' % ('=' if m.group(3) == '=' else '<', m.group(2), m.group(1)), sql, flags=re.I)
    return re.sub(r'(\?[=<]\(select count\(\*\)\s+from \w+) (\w+)(\s+where [\w.]+=)\2\.(\w+\))', lambda m: m.group(1) + m.group(3) + m.group(4).lower(), sql)


KINDS = [
    ('names of table aliases', table_aliases),
    ('names of column aliases', column_aliases),
    ('order of the selected columns', select_list),
    ('brackets around the id in count(distinct ...)', lambda sql: re.sub(r'count\(distinct \(([\w.]+)\)\)', r'count(distinct \1)', sql)),
    ('blanks around operators', lambda sql: re.sub(r'\s*(<>|<=|>=|=|<|>)\s*(?=[?\w(])', r'\1', sql)),
    ('condition in SQL or with like compared with true', lambda sql: re.sub(r'\)\s*=\s*true\b', ')', sql)),
    ('negation resolved', negations),
    ('blanks before commas', lambda sql: re.sub(r'\s+,', ',', sql)),
    ('expression in SQL cast to the type it has', casts),
    ('what the size of a collection counts, and its side', lambda sql: re.sub(r'(\?[=<]\(select count\(\*\)\s+from \w+\s+where [\w.]+=)(\w+)\)', lambda m: m.group(1) + m.group(2).lower() + ')', sizes(sql))),
    ('upper and lower case of columns', lambda sql: re.sub(r'\.\w+', lambda m: m.group().lower(), sql)),
    ('what exists (...) selects, and its alias', lambda sql: re.sub(r'(exists \(select 1\s+from \w+\s+where [\w.]+=)(\w+)\)', lambda m: m.group(1) + m.group(2).lower() + ')', exists(sql))),
    ('brackets that change nothing', brackets),
]


COLLECTION_COLUMNS = 'columns of a joined collection selected twice'


def normalize(sql, without=None):
    """The rules do not apply to texts in quotes."""
    texts = []

    def keep(match):
        texts.append(match.group())
        return "'%d'" % (len(texts) - 1)
    sql = re.sub(r"'(?:[^']|'')*'", keep, sql)
    for name, function in KINDS:
        if name != without:
            sql = function(re.sub(r'  +', ' ', sql))
    return re.sub(r"'(\d+)'", lambda match: texts[int(match.group(1))], sql)


def named_columns(old_sql, new_sql):
    """
    The snapshots name up to three columns in a row and count more. Four of a table are named if its id is selected apart from the others: the names instead of the number
    then, if there are as many. For a left joined collection the legacy API selects two more, see below.
    """
    new_first = new_sql.partition('\n')[0]
    first, line_break, others = old_sql.partition('\n')

    def names(match):
        table, number = match.group(1), int(match.group(2))
        named = re.findall(r'\b' + table + r'\.\w+', new_first)
        collection = re.search(r'\sleft outer join \w+ ' + table + r'\s+on \w+\.id=' + table + r'\.(?!id\b)', old_sql)
        return ', '.join(named) if len(named) > 3 and number == len(named) + (2 if collection else 0) else match.group()
    return re.sub(r'\b(\w+)\.\{(\d+) columns\}', names, first) + line_break + others


def collection_columns(old_sql, new_sql):
    """
    For a collection joined with "left", the legacy API selects two columns twice: the key of the collection, and the id of the element. For a many-to-many it does so
    with every join, and the key is a column of the table between.
    """
    columns = r'\b(\w+)\.\{(\d+) columns\}'
    new_counts = dict(re.findall(columns, new_sql.split('\n', 1)[0]))

    def count(match):
        table, number = match.group(1), int(match.group(2))
        # a collection is joined by the id of its owner, a single association by its own id:
        if re.search(r'\sleft outer join \w+ ' + table + r'\s+on \w+\.id=' + table + r'\.(?!id\b)', old_sql) and new_counts.get(table) == str(number - 2):
            number -= 2
        return '%s.{%d columns}' % (table, number)
    first, line_break, others = old_sql.partition('\n')
    new_first = new_sql.partition('\n')[0]
    for between, key, table in re.findall(r'\sjoin \w+ (\w+)\s+on \w+\.id=\1\.(\w+)\s+(?:inner|left outer) join \w+ (\w+)\s+on \1\.\w+=\3\.id\b', old_sql):
        key = '%s.%s' % (between, key)
        shorter = first.replace(', ' + key, '', 1)
        if shorter == first or key in new_first:
            continue
        if '%s.id, %s.id' % (table, table) in shorter and '%s.id, %s.id' % (table, table) not in new_first:
            first = shorter.replace('%s.id, %s.id' % (table, table), '%s.id' % table, 1)
        elif new_counts.get(table) and '%s.{%d columns}' % (table, int(new_counts[table]) + 1) in shorter:
            first = shorter.replace('%s.{%d columns}' % (table, int(new_counts[table]) + 1), '%s.{%s columns}' % (table, new_counts[table]), 1)
        else:
            # up to three columns are named
            names = ', '.join(re.findall(r'\b' + table + r'\.\w+', new_first))
            if names and names in new_first:
                first = shorter.replace('%s.{%d columns}' % (table, names.count(',') + 2), names, 1)
    return re.sub(columns, count, first) + line_break + others


def parse(path):
    """Calls -> (lines that are not SQL, statements (executions, SQL, parameters))"""
    calls = collections.OrderedDict()
    with open(path, encoding='utf-8') as f:
        for block in re.split(r'^(?=== )', f.read(), flags=re.M):
            title = block.split('\n', 1)[0]
            parts = re.split(r'^(?=sql, executed )', block, flags=re.M)
            statements = []
            for part in parts[1:]:
                lines = part.rstrip('\n').split('\n')
                sql = [line[2:] for line in lines[1:] if not line.startswith('  -- ')]
                statements.append((lines[0], '\n'.join(sql).strip(), [line for line in lines[1:] if line.startswith('  -- ')]))
            calls[title] = (parts[0].rstrip(), statements)
    return calls


def main(old_directory, new_directory):
    counts, examples, rest, serious, moved, total = collections.Counter(), {}, [], [], 0, 0
    for name in sorted(set(os.listdir(old_directory)) | set(os.listdir(new_directory))):
        old_path, new_path = os.path.join(old_directory, name), os.path.join(new_directory, name)
        if not (os.path.exists(old_path) and os.path.exists(new_path)):
            serious.append('%s: only in one of the directories' % name)
            continue
        old, new = parse(old_path), parse(new_path)
        if list(old) != list(new):
            serious.append('%s: other calls' % name)
        for title in old:
            if title not in new or old[title] == new[title]:
                continue
            where = '%s %s' % (name, title)
            if old[title][0] != new[title][0]:
                serious.append('%s: other result' % where)
            a, b = old[title][1], new[title][1]
            if len(a) != len(b):
                serious.append('%s: %d statements, now %d' % (where, len(a), len(b)))
                continue
            old_texts, new_texts = [normalize(sql) for _, sql, _ in a], [normalize(sql) for _, sql, _ in b]
            if old_texts != new_texts and sorted(old_texts) == sorted(new_texts):
                moved += 1
                a = [statement for _, statement in sorted(zip(old_texts, a))]
                b = [statement for _, statement in sorted(zip(new_texts, b))]
            for (old_head, old_sql, old_values), (new_head, new_sql, new_values) in zip(a, b):
                if old_head != new_head:
                    serious.append('%s: "%s", now "%s"' % (where, old_head, new_head))
                if old_values != new_values:
                    serious.append('%s: values %s, now %s' % (where, old_values, new_values))
                if old_sql == new_sql:
                    continue
                total += 1
                old_text, new_text = normalize(old_sql), normalize(new_sql)
                old_text = named_columns(old_text, new_text)
                if old_text != new_text and collection_columns(old_text, new_text) == new_text:
                    counts[COLLECTION_COLUMNS] += 1
                    examples.setdefault(COLLECTION_COLUMNS, (where, old_sql, new_sql))
                elif old_text != new_text:
                    rest.append((where, old_text, new_text))
                    continue
                for kind, function in KINDS:
                    old_text, new_text = normalize(old_sql, kind), normalize(new_sql, kind)
                    old_text = named_columns(old_text, new_text)
                    if collection_columns(old_text, new_text) != new_text:
                        counts[kind] += 1
                        if kind not in examples or len(old_sql) < len(examples[kind][1]):
                            examples[kind] = (where, old_sql, new_sql)
    print('%d statements with another SQL text\n' % total)
    for kind in [kind for kind, _ in KINDS] + [COLLECTION_COLUMNS]:
        if counts[kind]:
            where, old_sql, new_sql = examples[kind]
            print('%4d  %s\n      %s\n      - %s\n      + %s' % (counts[kind], kind, where, old_sql.replace('\n', ' '), new_sql.replace('\n', ' ')))
    if moved:
        print('%4d  order of the statements of a call' % moved)
    print('\n%d of no known kind' % len(rest))
    for where, old_sql, new_sql in rest:
        print('  %s\n  - %s\n  + %s' % (where, old_sql.replace('\n', ' '), new_sql.replace('\n', ' ')))
    print('\n%d differences of more than the SQL text' % len(serious))
    for line in serious:
        print('  ' + line)
    return 1 if rest or serious else 0


sys.exit(main(*sys.argv[1:3]))
