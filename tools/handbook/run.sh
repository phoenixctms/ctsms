#!/bin/bash
# Runs a step file in the browser started by edge.sh: run.sh <steps file>
# Refuses to run unless the process on the port is that browser with the host mapping of HB_MAP: a port
# taken by a browser without the mapping would send the clicks to the real (production) server.
. "$(dirname "$0")/conf.sh"
[ -f "$1" ] || { echo "usage: $0 <steps file>" >&2; exit 2; }
FIRST="MAP ${HB_MAP%%=*} "
G=$(powershell -NoProfile -Command "\$p = @(Get-NetTCPConnection -LocalPort $HB_PORT -ErrorAction SilentlyContinue | Where-Object { \$_.OwningProcess -ne 0 } | Select-Object -ExpandProperty OwningProcess -Unique); if (\$p.Count -eq 0) { 'no browser on port $HB_PORT (edge.sh)' } else { \$bad = @(\$p | Where-Object { \$c = (Get-CimInstance Win32_Process -Filter \"ProcessId=\$_\").CommandLine; -not (\$c -like '*hb-edge-$HB_PORT*host-resolver-rules=$FIRST*') }); if (\$bad.Count) { 'port $HB_PORT belongs to a process without the host mapping: ' + (\$bad -join ',') } else { 'ok' } }" | tr -d '\r')
[ "$G" = ok ] || { echo "GUARD: $G"; exit 9; }
D=$(cd "$(dirname "$0")" && pwd); D=$(cygpath -m "$D" 2>/dev/null || echo "$D")
HB_LIB="$D/lib.js" "$HB_JAVA" "$D/Cdp.java" "$HB_PORT" "$1"
