#!/bin/bash
# Runs the tests of the DAO finders in a built source tree (mvn install -DskipTests), see README.md:
#   tools/finder-tests/run.sh compare|results|record [mvn options]
set -e
cd "$(dirname "$0")/../.."

case "$1" in
  compare) mode=(-Dctsms.finder.mode=compare) ;;
  results) mode=(-Dctsms.finder.mode=compare -Dctsms.finder.compare=results) ;;
  record) mode=(-Dctsms.finder.mode=record) ;;
  *) echo "usage: $0 compare|results|record [mvn options]" >&2; exit 2 ;;
esac
shift

result=0
mvn -pl core -Pfinder-tests --no-transfer-progress jacoco:prepare-agent@finder-agent resources:testResources compiler:testCompile surefire:test \
  "${mode[@]}" "$@" || result=$?
# also after a difference
mvn -q -pl core -Pfinder-tests --no-transfer-progress jacoco:report@finder-report && python3 tools/finder-tests/coverage.py
exit $result
