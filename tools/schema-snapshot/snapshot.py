#!/usr/bin/env python3
"""Normalizes and compares the schema snapshots, see README.md.

  snapshot.py ddl <schema-create.sql> <snapshot>      from the DDL of a schema export
  snapshot.py catalog <output of catalog.sql> <snapshot>
  snapshot.py compare [--ignore-names] <expected> <actual>
"""
import difflib
import re
import sys

NAME = r'"[^"]+"|[\w.]+'


def lower(sql):
    """Lower case and single spaces, except in quotes. No quotes around names that do not need them: PostgreSQL sets them for some reserved words."""
    sql = re.sub(r'"([a-z_][a-z0-9_]*)"', r"\1", sql)
    parts = re.split(r"('(?:[^']|'')*'|\"[^\"]*\")", sql)
    return "".join(p if i % 2 else re.sub(r"\s+", " ", p.lower()) for i, p in enumerate(parts)).strip()


def split(sql, separator):
    """Splits at a separator that is not in brackets or quotes."""
    result, depth, start, quote = [], 0, 0, None
    for i, c in enumerate(sql):
        if quote:
            quote = None if c == quote else quote
        elif c in "'\"":
            quote = c
        elif c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
        elif c == separator and depth == 0:
            result.append(sql[start:i].strip())
            start = i + 1
    result.append(sql[start:].strip())
    return [part for part in result if part]


def closing(sql, start):
    """The position after the bracket that closes the one before start."""
    depth, quote = 1, None
    for i in range(start, len(sql)):
        c = sql[i]
        if quote:
            quote = None if c == quote else quote
        elif c in "'\"":
            quote = c
        elif c in "()":
            depth += 1 if c == "(" else -1
            if depth == 0:
                return i + 1
    raise ValueError("bracket not closed: " + sql)


def columns(text):
    return ", ".join(c.strip() for c in text.split(","))


class Ddl:
    """The statements of a schema export. Raises an error for what it does not know, so nothing is left out unnoticed."""

    def __init__(self):
        self.blocks = {}
        self.keys = {}
        self.references = []

    def read(self, sql):
        for statement in split(re.sub(r"(?m)^\s*--.*$", "", sql), ";"):
            self.statement(lower(statement))
        # "references X" means the primary key of X
        for block, line, table, suffix in self.references:
            if "(" not in table:
                table += "(" + self.keys[table] + ")"
            block.append(line.replace("\0", table) + suffix)
        return self.blocks

    def statement(self, sql):
        if match := re.fullmatch(rf"create table (?:if not exists )?({NAME}) \((.*)\)", sql):
            block = self.blocks.setdefault("table " + match[1], [])
            for part in split(match[2], ","):
                if not self.constraint(match[1], block, part):
                    self.column(match[1], block, part)
        elif match := re.fullmatch(rf"alter table (?:if exists )?(?:only )?({NAME}) add (.*)", sql):
            if not self.constraint(match[1], self.blocks["table " + match[1]], match[2]):
                raise ValueError("not known: " + sql)
        elif match := re.fullmatch(rf"create (unique )?index (?:if not exists )?({NAME}) on ({NAME}) ?(.*)", sql):
            self.blocks["table " + match[3]].append(f"{match[1] or ''}index {match[4]}, named {match[2]}")
        elif match := re.fullmatch(rf"create sequence (?:if not exists )?({NAME})(.*)", sql):
            start = re.search(r"start (?:with )?(\d+)", match[2])
            increment = re.search(r"increment (?:by )?(\d+)", match[2])
            if re.sub(r"start (with )?\d+|increment (by )?\d+", "", match[2]).strip():
                raise ValueError("not known: " + sql)
            self.blocks["sequence " + match[1]] = [f"start {start[1] if start else 1}, increment {increment[1] if increment else 1}"]
        else:
            raise ValueError("not known: " + sql)

    def constraint(self, table, block, sql):
        name = ""
        if match := re.match(rf"constraint ({NAME}) ", sql):
            name = ", named " + match[1]
            sql = sql[match.end():]
        if match := re.fullmatch(r"(primary key|unique) ?\(([^()]*)\)", sql):
            block.append(f"{match[1]} ({columns(match[2])}){name}")
            if match[1] == "primary key":
                self.keys[table] = columns(match[2])
        elif match := re.fullmatch(rf"foreign key ?\(([^()]*)\) references ({NAME})(?: ?\(([^()]*)\))?(.*)", sql):
            target = match[2] + ("(" + columns(match[3]) + ")" if match[3] else "")
            self.references.append((block, f"foreign key ({columns(match[1])}) references \0{match[4]}", target, name))
        elif re.fullmatch(r"check ?\(.*\)", sql):
            block.append(sql + name)
        elif name:
            raise ValueError(f"not known in {table}: {sql}")
        else:
            return False
        return True

    def column(self, table, block, sql):
        match = re.fullmatch(rf"({NAME}) (.+)", sql)
        if not match:
            raise ValueError(f"not known in {table}: {sql}")
        name, rest = match.groups()
        # the inline forms of constraints, as lines of their own
        while check := re.search(r" check \(", rest):
            end = closing(rest, check.end())
            block.append(rest[check.start() + 1:end])
            rest = rest[:check.start()] + rest[end:]
        for inline in ("primary key", "unique"):
            if re.search(rf" {inline}\b", rest):
                rest = re.sub(rf" {inline}\b", "", rest)
                block.append(f"{inline} ({name})")
                if inline == "primary key":
                    self.keys[table] = name
        block.append(f"column {name}: {rest.strip()}")


