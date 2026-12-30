#!/usr/bin/env python3
"""Compares two directories of finder snapshots, and sorts the differences of the SQL into kinds.

usage: python sqldiff.py <old directory> <new directory> [<file with the results that change on purpose>]

For a change of the query API or of the version of Hibernate, where the SQL text changes but nothing else may. The statements are parsed, brought into a common form by one
rule per kind of difference (KINDS), and compared. Prints a table of the kinds with an example each, and everything it does not know a kind for. Fails if there is such a rest, or
if anything but SQL text (results, counts, parameters, number of executions) differs. The parameters are compared by what they are compared with, not by their position.

The order of the joins is no kind on purpose: PostgreSQL is set up with join_collapse_limit = 1, so another order is another plan.

A line of the third file is "<file> <title of the call>", whose result is another one on purpose (it is printed, to be looked at), or "<file> *" for all of a file, where only the
order of the records may differ.
"""
import collections
import concurrent.futures
import functools
import os
import re
import sys

TOKEN = re.compile(r"\s*('(?:[^']|'')*'|\d+(?:\.\d+)?|(?:\w+\.)?\{\d+ columns\}|[A-Za-z_]\w*(?:\.(?:\w+|\*))?|<>|!=|<=|>=|\|\||::|!?~~?\*?|[-+*/%=<>(),?\[\]])")
COMPARISONS = {'=', '<>', '!=', '<', '>', '<=', '>=', '~', '~*', '!~', '!~*'}
JOINS = {'join': 'join', 'inner': 'join', 'left': 'left join', 'cross': 'cross join'}
END_OF_FROM = {'where', 'group', 'having', 'order', 'limit', 'offset', 'fetch', 'union', 'intersect', 'except', 'on', 'join', 'inner', 'left', 'cross', 'for'}


class Select:

    def __init__(self):
        self.distinct, self.items, self.tables, self.where, self.group, self.having, self.order = False, [], [], None, [], None, []
        self.limit = self.offset = None


class SetOperation:

    def __init__(self, operator, left, right):
        self.operator, self.left, self.right, self.order, self.limit, self.offset = operator, left, right, [], None, None


