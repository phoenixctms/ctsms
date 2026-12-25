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
  select count(distinct this_.ID) as y0_
  from PROBAND_GROUP this_
  where this_.TRIAL_FK=?
  -- 321
```

- `in this order` if a statement has an `order by`, else `in any order` (sorted by id: such an order means nothing).
- The aliases of the columns are left out, and four or more columns of a table are only counted (`this_.{9 columns}`).
- The lines with `--` are the parameters, a line for each time the statement was executed. The values of an `in (?, ?)` list are sorted: the order of the ids of a batch fetch differs from run to run.
- Times of the test run are `<now>`, `<today>` (its start) or `<a day ago>` (`recent_journal_entry_period` in the settings).

## A test for another DAO

A class `<Name>DaoFinderTest extends FinderTestBase` in `core/src/test/java/org/phoenixctms/ctsms/finder`, with a test method per finder, named like it. Each `call` is a line with
a name that tells what is special about its arguments. Pages and sorted results need a sort field without equal values, else their order is not defined: check it with `run.sh reversed` after recording. An error of a finder fails the test, also when
recording, unless it is expected (`callFails`). Rows for it go to `FinderDataset`. Call the DAO interfaces only and use no class of Hibernate or Spring, so the tests stay as they are when
these change. Read the recorded results before committing them: recording takes whatever comes.
