#!/bin/bash
# Runs the tests of the DAO finders in a built source tree (mvn install -DskipTests), see README.md:
#   tools/finder-tests/run.sh compare|results|reversed|record [mvn options]
set -e
cd "$(dirname "$0")/../.."

case "$1" in
  compare) mode=(-Dctsms.finder.mode=compare) ;;
  results) mode=(-Dctsms.finder.mode=compare -Dctsms.finder.compare=results) ;;
  reversed) mode=(-Dctsms.finder.mode=compare -Dctsms.finder.compare=results -Dctsms.finder.reversed=true) ;;
  record) mode=(-Dctsms.finder.mode=record) ;;
  *) echo "usage: $0 compare|results|reversed|record [mvn options]" >&2; exit 2 ;;
esac
shift

exec=core/target/finder-tests.exec
rm -rf "$exec" core/target/finder-coverage
result=0
mvn -pl core -Pfinder-tests --no-transfer-progress jacoco:prepare-agent@finder-agent resources:testResources compiler:testCompile surefire:test \
  "${mode[@]}" "$@" || result=$?
# also after a difference, but not if the tests did not run
if [ -s "$exec" ]; then
  mvn -q -pl core -Pfinder-tests --no-transfer-progress jacoco:report@finder-report && python3 tools/finder-tests/coverage.py || result=1
fi
exit $result