class Parser:
    """
    The part of SQL that is in the snapshots, as tuples (name, operands ...). Names are in lower case.
    """

    def __init__(self, sql):
        self.tokens, position, sql = [], 0, sql.strip()
        while position < len(sql):
            match = TOKEN.match(sql, position)
            if not match:
                raise ValueError('at "%s"' % sql[position:position + 40])
            token = match.group(1)
            self.tokens.append(token if token.startswith("'") else token.lower())
            position = match.end()
        self.position, self.parameters = 0, 0

    def peek(self, offset=0):
        return self.tokens[self.position + offset] if self.position + offset < len(self.tokens) else None

    def next(self):
        self.position += 1
        return self.tokens[self.position - 1]

    def accept(self, *tokens):
        if self.tokens[self.position:self.position + len(tokens)] == list(tokens):
            self.position += len(tokens)
            return True
        return False

    def expect(self, *tokens):
        if not self.accept(*tokens):
            raise ValueError('%s expected at "%s"' % (' '.join(tokens), ' '.join(self.tokens[self.position:self.position + 8])))

    def statement(self):
        query = self.query()
        if self.accept('for'):
            query.order.append(('for', ' '.join(self.tokens[self.position:])))
            self.position = len(self.tokens)
        if self.peek() is not None:
            raise ValueError('end expected at "%s"' % ' '.join(self.tokens[self.position:self.position + 8]))
        return query

    def query(self):
        result = self.intersections()
        while self.peek() in ('union', 'except'):
            result = SetOperation(self.next(), result, self.intersections())
        if self.accept('order', 'by'):
            result.order = self.orders()
        while self.peek() in ('limit', 'offset', 'fetch'):
            if self.accept('fetch', 'first'):
                result.limit = self.expression()
                self.expect('rows', 'only')
            elif self.accept('limit'):
                result.limit = self.expression()
            else:
                self.next()
                result.offset = self.expression()
                self.accept('rows')
        return result

    def intersections(self):
        result = self.operand()
        while self.accept('intersect'):
            result = SetOperation('intersect', result, self.operand())
        return result

    def operand(self):
        if self.accept('('):
            result = self.query()
            self.expect(')')
            return result
        return self.select()

    def list(self, element):
        result = [element()]
        while self.accept(','):
            result.append(element())
        return result

    def orders(self):
        def order():
            expression, direction, nulls = self.expression(), 'asc', None
            if self.peek() in ('asc', 'desc'):
                direction = self.next()
            if self.accept('nulls'):
                nulls = self.next()
            return expression, direction, nulls
        return self.list(order)

    def select(self):
        self.expect('select')
        result = Select()
        result.distinct = self.accept('distinct')

        def item():
            expression, alias = self.expression(), None
            if self.accept('as'):
                alias = self.next()
            return expression, alias
        result.items = self.list(item)
        if self.accept('from'):
            result.tables.append(self.table('from'))
            while True:
                if self.accept(','):
                    result.tables.append(self.table('cross join'))
                elif self.peek() in JOINS:
                    kind = JOINS[self.next()]
                    self.accept('outer')
                    if self.peek() == 'join':
                        self.next()
                    result.tables.append(self.table(kind))
                else:
                    break
        if self.accept('where'):
            result.where = self.expression()
        if self.accept('group', 'by'):
            result.group = self.list(self.expression)
        if self.accept('having'):
            result.having = self.expression()
        return result

    def table(self, kind):
        if self.accept('('):
            table = self.query()
            self.expect(')')
        else:
            table = self.next()
        alias, condition = None, None
        self.accept('as')
        if self.peek() is not None and re.match(r'\w', self.peek()) and self.peek() not in END_OF_FROM:
            alias = self.next()
            if self.accept('('):
                # names for the columns of a subquery
                self.list(self.next)
                self.expect(')')
        if self.accept('on'):
            condition = self.expression()
        return [kind, table, alias, condition]

    def expression(self):
        return self.logical('or', lambda: self.logical('and', self.negation))

    def logical(self, operator, operand):
        operands = [operand()]
        while self.accept(operator):
            operands.append(operand())
        return (operator, operands) if len(operands) > 1 else operands[0]

    def negation(self):
        if self.accept('not'):
            return ('not', self.negation())
        return self.comparison()

    def comparison(self):
        left = self.sum()
        while True:
            token = self.peek()
            if token in COMPARISONS:
                self.next()
                if self.accept('any'):
                    self.expect('(')
                    left = ('any', token, left, self.expression())
                    self.expect(')')
                else:
                    left = (token, left, self.sum())
            elif self.accept('is', 'not', 'null'):
                left = ('is not null', left)
            elif self.accept('is', 'null'):
                left = ('is null', left)
            elif self.accept('between'):
                low = self.sum()
                self.expect('and')
                left = ('between', left, low, self.sum())
            elif token in ('in', 'like', 'ilike') or token == 'not' and self.peek(1) in ('in', 'like', 'ilike'):
                negated = self.accept('not')
                operator = self.next()
                if operator == 'in':
                    self.expect('(')
                    if self.is_query():
                        result = ('in query', left, self.query())
                    else:
                        result = ('in', left, self.list(self.expression))
                    self.expect(')')
                else:
                    result = (operator, left, self.sum(), self.next() if self.accept('escape') else None)
                left = ('not', result) if negated else result
            else:
                return left

    def is_query(self):
        offset = 0
        while self.peek(offset) == '(':
            offset += 1
        return self.peek(offset) == 'select'

    def type(self):
        name = self.next()
        if self.accept('('):
            # the precision
            self.next()
            self.expect(')')
        return name

    def sum(self):
        return self.binary(('+', '-', '||'), lambda: self.binary(('*', '/', '%'), self.primary))

    def binary(self, operators, operand):
        left = operand()
        while self.peek() in operators:
            left = (self.next(), left, operand())
        return left

    def primary(self):
        token = self.next()
        if token == '(':
            start = self.position, self.parameters
            if self.is_query():
                try:
                    result = ('query', self.query())
                    self.expect(')')
                    return result
                except ValueError:
                    # an expression that starts with a query
                    self.position, self.parameters = start
            result = ('brackets', self.expression())
            self.expect(')')
            return result
        if token == '?':
            self.parameters += 1
            return ('parameter', self.parameters - 1)
        if token == '-':
            return ('-', self.primary())
        if token == '*':
            return ('*',)
        if token == 'exists':
            self.expect('(')
            result = ('exists', self.query())
            self.expect(')')
            return result
        if token == 'case':
            return self.case()
        if token == 'cast':
            self.expect('(')
            expression = self.expression()
            self.expect('as')
            result = ('cast', expression, self.type())
            self.expect(')')
            return result
        if token == 'interval':
            return ('interval', self.next())
        if self.peek() == '(' and re.match(r'[a-z_]\w*$', token):
            return self.function(token)
        if token.endswith('columns}'):
            alias, _, number = token.partition('.')
            return ('columns', alias, int(re.search(r'\d+', number).group()))
        if '.' in token and re.match('[a-z_]', token):
            return ('column',) + tuple(token.split('.'))
        if re.match(r"['\d]", token) or token in ('true', 'false', 'null'):
            return ('literal', token)
        if re.match(r'[a-z_]\w*$', token):
            return ('column', None, token)
        raise ValueError('unexpected "%s"' % token)

    def case(self):
        base = None if self.peek() == 'when' else self.expression()
        whens, other = [], None
        while self.accept('when'):
            condition = self.expression()
            self.expect('then')
            whens.append((condition, self.expression()))
        if self.accept('else'):
            other = self.expression()
        self.expect('end')
        return ('case', base, whens, other)

    def function(self, name):
        self.expect('(')
        distinct, arguments = self.accept('distinct'), []
        if name == 'extract':
            field = self.next()
            self.expect('from')
            arguments = [('literal', field), self.expression()]
        elif name == 'position':
            arguments = [self.sum()]
            self.expect('in')
            arguments.append(self.sum())
        elif self.peek() != ')':
            arguments = self.list(self.expression)
        self.expect(')')
        return ('function', name, distinct, arguments)


TREES = {tuple, list, Select, SetOperation}


def replace(node, function):
    """The tree with each expression replaced by what the function makes of it, the innermost first."""
    kind = type(node)
    if kind is tuple:
        return function(tuple([replace(child, function) if type(child) in TREES else child for child in node]))
    if kind is list:
        return [replace(child, function) if type(child) in TREES else child for child in node]
    if kind is SetOperation:
        result = SetOperation(node.operator, replace(node.left, function), replace(node.right, function))
    elif kind is Select:
        result = Select()
        result.distinct = node.distinct
        result.items = replace(node.items, function)
        result.tables = [[kind, replace(table, function), alias, replace(condition, function)] for kind, table, alias, condition in node.tables]
        result.where, result.group, result.having = replace(node.where, function), replace(node.group, function), replace(node.having, function)
    else:
        return node
    result.order, result.limit, result.offset = replace(node.order, function), replace(node.limit, function), replace(node.offset, function)
    return result


