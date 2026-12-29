# Schema snapshots

The database schema Hibernate makes of the mappings, and what it understood of the mappings, compared with a recorded snapshot. They are there to see what a change of the
persistence layer (Hibernate, the mapping files, the dialect) does to the schema. They run on demand only, not with `mvn install` and not in the CI.

## Database

A PostgreSQL database to apply the DDL to. The schema is created in a transaction that is rolled back, so nothing in the database is changed; still better use one of its own:

```
sudo -u postgres psql -c "create role ctsms_schema login password 'ctsms_schema'"
sudo -u postgres createdb -O ctsms_schema -T template0 -E UTF8 --lc-collate=C --lc-ctype=C ctsms_schema
```

Another one: the variables of `psql` (`PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`).

## Run

In a source tree built with `mvn install -DskipTests` (Linux or Git Bash, with `psql` and Python 3). The mapping files are read from `core/target`, so build again after a change of the
model or the templates. A changed template alone generates nothing: touch `mda/src/main/config/andromda.xml` before.

| command | |
| --- | --- |
| `tools/schema-snapshot/run.sh compare` | compares with the snapshots |
| `tools/schema-snapshot/run.sh structure` | compares what PostgreSQL holds, without the names of constraints and indexes (these may change with a Hibernate version) |
| `tools/schema-snapshot/run.sh scripts` | compares `core/db/schema-create.sql` with the generated schema, and checks that `index-create.sql` and `schema-drop.sql` fit it |
| `tools/schema-snapshot/run.sh record` | writes the snapshots, see `git diff` for what changed |

Options after the command go to `mvn`, which only looks up the classpath. Each run ends with exit code 1 if something is different, and prints it by table:

```
table proband
  - column beacon: character varying(1024) not null
  + column beacon: character varying(255) not null
```

What a run got is in `core/target/schema-snapshot`, also the DDL as Hibernate made it (`schema-create.sql`).

Record again with each change of the model, and read the diff: it should show the change of the model only.

## Snapshots

In `core/src/test/schema-snapshots`, a block per table or entity, everything sorted by name:

| file | |
| --- | --- |
| `database.txt` | what the PostgreSQL catalog holds after the DDL was applied to an empty schema. The one that counts: it does not depend on how Hibernate writes its DDL. |
| `ddl.txt` | the DDL of `SchemaScripts`, the class that writes `core/db/schema-create.sql`. Has only the names Hibernate gives (foreign keys), not those PostgreSQL makes for primary keys and unique constraints. |
| `mappings.txt` | what Hibernate made of the mappings and the schema does not show: id generator, Java and JDBC type of each property, lazy, fetch, cascade, inverse, cache |

- The order of the columns in a table is left out: in join tables it follows the order the mapping files are read in. The order of the columns in a key is kept.
- `mappings.txt`: `org.phoenixctms.ctsms.domain.` is left out of class names. A line of a property is `name: column, Java type as JDBC type by Hibernate type`. The names after `by`
  change with the Hibernate version, the rest should not.

## With another Hibernate version

`SchemaSnapshot.java` is not part of the build (`java` compiles it when it runs). It uses classes of Hibernate, has to follow the version, and is written for Hibernate 5.6 now. The
DDL comes from `SchemaScripts` in `core`, which is the same for 5.6 and 7. The extension of the mapping files and the class of the dialect are set in `run.sh`. `snapshot.py` stops with an error at DDL it does not know.
