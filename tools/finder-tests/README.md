# Tests of the DAO finders

They call the finders of the DAOs on a small made up dataset, and compare what comes back (ids, order, row count) and the SQL Hibernate made with a recorded snapshot. They
are there to see what a change of the persistence layer (Hibernate, Spring) does to the queries. They run on demand only, not with `mvn install` and not in the CI.

## Database

They need a PostgreSQL database of their own, with collation C and a name ending with `_daotest`. **All its tables are dropped with each run.**

```
sudo -u postgres psql -c "create role ctsms_daotest login password 'ctsms_daotest'"
sudo -u postgres createdb -O ctsms_daotest -T template0 -E UTF8 --lc-collate=C --lc-ctype=C ctsms_daotest
```

Another one: `-Dctsms.finder.jdbcUrl=... -Dctsms.finder.username=... -Dctsms.finder.password=...`, added to the commands below.

## Run

In a source tree built with `mvn install -DskipTests` (Linux or Git Bash):

| command | |
| --- | --- |
| `tools/finder-tests/run.sh compare` | compares results and SQL with the snapshots |
| `tools/finder-tests/run.sh results` | compares the results only (after an upgrade, when the SQL is known to differ) |
| `tools/finder-tests/run.sh reversed` | compares the results after inserting the rows in reversed order: fails where a page or an order depends on more than the "order by" of the finder |
| `tools/finder-tests/run.sh record` | writes the snapshots, see `git diff` for what changed |
| `tools/finder-tests/run.sh compare -Dtest=ProbandDaoFinderTest#findByPhysician` | one class or finder (the coverage is then the one of this run) |

What a run got is also in `core/target/finder-snapshots`, to diff it with `core/src/test/finder-snapshots`. The log of the run is `core/target/finder-tests.log`
(`log4j-finderTest.properties`: warnings only, a new file for each run).

Each run ends with the coverage of the finders. The JaCoCo report of the packages `domain` and `query` is `core/target/finder-coverage/index.html`;
`python3 tools/finder-tests/coverage.py ProbandDaoImpl` lists the lines of a class with branches that were not taken.

## Snapshots

One text file per test class in `core/src/test/finder-snapshots`, with a block per call:

```
== findByTrial: trial, second page by title
count: 1
ProbandGroup in this order: 402
row count: 3
sql, executed 1x:
  select count(distinct pgi1_0.ID)
  from PROBAND_GROUP pgi1_0
  where pgi1_0.TRIAL_FK=?
  -- 321
```

- `in this order` if a statement has an `order by`, else `in any order` (sorted by id: such an order means nothing).
- The aliases of the columns are left out, and four or more columns of a table are only counted (`pgi1_0.{9 columns}`).
- The lines with `--` are the parameters, a line for each time the statement was executed. The values of an `in (?, ?)` list are sorted: the order of the ids of a batch fetch differs from run to run.
- Times of the test run are `<now>`, `<today>` (its start) or `<a day ago>` (`recent_journal_entry_period` in the settings).
- `<now + MONTH>` or `<today - MONTH>`: a time a period before or after the test run, in the parameters of a search. Only for calls after `setPeriod`, so that a date of the dataset does
  not look like one by chance.

### SQL text that changes on purpose

When a DAO moves to another query API, or Hibernate to another version, the text of the SQL changes and nothing else may. `python tools/finder-tests/sqldiff.py core/src/test/finder-snapshots <new snapshots>`
compares the recorded snapshots with new ones (after a run with `compare`, those are in `core/target/finder-snapshots`), sorts the differences into kinds (names of aliases,
brackets, ...) and prints an example of each. It fails if there is a difference of no known kind, or if results, values or the number of statements differ. The order of the joins is
a difference it does not accept, as it is the plan. Results that change on purpose are listed in a file (third argument, see the head of the script). Record the snapshots again only
after it passes, in a commit of its own.

## A test for another DAO

A class `<Name>DaoFinderTest extends FinderTestBase` in `core/src/test/java/org/phoenixctms/ctsms/finder`, with a test method per finder, named like it. Each `call` is a line with
a name that tells what is special about its arguments. Pages and sorted results need a sort field without equal values, else their order is not defined: check it with `run.sh reversed` after recording. An error of a finder fails the test, also when
recording, unless it is expected (`callFails`). Rows for it go to `FinderDataset`. Call the DAO interfaces only and use no class of Hibernate or Spring, so the tests stay as they are when
these change. The one exception are the queries that exist on an implementation class only (the services call them through `ServiceUtil.unwrapDao`): `getDaoImpl` of the base class, for
nothing else. Read the recorded results before committing them: recording takes whatever comes.

The finders every DAO has without being in the model (`loadAll`, `loadAllSorted`, `search`, `searchUnique...`) are in `GeneratedDaoFinderTest`, for all DAOs in one snapshot.

## Searches

The criteria searches (`QueryUtil`, which makes HQL of the terms of a search, and the parser in `query/parser`) have tests of their own, on `SearchTestBase`. They call `findByCriteria` and
`getCountByCriteria` of the DAOs like the services do, with terms made of the name key of a criterion property, a restriction and a value (`where`, `and`, `or`, `tie`):

| class | |
| --- | --- |
| `SearchPropertyFinderTest` | a search by each criterion property: its joins |
| `SearchRestrictionFinderTest` | each restriction, with each value type it is made for |
| `SearchQueryFinderTest` | brackets, set operations, pages, order, count, column filters |
| `SearchParserFinderTest` | syntax check and its errors, intermediate sets, terms written as text and read from it |

The snapshot has the SQL the HQL was translated to; the HQL itself is not visible outside of `QueryUtil`. The statements that read the ties, properties and restrictions before each search are
left out, they are the same all the time. `SearchParserFinderTest` records results only: how the parser finds a record by its name depends on batches that differ from run to run.

The criterion properties are in `core/src/test/resources/finder-criterion-properties.csv`, a copy of the columns needed of `criterion_property_definitions.csv` of the master data, with some at
its end for what no property there uses. After a change of the master data, copy the new lines to the end of the file: the ids are given by the order of the lines.

## Services

`ServiceFinderTest` calls methods of the services on the same dataset, for faults that show in a service only (`getBean(InventoryServiceImpl.class)`, without the interceptors for logon and
permissions). It records results only. The user of a call may not decrypt, unless the test says so (`setDecrypt`).

## Sessions and transactions

`DaoSessionTest` runs with them, because it needs the database, but has no snapshot: when the DAOs open, flush and close a Hibernate session with and without a transaction, what
`commitAndResumeTransaction` keeps, and the classes of the exceptions. It uses Spring and removes the rows it writes. `DaoLockTest` (row locks against a second connection) and
`LazyPropertyTest` (the content of files is read only when asked for) and `LongValueTest` (no index on the photo and the comments of subjects) are like it.
