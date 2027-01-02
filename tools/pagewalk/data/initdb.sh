#!/bin/bash
# Creates the database ctsms anew with the reference data of a new installation, the user of the walk and the demo data
# of the application (dbtool -ldd). Run on the VM in a built and deployed source tree (vm/deploy.sh); about 15 minutes.
# The database that was there is kept as ctsms_before. Only needed to build the test data again: a walk restores the
# finished dump (vm/restore.sh).
set -e
. "$(dirname "$0")/../vm/sudo.sh"
cd "$(dirname "$0")/../../.."
DB=$PWD/core/db
M=/ctsms/master_data
T() { echo "$(date +%T) dbtool $1"; sudo -u ctsms /ctsms/dbtool.sh "$@" > /tmp/initdb.log 2>&1 || { tail -30 /tmp/initdb.log; exit 1; }; }
sudo systemctl stop cron tomcat10 || true
pg() { sudo -u postgres psql -v ON_ERROR_STOP=1 -q "$@"; }
if [ "$(pg -Atc "select count(*) from pg_database where datname='ctsms_before'")" = 0 ]; then
	pg -c 'alter database ctsms rename to ctsms_before'
else
	pg -c 'drop database if exists ctsms'
fi
pg -c "create database ctsms encoding 'UTF8' template template0 owner ctsms"
pg ctsms < "$DB/dbtool.sql" > /dev/null
for f in schema-create index-create schema-set-version; do sudo -u ctsms psql -v ON_ERROR_STOP=1 -q ctsms < "$DB/$f.sql" > /dev/null; done
T -i -f
# the files of the repository master-data, current master: the services check the permissions of this file
W=$(mktemp -d); git clone -q --depth 1 https://github.com/phoenixctms/master-data.git "$W/m"; git -C "$W/m" log -1 --format='master-data %h %cd'
sudo install -o ctsms -g ctsms -m 664 "$W"/m/*.* $M/; rm -rf "$W"
T -icp $M/criterion_property_definitions.csv
T -ipd $M/permission_definitions.csv
for o in imi ims imc imt imp immm imd imifi imifv imsi impi imjf imcc; do T -$o $M/mime.types -e ISO-8859-1; done
T -it $M/titles.csv -e ISO-8859-1
T -ib $M/kiverzeichnis_gesamt_de_1347893202433.csv -e ISO-8859-1
T -ic $M/countries.txt -e ISO-8859-1
T -iz $M/streetnames.csv -e utf-8
T -is $M/streetnames.csv -e utf-8
T -iis $M/icd10gm2012syst_claml_20110923.xml -sl de
T -iai $M/icd10gm2012_alphaid_edv_ascii_20110930.txt -e ISO-8859-1 -isr icd10gm2012syst_claml_20110923
T -ios $M/ops2012syst_claml_20111103.xml -sl de
T -ioc $M/ops2011alpha_edv_ascii_20111031.txt -osr ops2012syst_claml_20111103
T -ia $M/asp_register_20240316.xls -e Cp1252
# test data only, so the passwords are no secrets
T -cd -dlk my_department -dp walk-department
T -cu -dlk my_department -dp walk-department -u walk -p walk-password -pp "INVENTORY_MASTER_ALL_DEPARTMENTS,STAFF_MASTER_ALL_DEPARTMENTS,COURSE_MASTER_ALL_DEPARTMENTS,TRIAL_MASTER_ALL_DEPARTMENTS,PROBAND_MASTER_ALL_DEPARTMENTS,USER_ALL_DEPARTMENTS,INPUT_FIELD_MASTER,MASS_MAIL_MASTER_ALL_DEPARTMENTS,INVENTORY_MASTER_SEARCH,STAFF_MASTER_SEARCH,COURSE_MASTER_SEARCH,TRIAL_MASTER_SEARCH,PROBAND_MASTER_SEARCH,USER_MASTER_SEARCH,INPUT_FIELD_MASTER_SEARCH,MASS_MAIL_MASTER_SEARCH,DEPARTMENT_ALL_DEPARTMENTS,DEPARTMENT_MASTER_SEARCH"
T -ldd -f
pg -Atc "select pg_size_pretty(pg_database_size('ctsms'))"
echo "$(date +%T) done"
