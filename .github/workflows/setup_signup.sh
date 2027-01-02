#!/bin/bash
set -e

# Serves the Signup web app of the bulk-processor like an installed instance (install-debian + config-default):
# Apache with mod_fcgid at https://127.0.0.1/signup/, sessions in Redis. Static files and their response headers
# come from Apache there, so the ZAP scan has to go through it. Run as root, after setup_bulkprocessor.sh and
# setup_tomcat10.sh (group tomcat); /ctsms holds config-default (download_masterdata.sh), with its Signup
# configuration and install/apache files.

bash "$(dirname "$0")/apt_install.sh" apache2 libapache2-mod-jk libapache2-mod-fcgid redis-server
cpanm --notest Dancer::Session::Redis

# redis as in install-debian (install.sh): unix socket only, readable by apache
sed -i 's/^port .*/port 0/' /etc/redis/redis.conf
sed -i 's/^# unixsocket \/.*$/unixsocket \/var\/run\/redis\/redis-server.sock/' /etc/redis/redis.conf
sed -i 's/^# unixsocketperm .*$/unixsocketperm 770/' /etc/redis/redis.conf
usermod -aG redis www-data
systemctl restart redis-server

# the secrets of the signup users (written by dbtool as runner, read by apache through the ctsms group)
install -d -m 2770 -o runner -g ctsms /ctsms/secrets/signup

# the mod_jk workers file the installer's jk.conf names (install-debian's install.sh puts it there). Tomcat keeps its
# own server.xml here, without the AJP connector: the JSF UI is scanned on port 8080, only Signup through Apache.
wget --no-verbose --tries=5 --waitretry=10 https://raw.githubusercontent.com/phoenixctms/install-debian/master/tomcat/workers.properties -O /etc/tomcat10/workers.properties
chown root:tomcat /etc/tomcat10/workers.properties
chmod 640 /etc/tomcat10/workers.properties

# apache as the installer sets it up (the packages are installed already). The script ends with a reload, which
# fails on the runner, where apache is installed but not running; the restart below is the check.
TAG=master bash /ctsms/install/install_apache.sh || true
# only on 127.0.0.1: runners can have a proxy of their own on port 443 of another loopback address (127.0.0.2), and
# apache does not start on all addresses then
sed -r -i 's/^([[:space:]]*Listen )(80|443)$/\1127.0.0.1:\2/' /etc/apache2/ports.conf
grep -E '^[[:space:]]*Listen ' /etc/apache2/ports.conf
if ! systemctl restart apache2; then
  apache2ctl configtest || true
  journalctl -u apache2 --no-pager -n 40 || true
  ss -ltnp | grep -E ':(80|443) ' || true
  exit 1
fi
