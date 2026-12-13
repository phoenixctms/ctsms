#!/bin/bash

# Only what the CI jobs and tests need, like the bulk-processor part of the docker image (phoenixctms/docker).
# Not needed here: Render diagrams (gnuplot, GraphViz, ImageMagick/ghostscript), the SQL Server
# connector (ODBC/FreeTDS) and memcached sessions for the Signup app.
bash "$(dirname "$0")/apt_install.sh" \
libarchive-zip-perl \
libconfig-any-perl \
libdata-dump-perl \
libdata-dumper-concise-perl \
libdata-uuid-perl \
libdata-validate-ip-perl \
libdate-calc-perl \
libdate-manip-perl \
libdatetime-format-iso8601-perl \
libdatetime-format-strptime-perl \
libdatetime-perl \
libdatetime-timezone-perl \
libdbd-csv-perl \
libdbd-mysql-perl \
libdbd-sqlite3-perl \
libdigest-md5-perl \
libemail-mime-attachment-stripper-perl \
libemail-mime-perl \
libgearman-client-perl \
libhtml-parser-perl \
libintl-perl \
libio-compress-perl \
libio-socket-ssl-perl \
libjson-xs-perl \
liblog-log4perl-perl \
libmail-imapclient-perl \
libmime-lite-perl \
libmime-tools-perl \
libnet-address-ip-local-perl \
libnet-smtp-ssl-perl \
libole-storage-lite-perl \
libphp-serialization-perl \
libexcel-writer-xlsx-perl \
libspreadsheet-parseexcel-perl \
libspreadsheet-parsexlsx-perl \
libstring-mkpasswd-perl \
libtext-csv-xs-perl \
libtie-ixhash-perl \
libtime-warp-perl \
liburi-find-perl \
libuuid-perl \
libwww-perl \
libxml-dumper-perl \
libxml-libxml-perl \
libyaml-libyaml-perl \
libyaml-tiny-perl \
libtemplate-perl \
libdancer-perl \
libdbd-pg-perl \
libredis-perl \
libjson-perl \
libplack-perl \
libsys-cpuaffinity-perl \
build-essential \
cpanminus || exit 1
cpanm --notest Dancer::Plugin::I18N
cpanm --notest DateTime::Format::Excel
# the branch or tag to install: first argument, master by default
wget --no-verbose --tries=5 --waitretry=10 --retry-on-http-error=429,500,502,503,504 --no-check-certificate --content-disposition "https://github.com/phoenixctms/bulk-processor/archive/${1:-master}.tar.gz" -O /ctsms/bulk-processor.tar.gz
tar -zxvf /ctsms/bulk-processor.tar.gz -C /ctsms/bulk_processor --strip-components 1
perl /ctsms/bulk_processor/CTSMS/BulkProcessor/Projects/WebApps/minify.pl --folder=/ctsms/bulk_processor/CTSMS/BulkProcessor/Projects/WebApps/Signup
chown ctsms:ctsms /ctsms/bulk_processor -R
chmod 755 /ctsms/bulk_processor -R
# the working folders of the bulk-processor projects (working_path of the config-default configs), outside /ctsms like install-debian:
mkdir -p /var/lib/ctsms/bulk_processor
chown ctsms:ctsms /var/lib/ctsms /var/lib/ctsms/bulk_processor
chmod 777 /var/lib/ctsms/bulk_processor
rm /ctsms/bulk-processor.tar.gz -f
wget --no-verbose --tries=5 --waitretry=10 --retry-on-http-error=429,500,502,503,504 https://raw.githubusercontent.com/phoenixctms/install-debian/master/ecrfdataexport.sh -O /ctsms/ecrfdataexport.sh
chown ctsms:ctsms /ctsms/ecrfdataexport.sh
chmod 755 /ctsms/ecrfdataexport.sh
wget --no-verbose --tries=5 --waitretry=10 --retry-on-http-error=429,500,502,503,504 https://raw.githubusercontent.com/phoenixctms/install-debian/master/ecrfdataimport.sh -O /ctsms/ecrfdataimport.sh
chown ctsms:ctsms /ctsms/ecrfdataimport.sh
chmod 755 /ctsms/ecrfdataimport.sh
wget --no-verbose --tries=5 --waitretry=10 --retry-on-http-error=429,500,502,503,504 https://raw.githubusercontent.com/phoenixctms/install-debian/master/inquirydataexport.sh -O /ctsms/inquirydataexport.sh
chown ctsms:ctsms /ctsms/inquirydataexport.sh
chmod 755 /ctsms/inquirydataexport.sh
