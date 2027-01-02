#!/bin/bash
# Settings of the server for the test, on the VM: vm/settings.sh [off | key=value ... | web:key=value ...]
# Without arguments: the same host name in addresses on both servers (they are in mails, lists and the QR codes of PDFs).
# With arguments: these settings as well, instead of those of the last call. web: = settings of the web application.
# off: takes all of them out again.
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
curl -s -o /dev/null -w 'settings read again: %{http_code}\n' -X POST http://127.0.0.1:8080/rest/tools/clearresourcebundlecache