def copy(query):
    return replace(query, lambda node: node)


def nodes(node):
    """All expressions and queries of a tree, in the order of the text."""
    result = []

    def add(node):
        kind = type(node)
        if kind is SetOperation:
            result.append(node)
            children = [node.left, node.right, node.order, node.limit, node.offset]
        elif kind is Select:
            result.append(node)
            children = [node.items] + [child for table in node.tables for child in (table[1], table[3])] + [node.where, node.group, node.having, node.order, node.limit, node.offset]
        else:
            if kind is tuple:
                result.append(node)
            children = node
        for child in children:
            if type(child) in TREES:
                add(child)
    if type(node) in TREES:
        add(node)
    return result


def selects(node):
    return [child for child in nodes(node) if type(child) is Select]


def expressions(function):
    """A rule for single expressions."""
    return lambda query: replace(query, lambda node: function(node) if isinstance(node[0], str) else node)


def conditions(condition):
    """The conditions tied with "and"."""
    while condition and condition[0] == 'brackets':
        condition = condition[1]
    if condition and condition[0] == 'and':
        return [part for operand in condition[1] for part in conditions(operand)]
    return [condition] if condition else []


def tied(operator, operands):
    flat = []
    for operand in operands:
        flat += operand[1] if operand[0] == operator else [operand]
    return (operator, flat) if len(flat) > 1 else flat[0] if flat else None


# ---- the rules

def alias_names(query):
    """Each alias of a table becomes the table and a number, in the order of the text."""
    names, numbers = {}, collections.Counter()

    def rename(node, scope):
        if isinstance(node, SetOperation):
            node.left, node.right = rename(node.left, scope), rename(node.right, scope)
        elif isinstance(node, Select):
            scope = dict(scope)
            for table in node.tables:
                name = table[1] if isinstance(table[1], str) else 'subquery'
                numbers[name] += 1
                new = '%s#%d' % (name, numbers[name])
                scope[table[2]] = table[2] = new
            node.items = rename(node.items, scope)
            for table in node.tables:
                table[1], table[3] = rename(table[1], scope), rename(table[3], scope)
            node.where, node.group, node.having = rename(node.where, scope), rename(node.group, scope), rename(node.having, scope)
        elif isinstance(node, list):
            return [rename(child, scope) for child in node]
        elif isinstance(node, tuple):
            if node[0] in ('column', 'columns') and node[1]:
                return (node[0], scope.get(node[1], node[1])) + node[2:]
            return tuple(rename(child, scope) for child in node)
        else:
            return node
        node.order, node.limit, node.offset = rename(node.order, scope), rename(node.limit, scope), rename(node.offset, scope)
        return node
    return rename(copy(query), names)


def joined_conditions(query):
    """The condition of a "cross join" with the joined record is that of an inner join."""
    query = copy(query)
    for select in selects(query):
        known = [select.tables[0][2]] if select.tables else []
        for table in select.tables[1:]:
            if table[0] == 'cross join':
                parts = conditions(select.where)
                own = [part for part in parts if part[0] == '=' and part[1][0] == part[2][0] == 'column'
                       and (part[1][1] == table[2] and part[2][1] in known or part[2][1] == table[2] and part[1][1] in known)]
                if own:
                    table[0], table[3], select.where = 'join', tied('and', own), tied('and', [part for part in parts if part not in own])
            known.append(table[2])
    return query


def column_names(query):
    """Without the names of selected columns. Where the query sorts by one, or by its position, the column it stands for."""
    query = copy(query)
    for select in selects(query):
        names = {alias: expression for expression, alias in select.items if alias}
        select.order = [(names.get(order[0][2], order[0]) if order[0][0] == 'column' and order[0][1] is None else order[0],) + order[1:] if len(order) == 3 else order
                        for order in select.order]
        select.order = [(select.items[int(order[0][1]) - 1][0],) + order[1:] if order[0][0] == 'literal' and order[0][1].isdigit() else order for order in select.order]
        select.items = [(expression, None) for expression, _ in select.items]
    return query


def selected_columns(query):
    """The columns of each table, whatever their order. If one side counts them, the other does too (see count_columns)."""
    query = copy(query)
    for select in selects(query):
        if all(expression[0] in ('column', 'columns') for expression, _ in select.items):
            counts, names = collections.Counter(), collections.defaultdict(set)
            for expression, _ in select.items:
                if expression[0] == 'columns':
                    counts[expression[1]] += expression[2]
                else:
                    names[expression[1]].add(expression[2])
            if counts:
                select.items = [(('columns', table, counts[table] + len(names[table])), None) for table in sorted(set(counts) | set(names))]
            else:
                select.items = [(('column', table, name), None) for table in sorted(names) for name in sorted(names[table])]
    return query


def limits(query):
    """"offset ? rows fetch first ? rows only" is "limit ? offset ?": the parser reads both."""
    return query


def inner_conditions(query):
    """The conditions of inner joins in front of the others: which of the two places they are at does not matter."""
    query = copy(query)
    for select in selects(query):
        moved = []
        for table in select.tables:
            if table[0] in ('join', 'cross join'):
                moved += conditions(table[3])
                table[0], table[3] = 'join', None
        if any(table[0] == 'join' for table in select.tables):
            select.where = tied('and', moved + conditions(select.where))
    return query


