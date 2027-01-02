#!/bin/bash
# Settings of the server for the test, on the VM: vm/settings.sh [off | key=value ... | web:key=value ...]
# Without arguments: the same host name in addresses on both servers (they are in mails, lists and the QR codes of PDFs).
# With arguments: these settings as well, instead of those of the last call. web: = settings of the web application.
# off: takes all of them out again.
# Except for off it also marks two job types as daily ones in the database (a restore takes that back), for the suite upload: others
# are started when they are added, a JVM for each, and the suite adds 80. Cron has to be off.
set -e
. "$(dirname "$0")/../../pagewalk/vm/sudo.sh"
P=/ctsms/properties; CORE=$P/ctsms-settings.properties; WEB=$P/org/phoenixctms/ctsms/web/settings.properties
for f in $CORE $WEB; do sudo sed -i '/^# resttest$/,/^# resttest end$/d' $f; done
add() { f=$1; shift; printf '%s\n' '# resttest' "$@" '# resttest end' | sudo tee -a "$f" > /dev/null; }
if [ "$1" != off ]; then
	core=(http_host=resttest.example); web=()
	for s in "$@"; do case $s in web:*) web+=("${s#web:}");; *) core+=("$s");; esac; done
	# the file may end without a line break
	for f in $CORE $WEB; do [ -z "$(sudo tail -c1 $f)" ] || echo | sudo tee -a $f > /dev/null; done
	add $CORE "${core[@]}"
	[ ${#web[@]} = 0 ] || add $WEB "${web[@]}"
fi
[ "$1" = off ] || (cd / && sudo -u postgres psql -q -v ON_ERROR_STOP=1 -d ctsms -c "update job_type set daily = true where name_l10n_key in ('import_ecrfs', 'export_ecrfs')")
curl -sS --fail -o /dev/null -w 'cache cleared: %{http_code}\n' -X POST http://127.0.0.1:8080/rest/tools/clearhibernatecache
curl -sS --fail -o /dev/null -w 'settings read again: %{http_code}\n' -X POST http://127.0.0.1:8080/rest/tools/clearresourcebundlecache
