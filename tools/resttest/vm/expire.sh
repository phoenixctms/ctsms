#!/bin/bash
# Makes the passwords of the test's users "rest-expired-..." older than they may get, on the VM: vm/expire.sh
# There is no other way to an expired password than to wait for a day.
set -e
. "$(dirname "$0")/../../pagewalk/vm/sudo.sh"
(cd / && sudo -u postgres psql -v ON_ERROR_STOP=1 -d ctsms -c "update password set timestamp = timestamp - interval '3 days' where user_fk in (select id from users where name like 'rest-expired-%')")
curl -sS --fail -o /dev/null -w 'cache cleared: %{http_code}\n' -X POST http://127.0.0.1:8080/rest/tools/clearhibernatecache