def brackets(node):
    if node[0] == 'brackets':
        return node[1]
    if node[0] in ('and', 'or'):
        return tied(node[0], node[1])
    if node[0] == 'query' and isinstance(node[1], tuple):
        return node[1]
    return node


BOOLEANS = {'and', 'or', 'not', 'is null', 'is not null', 'in', 'in query', 'like', 'ilike', 'between', 'exists', 'any'} | COMPARISONS


def is_condition(node):
    while node[0] == 'brackets':
        node = node[1]
    return node[0] in BOOLEANS or node[0] == 'function' and node[1] in ('textregexeq', 'texticregexeq')


def compared_with_true(node):
    if node[0] in ('=', '<>') and node[2] == ('literal', 'true') and is_condition(node[1]):
        return node[1] if node[0] == '=' else ('not', node[1])
    return node


def negations(node):
    """not (a=? or a is null) is a<>? and a is not null, and not a<? is a>=?, also with null values."""
    opposite = {'=': '<>', '<>': '=', '<': '>=', '>': '<=', '<=': '>', '>=': '<', 'is null': 'is not null', 'is not null': 'is null'}
    if node[0] == '!=':
        return ('<>',) + node[1:]
    if node[0] == 'not':
        inner = node[1]
        while inner[0] == 'brackets':
            inner = inner[1]
        if inner[0] == 'not':
            return inner[1]
        if inner[0] in opposite:
            return (opposite[inner[0]],) + inner[1:]
        if inner[0] in ('and', 'or'):
            return ('or' if inner[0] == 'and' else 'and', [negations(('not', operand)) for operand in inner[1]])
    return node


TYPES = {'bigint': 'int8', 'integer': 'int4', 'text': 'varchar'}


def types(node):
    return ('cast', node[1], TYPES.get(node[2], node[2])) if node[0] == 'cast' else node


def texts(node):
    """An enumeration is a text already, wherever it is used as one."""
    return node[1] if node[0] == 'cast' and node[1][0] == 'column' and node[2] in ('varchar', 'text') else node


def numbers(node):
    """PostgreSQL compares numbers of any size, Hibernate wants to have the same type on both sides."""
    if node[0] in COMPARISONS and node[1][0] == 'cast' and node[1][1][0] == 'column' and node[1][2] == 'int8':
        return (node[0], node[1][1]) + node[2:]
    return node


def escapes(node):
    """The backslash is what PostgreSQL takes without being told."""
    return node[:3] + (None,) if node[0] in ('like', 'ilike') and node[3] == "'\\'" else node


def ordered(node):
    return ('and', sorted(node[1], key=text)) if node[0] == 'and' else node


def lengths(node):
    return ('function', 'length') + node[2:] if node[0] == 'function' and node[1] == 'character_length' else node


def never_null(node):
    """A condition that is true or false for every record."""
    return node[0] in ('is null', 'is not null', 'exists') or node[0] == 'not' and never_null(node[1]) or node[0] in ('and', 'or') and all(map(never_null, node[1]))


def flags(node):
    """case when a then 1 else 0 end, to sort by a condition"""
    if node[0] == 'case' and node[2] and never_null(node[2][0][0]) and node[1] is None and len(node[2]) == 1 and node[2][0][1] == ('literal', '1') and node[3] == ('literal', '0'):
        return node[2][0][0]
    return node


def counts(node):
    """The size of a collection: the count of a column the condition of the subquery compares, so it is not null."""
    if node[0] == 'query' and isinstance(node[1], Select) and len(node[1].items) == 1:
        expression = node[1].items[0][0]
        if expression[:2] == ('function', 'count') and not expression[2] and expression[3][0][0] == 'column' and (expression[3][0][2] == 'id' or any(
                condition[0] == '=' and expression[3][0] in condition for condition in conditions(node[1].where))):
            node[1].items = [(('function', 'count', False, [('*',)]), None)]
    return node


def read_schema():
    """The columns of each table that must not be null, and the number of all."""
    not_null, numbers = set(), {}
    with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'core', 'db', 'schema-create.sql'), encoding='utf-8') as f:
        for table, columns in re.findall(r'create table (\w+) \((.*?)\n    \);', f.read(), flags=re.S | re.I):
            columns = re.findall(r'^        (\w+) (?!key\b)([^\n]*)', columns, flags=re.M)
            columns = [(name.lower(), rest) for name, rest in columns if name.lower() not in ('primary', 'unique', 'constraint', 'check')]
            # without the content of a file, which is not read with the record
            numbers[table.lower()] = sum(name not in ('data', 'encrypted_data') for name, _ in columns)
            not_null.update((table.lower(), name) for name, rest in columns if 'not null' in rest)
    return not_null, numbers


NOT_NULL, NUMBERS_OF_COLUMNS = read_schema()


def table_of(alias):
    return alias.partition('#')[0]


def key_of_join(table):
    """The column of another table a table is joined by with its id, if that is all of the condition."""
    parts = conditions(table[3])
    if isinstance(table[1], str) and len(parts) == 1 and parts[0][0] == '=':
        for own, other in (parts[0][1:], parts[0][:0:-1]):
            if own == ('column', table[2], 'id') and other[0] == 'column' and other[1] != table[2] and other[2].endswith('_fk'):
                return other
    return None


