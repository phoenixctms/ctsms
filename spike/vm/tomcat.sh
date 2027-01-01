#!/bin/bash
# SPIKE: an own instance (CATALINA_BASE) of Debian's tomcat10 on 127.0.0.1:18080, so the ROOT application is not touched.
# run as root: vm/tomcat.sh start|stop ; the war directory is target/pfspike
S="$(cd "$(dirname "$0")/.." && pwd)"; B=/home/phoenix/pfspike-tomcat
export CATALINA_HOME=/usr/share/tomcat10 CATALINA_BASE=$B CATALINA_PID=$B/temp/pid CATALINA_TMPDIR=$B/temp
export CTSMS_PROPERTIES=/ctsms/properties CTSMS_JAVA=/ctsms/java CTSMS_SECRETS=/ctsms/secrets
export JAVA_OPTS="-server -Djava.awt.headless=true --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED --add-opens=java.sql/java.sql=ALL-UNNAMED -Xms512m -Xmx2048m -Xss1m $SPIKE_OPTS"
if [ "$1" = stop ]; then runuser -u tomcat -- /usr/share/tomcat10/bin/catalina.sh stop 20 -force; exit; fi
mkdir -p $B/{conf,logs,temp,webapps,work,conf/Catalina/localhost}
cp /etc/tomcat10/web.xml /etc/tomcat10/context.xml $B/conf/
cat > $B/conf/server.xml <<X
<Server port="-1"><Service name="Catalina"><Connector port="18080" address="127.0.0.1" protocol="HTTP/1.1" maxPostSize="-1" /><Engine name="Catalina" defaultHost="localhost"><Host name="localhost" appBase="webapps" autoDeploy="false" deployOnStartup="true" /></Engine></Service></Server>
X
echo "<Context docBase=\"$S/target/pfspike\"><Resources cacheMaxSize=\"200000\" /><CookieProcessor sameSiteCookies=\"lax\" /></Context>" > $B/conf/Catalina/localhost/pfspike.xml
rm -rf $B/work/* $B/logs/*; chown -R tomcat:phoenix $B; chmod -R g+rX $B
runuser -u tomcat -- /usr/share/tomcat10/bin/catalina.sh start
