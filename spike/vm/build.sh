#!/bin/bash
# SPIKE: port the web module and build the war. usage: vm/build.sh [view scope annotation] [package of session and application scope] [maven options]
cd "$(dirname "$0")/.." || exit 1
pgrep -f org.codehaus.plexus.classworlds && { echo "a maven build is running"; exit 1; }
rm -rf target/classes target/pfspike
python3 port.py ../web/src/main/java target/ported-java "${1:-org.phoenixctms.spike.scope.ViewScoped}" "${2:-org.phoenixctms.spike.scope}" > target/port.log || exit 1
python3 port_views.py ../web/src/main/webapp target/ported-webapp > target/port_views.log || exit 1
mvn -q -o package "${@:3}" > target/build.log 2>&1 || mvn -q package "${@:3}" > target/build.log 2>&1; r=$?
tail -5 target/build.log; ls -la target/*.war; exit $r
