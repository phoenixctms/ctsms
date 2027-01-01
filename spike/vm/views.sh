#!/bin/bash
# SPIKE: only the views and resources, into the running application
cd "$(dirname "$0")/.." || exit 1
python3 port_views.py ../web/src/main/webapp target/ported-webapp > target/port_views.log && rm target/ported-webapp/WEB-INF/web.xml && cp -r target/ported-webapp/. src/main/webapp/. target/pfspike/
