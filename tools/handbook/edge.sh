#!/bin/bash
# Starts the headless browser for run.sh, detached (it stays until stopped): edge.sh        stop: edge.sh stop
# The browser resolves the names in HB_MAP to the test VM and nothing else, see conf.sh.
. "$(dirname "$0")/conf.sh"
[ -n "$HB_MAP" ] || { echo "set HB_MAP, e.g. HB_MAP=\"phoenix.example.org=10.0.0.5\"" >&2; exit 2; }
if [ "$1" = stop ]; then
	powershell -NoProfile -Command "Get-CimInstance Win32_Process -Filter \"Name='msedge.exe'\" | Where-Object { \$_.CommandLine -and \$_.CommandLine.IndexOf('$HB_PROFILE_PS', [StringComparison]::OrdinalIgnoreCase) -ge 0 -and \$_.CommandLine -notlike '*--type=*' } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force; 'stopped ' + \$_.ProcessId }"
	exit 0
fi
BUSY=$(powershell -NoProfile -Command "@(Get-NetTCPConnection -LocalPort $HB_PORT -ErrorAction SilentlyContinue).Count" | tr -d '\r')
[ "$BUSY" = 0 ] || { echo "port $HB_PORT is in use (another session?): choose another HB_PORT; run.sh refuses a browser of another work folder" >&2; exit 3; }
RULES=$(hb_rules) || exit 4
mkdir -p "$HB_WORK"
PROFILE=$(cygpath -w "$HB_PROFILE" 2>/dev/null || echo "$HB_PROFILE")
powershell -NoProfile -Command "Start-Process -FilePath '$HB_EDGE' -ArgumentList @('--headless=new','--remote-debugging-port=$HB_PORT','\"--user-data-dir=$PROFILE\"','--ignore-certificate-errors','--no-first-run','--disable-popup-blocking','--window-size=1400,900','--lang=en-US','--accept-lang=en-US,en','\"--host-resolver-rules=$RULES\"','about:blank')"
sleep 4
curl -s -m 5 "http://127.0.0.1:$HB_PORT/json/version" | head -3
