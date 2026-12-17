#!/bin/bash
# Runs a step file in the browser started by edge.sh: run.sh <steps file>
# Refuses to run unless the process on the port is that browser: started with the profile of this work
# folder (a port taken by the browser of another session would get this session's clicks) and with the host
# mapping of HB_MAP (a browser without the mapping would send the clicks to the real (production) server).
# The run ends at the first step that fails, with an exit code other than 0.
. "$(dirname "$0")/conf.sh"
[ -f "$1" ] || { echo "usage: $0 <steps file>" >&2; exit 2; }
read -r FIRST _ <<< "$HB_MAP"; FIRST="MAP ${FIRST%%=*} ${FIRST#*=},"
G=$(powershell -NoProfile -Command "\$p = @(Get-NetTCPConnection -LocalPort $HB_PORT -ErrorAction SilentlyContinue | Where-Object { \$_.RemotePort -eq 0 } | Select-Object -ExpandProperty OwningProcess -Unique); if (\$p.Count -eq 0) { 'no browser on port $HB_PORT (edge.sh)' } else { \$bad = @(\$p | Where-Object { \$c = (Get-CimInstance Win32_Process -Filter \"ProcessId=\$_\").CommandLine; -not (\$c -and \$c.IndexOf('$HB_PROFILE_PS', [StringComparison]::OrdinalIgnoreCase) -ge 0 -and \$c -like '*host-resolver-rules=$FIRST*') }); if (\$bad.Count) { 'port $HB_PORT belongs to a process that is not the browser of this work folder ($HB_PROFILE_PS) with the host mapping: ' + (\$bad -join ',') } else { 'ok' } }" | tr -d '\r')
[ "$G" = ok ] || { echo "GUARD: $G"; exit 9; }
D=$(cd "$(dirname "$0")" && pwd); D=$(cygpath -m "$D" 2>/dev/null || echo "$D")
HB_LIB="$D/lib.js" "$HB_JAVA" "$D/Cdp.java" "$HB_PORT" "$1"