def read_catalog(text):
    blocks = {}
    for line in text.splitlines():
        block, value = line.split("\t", 1)
        if not value.startswith("column "):
            value = lower(value.replace("CREATE ", "", 1))
        blocks.setdefault(block, []).append(value)
    return blocks


ORDER = ["column", "primary key", "unique (", "foreign key", "check", "unique index", "index"]


def write(blocks, path):
    def key(line):
        return next((i for i, start in enumerate(ORDER) if line.startswith(start)), len(ORDER)), line
    lines = []
    for name in sorted(blocks, key=lambda name: (["table", "sequence", "other"].index(name.split(" ")[0]), name)):
        lines += ["== " + name] + sorted(blocks[name], key=key) + [""]
    if not lines:
        raise ValueError("the schema is empty")
    with open(path, "w", encoding="utf-8", newline="\n") as file:
        file.write("\n".join(lines))


def read_snapshot(path, ignore_names):
    blocks = {}
    with open(path, encoding="utf-8") as file:
        for line in file.read().splitlines():
            if line.startswith("== "):
                block = blocks.setdefault(line[3:], [])
            elif line:
                block.append(re.sub(r", named \S+$", "", line) if ignore_names else line)
    if ignore_names:
        blocks = {name: sorted(lines) for name, lines in blocks.items()}
    return blocks


def counts(blocks):
    names = ["table", "entity", "sequence", "other", "column", "primary key", "unique (", "foreign key", "check", "unique index", "index", "property", "many-to-one", "one-to-one",
             "bag", "set"]
    lines = list(blocks) + [line for block in blocks.values() for line in block if not line.startswith("table: ")]
    found = [(name.rstrip(" ("), sum(line.startswith(name) for line in lines)) for name in names]
    return ", ".join(f"{count} {name}" for name, count in found if count)


def compare(expected_path, actual_path, ignore_names):
    expected = read_snapshot(expected_path, ignore_names)
    actual = read_snapshot(actual_path, ignore_names)
    different = 0
    for name in sorted(expected.keys() | actual.keys()):
        if expected.get(name) == actual.get(name):
            continue
        different += 1
        state = ": missing" if name not in actual else ": new" if name not in expected else ""
        print(f"{name}{state}")
        for line in difflib.unified_diff(expected.get(name, []), actual.get(name, []), n=0, lineterm=""):
            if not line.startswith(("---", "+++", "@@")):
                print(f"  {line[0]} {line[1:]}")
    print(f"{actual_path}: {'equal' if not different else str(different) + ' different'} ({counts(actual)})")
    return 1 if different else 0


def main():
    args = sys.argv[1:]
    if args[0] == "compare":
        ignore_names = "--ignore-names" in args
        return compare(*[arg for arg in args[1:] if arg != "--ignore-names"], ignore_names)
    with open(args[1], encoding="utf-8") as file:
        text = file.read()
    write(Ddl().read(text) if args[0] == "ddl" else read_catalog(text), args[2])
    return 0


if __name__ == "__main__":
    sys.exit(main())