def joined_ids(query):
    """The id of a joined record is the foreign key it is joined by (there is a constraint for each), also if there is none."""
    query = copy(query)
    keys = {table[2]: key_of_join(table) for select in selects(query) for table in select.tables if table[0] in ('join', 'left join')}

    def key(node):
        while node[0] == 'column' and node[2] == 'id' and keys.get(node[1]):
            node = keys[node[1]]
        return node
    for select in selects(query):
        whole = any(expression[0] == 'columns' and expression[2] >= NUMBERS_OF_COLUMNS.get(table_of(expression[1]), 0) - 2 for expression, _ in select.items)
        # with whole records, the id is one of their columns
        select.items = [(('own', expression) if expression[0] == 'column' and whole else expression, alias) for expression, alias in select.items]
        for table in select.tables:
            if keys.get(table[2]):
                # the condition itself stays
                table[3] = ('own', table[3])
    # the innermost come first, so an own one is marked again
    marked = replace(query, lambda node: key(node) if node[0] == 'column' else node)
    for select, original in zip(selects(marked), selects(query)):
        select.items = [original_item if original_item[0][0] == 'own' else item for item, original_item in zip(select.items, original.items)]
        for table, original_table in zip(select.tables, original.tables):
            if original_table[3] and original_table[3][0] == 'own':
                table[3] = original_table[3]
    return replace(marked, lambda node: node[1] if node[0] == 'own' else node)


def unused_joins(query):
    """
    Without the joins of records of which nothing but the id is used, which is the foreign key (see above). An inner join takes the records without one away: only if the column
    must not be null, or is compared with something.
    """
    query = joined_ids(query)
    for select in selects(query):
        while True:
            for table in select.tables[1:]:
                key = key_of_join(table) if table[0] in ('join', 'left join') else None
                if not key or sum(1 for node in nodes(query) if isinstance(node, tuple) and node[:1] in (('column',), ('columns',)) and node[1] == table[2]) > 1:
                    continue
                if table[0] == 'left join' or (table_of(key[1]), key[2]) in NOT_NULL or any(condition[0] in ('=', 'in', 'in query') and key in condition
                                                                                          for condition in conditions(select.where)):
                    select.tables.remove(table)
                    break
            else:
                break
    return query


def sides(node):
    if node[0] == '=' and node[1][0] == node[2][0] == 'column' and str(node[1]) > str(node[2]):
        return (node[0], node[2], node[1])
    return node


def columns_twice(query):
    """The key of a collection is selected with the columns of its elements, in Hibernate 5 once more. That of a many-to-many is a column of the table between."""
    query = copy(query)
    for select in selects(query):
        entities = [item for item in select.items if item[0][0] not in ('column', 'columns') or table_of(item[0][1]) not in NUMBERS_OF_COLUMNS
                    or (table_of(item[0][1]), 'id') in NOT_NULL]
        select.items = entities or select.items
        select.items = [(('columns', expression[1], min(expression[2], NUMBERS_OF_COLUMNS.get(table_of(expression[1]), expression[2]))) if expression[0] == 'columns' else expression, alias)
                        for expression, alias in select.items]
    return query


def exists(node):
    """What a subquery of "exists" selects does not matter."""
    if node[0] == 'exists' and isinstance(node[1], Select):
        node[1].items, node[1].distinct = [(('literal', '1'), None)], False
    return node


def arrays(node):
    """in (?, ?) and = any (?) with an array: one parameter for the list."""
    if node[0] == 'any' and node[1] == '=':
        return ('in', node[2], [('list', node[3])])
    if node[0] == 'in' and all(value[0] == 'parameter' for value in node[2]):
        return ('in', node[1], [('list',) + tuple(node[2])])
    return node


def search(query):
    """
    A criteria search: "select ... from a where a.id in (select distinct a.id ...) order by" is "select distinct ... from a ... order by". Only at the outside, for all operands of
    a set operation, and if the inner queries are of the same table.
    """
    def operands(node):
        return operands(node.left) + operands(node.right) if isinstance(node, SetOperation) else [node]

    def without_alias(node):
        return ('column', None, node[2]) if node[0] == 'column' else node

    def is_id(expression, table):
        return expression[0] == 'column' and expression[2] == 'id' and expression[1] == table[2]
    query = copy(query)
    if isinstance(query, Select) and query.tables[0][2] == '_sorted':
        # sorted by a subquery
        inner = query.tables[0][1]
        inner.order = replace(query.order, lambda node: without_alias(node) if node[:2] == ('column', '_sorted') else node)
        inner.limit, inner.offset = query.limit, query.offset
        return inner
    if isinstance(query, Select) and query.where and not query.distinct and not query.group:
        condition = query.where
        while condition[0] == 'brackets':
            condition = condition[1]
        table = query.tables[0]
        if condition[0] == 'in query' and is_id(condition[1], table):
            inner = condition[2]
            if all(isinstance(select, Select) and select.distinct and len(select.items) == 1 and select.tables[0][1] == table[1] and is_id(select.items[0][0], select.tables[0])
                   for select in operands(inner)):
                for select in operands(inner):
                    select.items = replace(query.items, lambda node: (node[0], select.tables[0][2]) + node[2:] if node[0] in ('column', 'columns') else node)
                inner.order = replace(query.order, lambda node: without_alias(node) if node[:2] == ('column', table[2]) else node)
                inner.limit, inner.offset = query.limit, query.offset
                return inner
    if isinstance(query, (Select, SetOperation)):
        selects_of_query = operands(query)
        if isinstance(query, SetOperation) or query.distinct and len(query.tables) and len({expression[1] for expression, _ in query.items if expression[0] in ('column', 'columns')}) == 1:
            query.order = [(without_alias(order[0]),) + order[1:] if isinstance(query, SetOperation) or order[0][:2] == ('column', query.tables[0][2]) else order
                           for order in query.order]
        # what is counted: distinct records are distinct ids
        if isinstance(query, Select) and not isinstance(query.tables[0][1], str) and query.items[0][0][0] == 'function':
            for select in operands(query.tables[0][1]):
                if select.distinct and select.items[0][0][0] == 'columns':
                    select.items = [(('column', select.items[0][0][1], 'id'), None)]
    return query


