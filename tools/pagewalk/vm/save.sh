#!/bin/bash
# Writes the test data of the walk, as it is on this VM after data/initdb.sh and data/calls.sh, to a folder:
#   vm/save.sh <ids.json of calls.sh> [folder, default ~/pagewalk]
#   ctsms.dump       the database (pg_dump -Fc)
#   files.tgz        /ctsms/external_files: uploaded files that belong to rows of the database
#   entities.json    the ids of the entities the walk opens and the last id given out (walk.py reads a copy of it)
#   version.txt      source and schema version the data was made with
set -e
. "$(dirname "$0")/sudo.sh"
TO=${2:-$HOME/pagewalk}; mkdir -p "$TO"; TO=$(cd "$TO" && pwd)
# into a folder of its own first: a failure must not leave half of a new data set in the old one
W=$(mktemp -d "$TO.XXXXXX"); trap 'rm -rf "$W"' EXIT
(cd / && sudo -u postgres pg_dump -Fc ctsms) > "$W/ctsms.dump"
sudo tar -C /ctsms -czf - external_files > "$W/files.tgz"
last=$(cd / && sudo -u postgres psql -d ctsms -Atc 'select last_value from hibernate_sequence')
sed "s/}\s*$/,\"last_id\":$last}/" "$1" > "$W/entities.json"
{ cat /ctsms/pagewalk-build.txt; cat ~/pw/config-version.txt 2> /dev/null || true; cd /; sudo -u postgres psql -d ctsms -Atc 'select get_database_version()'; } > "$W/version.txt"
mv "$W"/* "$TO/"
ls -l "$TO"; cat "$TO/version.txt"
