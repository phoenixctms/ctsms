#!/bin/bash
# Compiles and runs Calls.java as user ctsms with the libraries of the deployed application: calls.sh <calls.jsonl> <ids.json>
# Ends with an error, and without ids.json, if a call fails.
set -e
. "$(dirname "$0")/../vm/sudo.sh"
D=$(cd "$(dirname "$0")" && pwd)
# the folder belongs to ctsms, nobody else can change what runs as ctsms
W=$(cd / && sudo -u ctsms mktemp -d /tmp/calls.XXXXXX); trap '(cd / && sudo rm -rf "$W")' EXIT
put() { (cd / && sudo -u ctsms tee "$W/$1" > /dev/null); }
put Calls.java < "$D/Calls.java"
put calls.jsonl < "$1"
put run.sh <<'RUN'
L=/var/lib/tomcat10/webapps/ROOT/WEB-INF/lib; CP=$(ls $L/ctsms-core-*.jar):$(ls $L/*.jar | tr '\n' ':')
cd "$1"; javac -nowarn -cp "$CP" Calls.java 2>&1 | grep -v '^Note' || true
CTSMS_SECRETS=/ctsms/secrets java -DCTSMS_PROPERTIES=/ctsms/properties -DCTSMS_JAVA=/ctsms/java -DCTSMS_SECRETS=/ctsms/secrets -Dfile.encoding=Cp1252 -Djava.awt.headless=true --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED --add-opens=java.sql/java.sql=ALL-UNNAMED -Xmx2048m -Xss2m -cp ".:$CP" Calls calls.jsonl ids.json
RUN
LOG=$(mktemp); ok=0
(cd / && sudo -u ctsms bash "$W/run.sh" "$W") > "$LOG" 2>&1 || ok=1
grep -aE "^(FAILED|calls:)|error:" "$LOG" || { tail -30 "$LOG"; ok=1; }
rm -f "$LOG"
[ $ok = 0 ] || exit 1
(cd / && sudo cat "$W/ids.json") > "$2"