KINDS = [
    ('names of columns', column_names),
    ('condition of a join after "where"', joined_conditions),
    ('form of a search', search),
    ('names of table aliases', alias_names),
    ('id of a joined record or its foreign key', joined_ids),
    ('join only for an id left out', unused_joins),
    ('order of the selected columns', selected_columns),
    ('key of a collection selected twice', columns_twice),
    ('sides of a comparison of columns', expressions(sides)),
    ('condition compared with true', expressions(compared_with_true)),
    ('negation resolved', expressions(negations)),
    ('brackets that change nothing', expressions(brackets)),
    ('names of types', expressions(types)),
    ('what exists (...) selects', expressions(exists)),
    ('list as an array', expressions(arrays)),
    ('what the size of a collection counts', expressions(counts)),
    ('enumeration cast to a text', expressions(texts)),
    ('integer cast for a value beyond its limits', expressions(numbers)),
    ('escape character given', expressions(escapes)),
    ('name of the function length', expressions(lengths)),
    ('condition to sort by as a number', expressions(flags)),
    ('order of the conditions', expressions(ordered)),
]


def text(node):
    """A tree as text, to compare and to show it."""
    if isinstance(node, SetOperation):
        result = '(%s) %s (%s)' % (text(node.left), node.operator, text(node.right))
    elif isinstance(node, Select):
        result = 'select ' + ('distinct ' if node.distinct else '') + ', '.join(text(expression) + (' as ' + alias if alias else '') for expression, alias in node.items)
        for kind, table, alias, condition in node.tables:
            result += ' %s %s %s' % (kind, table if isinstance(table, str) else '(' + text(table) + ')', alias) + (' on ' + text(condition) if condition else '')
        result += ' where ' + text(node.where) if node.where else ''
        result += ' group by ' + ', '.join(map(text, node.group)) if node.group else ''
        result += ' having ' + text(node.having) if node.having else ''
    elif isinstance(node, tuple):
        if node[0] in ('and', 'or'):
            return '(' + (' ' + node[0] + ' ').join(map(text, node[1])) + ')'
        if node[0] == 'parameter':
            return '?'
        if node[0] == 'list':
            return '? ...'
        if node[0] == 'column':
            return '.'.join(part for part in node[1:] if part)
        if node[0] == 'columns':
            return '%s.{%d}' % node[1:]
        if node[0] == 'literal':
            return node[1]
        if node[0] == 'brackets':
            return '[' + text(node[1]) + ']'
        return node[0] + '(' + ', '.join(map(text, node[1:])) + ')' if isinstance(node[0], str) else '(' + ', '.join(map(text, node)) + ')'
    elif isinstance(node, list):
        return '[' + ', '.join(map(text, node)) + ']'
    else:
        return str(node)
    result += ' order by ' + ', '.join(text(order) for order in node.order) if node.order else ''
    result += ' limit ' + text(node.limit) if node.limit else ''
    return result + (' offset ' + text(node.offset) if node.offset else '')


@functools.lru_cache(maxsize=None)
def normalize(sql, without=None):
    """The common form."""
    query = Parser(sql).statement()
    for name, function in KINDS:
        if name != without:
            query = function(query)
    return inner_conditions(query)


def values(line):
    """The values of a line of parameters. A list "in (?, ?)" is recorded sorted."""
    return re.findall(r"(?:array)?\[[^\]]*\]|'(?:[^']|'')*'|[^,\s][^,]*", line[len('  -- '):])


@functools.lru_cache(maxsize=4)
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


ORDER_BY_ID = 'search sorted by the id too'
MOVED = 'order of the statements of a call'
FIRST_PAGE = 'first page with an offset'
LARGER_BATCHES = 'fewer statements for a batch'
OFFSET = 'rows before a page without an end left out by the database'
PARAMETERS = 'order of the parameters'


def without_new_order(old, new):
    """
    A criteria search is sorted by the id if by nothing else, or if the values are equal. Before, records came as PostgreSQL made them distinct, which was by the id if it had sorted
    them for that.
    """
    if new.order and new.order[:-1] == old.order and new.order[-1][0][0] == 'column' and new.order[-1][0][2] == 'id' and new.order[-1][1:] == ('asc', None):
        new.order = new.order[:-1]
        return True
    return False


def count_named(query, other):
    """The snapshots name up to three columns of a table in a row, and count more: counted here where they are in the other one."""
    for select, other_select in zip(selects(query), selects(other)):
        counted = {expression[1] for expression, _ in other_select.items if expression[0] == 'columns'}
        items = []
        for expression, alias in select.items:
            if expression[0] in ('column', 'columns') and expression[1] in counted:
                number = expression[2] if expression[0] == 'columns' else 1
                if items and items[-1][0][:2] == ('columns', expression[1]):
                    number += items.pop()[0][2]
                items.append((('columns', expression[1], number), None))
            else:
                items.append((expression, alias))
        select.items = items


