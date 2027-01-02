#!/bin/bash
# Deploys the war of a built source tree (mvn install -DskipTests) to the Tomcat of this VM: vm/deploy.sh
# Run on the VM, in the source tree that is to be walked. Needs sudo. MIGRATE: migrate.sh of the jakarta conversion tool.
# From stage 6 on (web is jakarta source) the war is deployed as it is: MIGRATE=none
set -e
. "$(dirname "$0")/sudo.sh"
cd "$(dirname "$0")/../../.."
WAR=$(ls web/target/ctsms-*.war 2>/dev/null | grep -v migrated || true)
[ -n "$WAR" ] || { echo "no war in web/target: mvn install -DskipTests" >&2; exit 1; }
[ "$(echo "$WAR" | wc -l)" = 1 ] || { echo "more than one war, delete the old one: $WAR" >&2; exit 1; }
MIGRATE=${MIGRATE:-$(ls ~/jakartaee-migration-*/bin/migrate.sh /usr/share/java/jakartaee-migration-*/bin/migrate.sh 2>/dev/null | head -1)}
OUT=$WAR
if [ "$MIGRATE" != none ]; then
	OUT=${WAR%.war}-migrated.war
	"$MIGRATE" "$WAR" "$OUT" > web/target/migrate.log 2>&1 || { tail -5 web/target/migrate.log >&2; exit 1; }
fi
sudo systemctl stop tomcat10
sudo rm -rf /var/lib/tomcat10/webapps/ROOT
sudo cp "$OUT" /var/lib/tomcat10/webapps/ROOT.war
# dbtool.sh needs the unpacked application, also while Tomcat is stopped
sudo -u tomcat mkdir /var/lib/tomcat10/webapps/ROOT
(cd /var/lib/tomcat10/webapps/ROOT && sudo -u tomcat jar xf ../ROOT.war)
sudo touch -r /var/lib/tomcat10/webapps/ROOT.war /var/lib/tomcat10/webapps/ROOT
git log -1 --format='%h %s' | sudo tee /ctsms/pagewalk-build.txt
echo "deployed $OUT, Tomcat is stopped: vm/restore.sh starts it"
