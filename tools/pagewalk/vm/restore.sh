#!/bin/bash
# Puts the test data of the walk back and starts the deployed application, before every run: vm/restore.sh [folder]
# folder: written by vm/save.sh, default ~/pagewalk. Run on the VM in the source tree that is deployed (vm/deploy.sh).
#   - the database ctsms is replaced; newer schema-up-*.sql files of the source tree are applied
#   - /ctsms/external_files is replaced; what was there before the first restore is kept as external_files.before
#   - cron is stopped: its jobs change the data between two runs and would send mails
#   - the clock of Tomcat starts at CLOCK, so "today" is the same day in every run (package libfaketime)
# CLOCK= (empty): the real time, as the Selenium suite needs it.
set -e
. "$(dirname "$0")/sudo.sh"
W=$(cd "${1:-$HOME/pagewalk}" && pwd)
CLOCK=${CLOCK-2027-01-04 09:00:00}
SQL=$(cd "$(dirname "$0")/../../../core/db" && pwd)
DROPIN=/etc/systemd/system/tomcat10.service.d/pagewalk-clock.conf
for f in ctsms.dump files.tgz version.txt; do [ -s "$W/$f" ] || { echo "$W/$f is missing" >&2; exit 1; }; done
tar -tzf "$W/files.tgz" > /dev/null
sudo systemctl stop cron tomcat10
pg() { (cd / && sudo -u postgres psql -v ON_ERROR_STOP=1 -q "$@"); }
pg -c 'drop database if exists ctsms' -c "create database ctsms encoding 'UTF8' template template0 owner ctsms"
# the user postgres cannot read the home folder; -j needs a file
D=$(mktemp /tmp/pagewalk.XXXXXX); trap 'rm -f "$D"' EXIT; cp "$W/ctsms.dump" "$D"; chmod 644 "$D"
(cd / && sudo -u postgres pg_restore --exit-on-error -d ctsms -j "$(nproc)" "$D")
# the schema version is the comment of the database, which the dump of a single database leaves out
pg ctsms -Atc "select set_database_version('$(tail -1 "$W/version.txt")')" 2> /dev/null
pg ctsms < "$SQL/schema-up-master.sql" > /dev/null 2>&1 || { echo "schema-up-master.sql failed" >&2; exit 1; }
echo "schema version: dump $(tail -1 "$W/version.txt"), now $(pg ctsms -Atc 'select get_database_version()')"
pg ctsms -c 'vacuum analyze'

[ -e /ctsms/external_files.before ] || sudo mv /ctsms/external_files /ctsms/external_files.before
sudo rm -rf /ctsms/external_files
sudo tar -C /ctsms -xpzf "$W/files.tgz"
# the password of the site, for jobs; data/initdb.sh sets it
S=/ctsms/secrets/departments/my_department
if ! echo -n walk-department | sudo cmp -s - $S; then
	[ -z "$(sudo ls $S 2> /dev/null)" ] || sudo cp -p $S "$S.before"
	echo -n walk-department | sudo tee $S > /dev/null; sudo chown tomcat:ctsms $S; sudo chmod 640 $S
fi

if [ -n "$CLOCK" ]; then
	L=$(ls /usr/lib/*/faketime/libfaketime.so.1 | head -1)
	[ -n "$L" ] || { echo "package libfaketime is missing" >&2; exit 1; }
	# The last two belong together: waits and timeouts of Java go by the monotonic clock, which stays the real one. With
	# the monotonic fix of libfaketime they return at once (threads spin, a page takes 30 s), with a faked monotonic
	# clock and no fix they never return (Tomcat does not stop).
	sudo mkdir -p "$(dirname $DROPIN)"
	printf '[Service]\nEnvironment="LD_PRELOAD=%s" "FAKETIME=@%s" "FAKETIME_DISABLE_SHM=1" "FAKETIME_DONT_FAKE_MONOTONIC=1" "FAKETIME_FORCE_MONOTONIC_FIX=0"\n' "$L" "$CLOCK" | sudo tee $DROPIN > /dev/null
else
	sudo rm -f $DROPIN
fi
sudo systemctl daemon-reload
sudo systemctl start tomcat10
for i in $(seq 120); do
	[ "$(curl -s --max-time 30 -o /dev/null -w '%{http_code}' http://127.0.0.1:8080/login.jsf)" = 200 ] && break
	[ "$i" -lt 120 ] || { echo "the application does not answer, see journalctl -u tomcat10" >&2; exit 1; }
	sleep 1
done
echo "ready after $SECONDS s, server time: $(curl -sI --max-time 30 http://127.0.0.1:8080/login.jsf | grep -i '^date')"