def parameters(query, line):
    """The values of the parameters in the order of the common form. Those of a list as a set, it can be filled up with the last one."""
    recorded, result = values(line), []

    def value(number):
        return recorded[number] if number < len(recorded) else None
    for node in nodes(query):
        if isinstance(node, tuple) and node[0] == 'list':
            if len(node) == 2 and value(node[1][1]).startswith('array['):
                result.append(sorted(set(re.findall(r"'(?:[^']|'')*'|[^,\s][^,]*", value(node[1][1])[len('array['):-1]))))
            else:
                result.append(sorted({value(parameter[1]) for parameter in node[1:]}, key=str))
    in_lists = {parameter[1] for node in nodes(query) if isinstance(node, tuple) and node[0] == 'list' for parameter in node[1:]}
    return result + [value(node[1]) for node in nodes(query) if isinstance(node, tuple) and node[0] == 'parameter' and node[1] not in in_lists]


def compare(old_sql, new_sql, without=None):
    """The common forms, and the kinds of differences between them that are not a rule for one statement."""
    old, new, kinds = copy(normalize(old_sql, without)), copy(normalize(new_sql, without)), []
    if 'as _sorted' not in old_sql and without_new_order(old, new):
        kinds.append(ORDER_BY_ID)
    if new.offset and not old.offset:
        # the first page has the offset 0
        old.offset = new.offset
        kinds.append(FIRST_PAGE if new.limit else OFFSET)
    if text(old) != text(new):
        count_named(old, new)
        count_named(new, old)
    return old, new, kinds


@functools.lru_cache(maxsize=None)
def find_kinds(old_sql, new_sql):
    old, new, kinds = compare(old_sql, new_sql)
    for kind, _ in KINDS if text(old) == text(new) else ():
        old_without, new_without, _ = compare(old_sql, new_sql, kind)
        if text(old_without) != text(new_without):
            kinds.append(kind)
    return old, new, tuple(kinds)


def read_changes(path):
    changes = set()
    if path:
        with open(path, encoding='utf-8') as f:
            changes = {line.strip() for line in f if line.strip() and not line.startswith('#')}
    return changes


def records(text):
    """The records of a result: ids, texts in quotes, or several values in brackets."""
    if text.lstrip().startswith("'"):
        return re.findall(r"'.*?'(?= '|\s*$)", text)
    result, depth = [''], 0
    for character in text:
        depth += (character in '({[') - (character in ')}]')
        if character == ' ' and depth == 0:
            result.append('')
        else:
            result[-1] += character
    return result


def in_any_order(result):
    return re.sub(r'\n?(.*)in (?:any|this) order:(.*)', lambda match: '\n' + match.group(1) + ': ' + ' '.join(sorted(records(match.group(2)))), result)


class Result:
    """What the comparison of a file gives."""

    def __init__(self):
        self.counts, self.examples, self.rest, self.serious, self.used, self.total, self.statements = collections.Counter(), {}, [], [], set(), 0, 0
        self.changed = []

    def count(self, kind, where, old_sql, new_sql):
        self.counts[kind] += 1
        self.example(kind, (where, old_sql, new_sql))

    def example(self, kind, example):
        if kind not in self.examples or len(example[1]) < len(self.examples[kind][1]):
            self.examples[kind] = example

    def add(self, other):
        self.counts.update(other.counts)
        for kind, example in other.examples.items():
            self.example(kind, example)
        self.rest += other.rest
        self.serious += other.serious
        self.changed += other.changed
        self.used |= other.used
        self.total += other.total
        self.statements += other.statements


def merge_batches(statements):
    """One statement for all batches of the same records: they are of another size."""
    result = statements[:1]
    batches = {}
    for head, sql, lines in statements[1:]:
        query = normalize(sql)
        key = text(query)
        lists = [node for node in nodes(query) if isinstance(node, tuple) and node[0] == 'list']
        if len(lists) != 1 or sum(isinstance(node, tuple) and node[0] == 'parameter' for node in nodes(query)) != len(lists[0]) - 1:
            result.append((head, sql, lines))
            continue
        ids = {number for line in lines for number in parameters(query, line)[0]}
        if key not in batches:
            batches[key] = [len(result), 0, set()]
            result.append(None)
        batches[key][1] += len(lines)
        batches[key][2] |= ids
        result[batches[key][0]] = (batches[key][1], sql, batches[key][2])
    return result


def in_order_of(texts, statements, other_texts):
    """The statements in the order the others have the same ones; those without one keep their places."""
    remaining, result = list(range(len(texts))), [None] * len(texts)
    for i, other_text in enumerate(other_texts):
        same = next((j for j in ([i] if i in remaining else []) + remaining if texts[j] == other_text), None)
        if same is not None:
            remaining.remove(same)
            result[i] = same
    for i, place in enumerate(result):
        if place is None:
            result[i] = remaining.pop(0)
    return [statements[i] for i in result], result != sorted(result)


CALLS_AT_ONCE = 25


def compare_file(part, old_directory, new_directory, changes):
    (name, first), result = part, Result()
    old_path, new_path = os.path.join(old_directory, name), os.path.join(new_directory, name)
    if not (os.path.exists(old_path) and os.path.exists(new_path)):
        result.serious.append('%s: only in one of the directories' % name)
        return result
    old, new = parse(old_path), parse(new_path)
    for title in list(old) + list(new) if first == 0 else ():
        if title not in old or title not in new:
            result.serious.append('%s %s: only in one of them' % (name, title))
    for title in list(old)[first:first + CALLS_AT_ONCE]:
        if title in new:
            compare_call(result, '%s %s' % (name, title[len('== '):]), old[title], new[title], changes, name + ' *')
    return result


