#!/bin/bash
# Runs the tests of a built source tree (mvn install -DskipTests), see README.md:
#   tools/selenium/run.sh unit|login|proband|trial|all [mvn options]
set -e
cd "$(dirname "$0")/../.."

: "${CTSMS_PROPERTIES:=/ctsms/properties}"
: "${CTSMS_JAVA:=/ctsms/java}"
: "${CTSMS_SECRETS:=/ctsms/secrets}"
: "${CTSMS_TEST_BASEURL:=http://localhost:8080}"
: "${CTSMS_TEST_SIGNUP_DEPARTMENT:=my_department}"

run() {
  local tests=$1
  shift
  mvn -pl core resources:testResources compiler:testCompile surefire:test --no-transfer-progress -DskipTests=false \
    ${tests:+"-Dtest=$tests"} \
    -DCTSMS_PROPERTIES="$CTSMS_PROPERTIES" -DCTSMS_JAVA="$CTSMS_JAVA" -DCTSMS_SECRETS="$CTSMS_SECRETS" \
    -Dctsms.test.baseurl="$CTSMS_TEST_BASEURL" -Dctsms.test.windowsize=1560,900 \
    -Dctsms.test.signupurl="$CTSMS_TEST_SIGNUPURL" -Dctsms.test.signupdepartment="$CTSMS_TEST_SIGNUP_DEPARTMENT" \
    -Dctsms.test.signupdepartmentpassword="$CTSMS_TEST_SIGNUP_DEPARTMENT_PASSWORD" \
    -Dctsms.test.directory="$PWD/core/target/selenium" "$@"
}

selenium() {
  if [ -d "$CTSMS_SECRETS" ] && [ ! -r "$CTSMS_SECRETS" ]; then
    echo "$CTSMS_SECRETS is not readable (database password): sudo usermod -aG ctsms $USER, then log in again" >&2
    exit 1
  fi
  if ! curl -fsSLk -o /dev/null --max-time 60 "$CTSMS_TEST_BASEURL/"; then
    echo "no Phoenix CTMS at $CTSMS_TEST_BASEURL (CTSMS_TEST_BASEURL)" >&2
    exit 1
  fi
  local tests=$1 name=$2
  shift 2
  run "$tests" -Dctsms.test.name="$name" "$@"
  echo "report: $PWD/core/target/selenium/$name.html"
}

suite=$1
[ $# -gt 0 ] && shift
case "$suite" in
  unit) run "" "$@" ;;
  login) selenium '**/selenium/login/*Test' "Login Tests" "$@" ;;
  proband) selenium '**/selenium/proband/*Test' "Proband Tests" "$@" ;;
  trial) selenium '**/selenium/trial/*Test' "Trial Tests" "$@" ;;
  all) selenium '**/selenium/**/*Test' "Tests" "$@" ;;
  *) echo "usage: $0 unit|login|proband|trial|all [mvn options]" >&2; exit 2 ;;
esac
