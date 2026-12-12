#!/bin/bash

set -e

# $1: config-default branch or tag (default master)
mkdir /ctsms
wget --no-verbose --tries=5 --waitretry=10 --retry-on-http-error=429,500,502,503,504 --no-check-certificate --content-disposition "https://github.com/phoenixctms/config-default/archive/${1:-master}.tar.gz" -O /ctsms/config.tar.gz
tar -zxvf /ctsms/config.tar.gz -C /ctsms --strip-components 1
rm /ctsms/config.tar.gz -f          
wget --no-verbose --tries=5 --waitretry=10 --retry-on-http-error=429,500,502,503,504 https://api.github.com/repos/phoenixctms/master-data/tarball/master -O /ctsms/master-data.tar.gz
mkdir /ctsms/master_data
tar -zxvf /ctsms/master-data.tar.gz -C /ctsms/master_data --strip-components 1
rm /ctsms/master-data.tar.gz -f
chown ctsms:ctsms /ctsms -R
chmod 777 /ctsms -R
# the secret store for the secret:<name> values of config-default (database_password=secret:database_password, the
# database password of setup_database.sh): readable by the runner (dbtool, Selenium tests) and by Tomcat (group ctsms),
# not by others, as SecretStore requires
install -d -m 750 -o runner -g ctsms /ctsms/secrets
(umask 027 && printf '%s' 'ctsms' > /ctsms/secrets/database_password)
chown runner:ctsms /ctsms/secrets/database_password