def compare_call(result, where, old, new, changes, all_changes):
    (old_result, a), (new_result, b) = old, new
    result.statements += len(a)
    if old == new:
        return
    if 'in any order:' in old_result and in_any_order(old_result) == in_any_order(new_result):
        # an order where there was none
        old_result = new_result
    if old_result != new_result:
        if where in changes:
            result.used.add(where)
            result.changed.append('%s\n    - %s\n    + %s' % (where, old_result.replace('\n', ' '), new_result.replace('\n', ' ')))
            if 'error:' in old_result or 'error:' in new_result:
                # it ended at another place, with other statements
                return
        elif all_changes in changes and in_any_order(old_result) == in_any_order(new_result):
            result.used.add(all_changes)
            result.counts['other order of the records, on purpose'] += 1
        else:
            result.serious.append('%s: other result\n    - %s\n    + %s' % (where, old_result.replace('\n', ' '), new_result.replace('\n', ' ')))
    a, b = merge_batches(a), merge_batches(b)
    if len(a) != len(b):
        result.serious.append('%s: %d statements, now %d' % (where, len(a), len(b)))
        return
    old_texts, new_texts = [text(normalize(sql)) for _, sql, _ in a], [text(normalize(sql)) for _, sql, _ in b]
    b, moved = in_order_of(new_texts, b, old_texts)
    if moved:
        result.count(MOVED, where, a[-1][1], b[-1][1])
    for (old_head, old_sql, old_values), (new_head, new_sql, new_values) in zip(a, b):
        if old_sql == new_sql:
            if (old_head, old_values) != (new_head, new_values):
                result.serious.append('%s: %s %s, now %s %s' % (where, old_head, old_values, new_head, new_values))
            continue
        result.total += 1
        old_query, new_query, kinds = find_kinds(old_sql, new_sql)
        kinds = list(kinds)
        if text(old_query) != text(new_query):
            result.rest.append((where, text(old_query), text(new_query)))
            continue
        if isinstance(old_head, int) and isinstance(new_head, int):
            if new_head > old_head or old_values != new_values:
                result.serious.append('%s: %d batches of %s, now %d of %s' % (where, old_head, sorted(old_values), new_head, sorted(new_values)))
            elif new_head < old_head:
                kinds.append(LARGER_BATCHES)
            old_values = new_values = []
        elif old_head != new_head:
            result.serious.append('%s: "%s", now "%s" %s' % (where, old_head, new_head, new_sql.replace('\n', ' ')))
        added_offset = None
        if OFFSET in kinds or FIRST_PAGE in kinds:
            # a parameter only the new statement has
            old_query, new_query, added_offset = copy(old_query), copy(new_query), new_query.offset
            old_query.offset = new_query.offset = None
        old_sorted, new_sorted = [parameters(old_query, line) for line in old_values], [parameters(new_query, line) for line in new_values]
        if added_offset and not old_values:
            # no parameter at all
            old_sorted = [[]] * len(new_values)
        if sorted(map(str, old_sorted)) != sorted(map(str, new_sorted)):
            result.serious.append('%s: values %s, now %s' % (where, old_sorted, new_sorted))
        elif FIRST_PAGE in kinds and any(values(line)[added_offset[1]] != '0' for line in new_values):
            result.serious.append('%s: a first page with the offset of another one %s' % (where, new_values))
        elif old_values != new_values and added_offset is None:
            kinds.append(PARAMETERS)
        for kind in kinds:
            result.count(kind, where, old_sql, new_sql)


def main(old_directory, new_directory, changes_path=None):
    changes, result = read_changes(changes_path), Result()
    names = sorted(set(os.listdir(old_directory)) | set(os.listdir(new_directory)))
    parts = []
    for name in names:
        path = os.path.join(old_directory, name)
        parts += [(name, first) for first in range(0, len(parse(path)) if os.path.exists(path) else 1, CALLS_AT_ONCE)]
    with concurrent.futures.ProcessPoolExecutor() as executor:
        for other in executor.map(functools.partial(compare_file, old_directory=old_directory, new_directory=new_directory, changes=changes), parts):
            result.add(other)
    result.serious += ['%s: listed as a change on purpose, but it is none' % change for change in sorted(changes - result.used)]
    print('%d statements, %d with another SQL text\n' % (result.statements, result.total))
    for kind, number in result.counts.items():
        if kind in result.examples:
            where, old_sql, new_sql = result.examples[kind]
            print('%4d  %s\n      %s\n      - %s\n      + %s' % (number, kind, where, old_sql.replace('\n', ' '), new_sql.replace('\n', ' ')))
        else:
            print('%4d  %s' % (number, kind))
    print('\n%d of no known kind' % len(result.rest))
    for where, old_text, new_text in result.rest:
        print('  %s\n  - %s\n  + %s' % (where, old_text, new_text))
    print('\n%d other results on purpose' % len(result.changed))
    for line in result.changed:
        print('  ' + line)
    print('\n%d differences of more than the SQL text' % len(result.serious))
    for line in result.serious:
        print('  ' + line)
    return 1 if result.rest or result.serious else 0


if __name__ == '__main__':
    sys.exit(main(*sys.argv[1:4]))
