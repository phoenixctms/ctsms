#!/bin/bash
# Compiles and runs Calls.java as user ctsms with the libraries of the deployed application: calls.sh <calls.jsonl> <ids.json>
set -e
. "$(dirname "$0")/../vm/sudo.sh"
D=$(cd "$(dirname "$0")" && pwd)
W=$(mktemp -d /tmp/calls.XXXXXX); chmod 777 "$W"; trap 'sudo rm -rf "$W"' EXIT
cp "$D/Calls.java" "$1" "$W/"; chmod a+r "$W"/*
cat > "$W/run.sh" <<E
L=/var/lib/tomcat10/webapps/ROOT/WEB-INF/lib; CP=\$(ls \$L/ctsms-core-*.jar):\$(ls \$L/*.jar | tr '\n' ':')
cd $W; javac -nowarn -cp "\$CP" Calls.java 2>&1 | grep -v '^Note' || true
CTSMS_SECRETS=/ctsms/secrets java -DCTSMS_PROPERTIES=/ctsms/properties -DCTSMS_JAVA=/ctsms/java -DCTSMS_SECRETS=/ctsms/secrets -Dfile.encoding=Cp1252 -Djava.awt.headless=true --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED --add-opens=java.sql/java.sql=ALL-UNNAMED -Xmx2048m -Xss2m -cp "$W:\$CP" Calls $(basename "$1") ids.json
E
sudo -u ctsms bash "$W/run.sh" > "$W/log" 2>&1 || { tail -30 "$W/log"; exit 1; }
grep -aE "^(FAILED|calls:)|error:" "$W/log" || { tail -30 "$W/log"; exit 1; }
cp "$W/ids.json" "$2"
