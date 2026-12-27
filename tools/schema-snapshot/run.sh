#!/bin/bash
# Records or compares the database schema Hibernate makes of the mappings, in a built source tree (mvn install -DskipTests), see README.md:
#   tools/schema-snapshot/run.sh compare|structure|scripts|record [mvn options]
set -e
cd "$(dirname "$0")/../.."

mode=$1
case "$mode" in
  compare|structure|scripts|record) shift ;;
  *) echo "usage: $0 compare|structure|scripts|record [mvn options]" >&2; exit 2 ;;
esac

# what changes with the upgrade: the mapping files and the class of the dialect
mappings=core/target/src/main/java
extension=hbm.xml
dialect=org.phoenixctms.ctsms.PostgreSQLDialect

tools=tools/schema-snapshot
snapshots=core/src/test/schema-snapshots
out=core/target/schema-snapshot
export PGHOST=${PGHOST:-localhost} PGDATABASE=${PGDATABASE:-ctsms_schema} PGUSER=${PGUSER:-ctsms_schema} PGPASSWORD=${PGPASSWORD:-ctsms_schema}
python=$(command -v python3 || command -v python)

# what PostgreSQL holds after the scripts $2... in an empty schema, to the file $1. All in one transaction that is rolled back: nothing stays in the database.
catalog() {
  local result=$1 script
  shift
  {
    echo "begin;"
    echo "create schema schema_snapshot;"
    echo "set local search_path to schema_snapshot;"
    for script in "$@"; do
      # "set -e" does not apply where the result of this function is tested
      cat "$script" || return 1
      echo
    done
    echo "\\o $result"
    cat "$tools/catalog.sql"
    echo "\\o"
    echo "rollback;"
  } > "$out/session.sql"
  # the notices are about names over 63 characters
  PGOPTIONS="-c client_min_messages=warning" psql -X -q -At -v ON_ERROR_STOP=1 -f "$out/session.sql"
}

# the DDL script $2 as snapshots $1-ddl.txt and $1-database.txt
snapshot() {
  "$python" "$tools/snapshot.py" ddl "$2" "$out/$1ddl.txt"
  catalog "$out/$1catalog.tsv" "$2"
  "$python" "$tools/snapshot.py" catalog "$out/$1catalog.tsv" "$out/$1database.txt"
}

rm -rf "$out"
mkdir -p "$out"
mvn -q -pl core --no-transfer-progress dependency:build-classpath -Dmdep.outputFile="$PWD/$out/classpath" -Dmdep.includeScope=runtime "$@"
separator=:
[ "$OS" = Windows_NT ] && separator=";"
echo "log4j.rootLogger=OFF" > "$out/log4j.properties"
java -Dlog4j.configuration=file:"$out/log4j.properties" -cp "core/target/classes$separator$(cat "$out/classpath")" "$tools/SchemaSnapshot.java" \
  "$mappings" "$extension" "$dialect" "$out/schema-create.sql" "$out/mappings.txt"
snapshot "" "$out/schema-create.sql"

result=0
case "$mode" in
  record)
    mkdir -p "$snapshots"
    for name in database ddl mappings; do
      cp "$out/$name.txt" "$snapshots/$name.txt"
      "$python" "$tools/snapshot.py" compare "$snapshots/$name.txt" "$out/$name.txt" || result=1
    done
    ;;
  compare)
    for name in database ddl mappings; do
      "$python" "$tools/snapshot.py" compare "$snapshots/$name.txt" "$out/$name.txt" || result=1
    done
    ;;
  structure)
    "$python" "$tools/snapshot.py" compare --ignore-names "$snapshots/database.txt" "$out/database.txt" || result=1
    ;;
  scripts)
    # core/db/schema-create.sql is the generated schema
    snapshot committed- core/db/schema-create.sql
    for name in ddl database; do
      "$python" "$tools/snapshot.py" compare "$out/$name.txt" "$out/committed-$name.txt" || result=1
    done
    # index-create.sql fits the generated schema, and schema-drop.sql leaves nothing of it
    catalog "$out/indexes-catalog.tsv" "$out/schema-create.sql" core/db/index-create.sql || result=1
    "$python" "$tools/snapshot.py" catalog "$out/indexes-catalog.tsv" "$out/indexes-database.txt"
    echo "core/db/index-create.sql: $(($(wc -l < "$out/indexes-catalog.tsv") - $(wc -l < "$out/catalog.tsv"))) indexes"
    catalog "$out/drop-catalog.tsv" "$out/schema-create.sql" core/db/schema-drop.sql || result=1
    if [ -s "$out/drop-catalog.tsv" ]; then
      echo "core/db/schema-drop.sql leaves:"
      cat "$out/drop-catalog.tsv"
      result=1
    else
      echo "core/db/schema-drop.sql: leaves nothing"
    fi
    ;;
esac
exit $result
