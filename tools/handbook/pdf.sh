#!/bin/bash
# Prints a handbook page to PDF with the headless browser: pdf.sh <folder with index.html> <file.pdf> [<language>]
# <language>: for a page that holds several languages (config-medunigraz handbooks/build.py), e.g. de
. "$(dirname "$0")/conf.sh"
[ -f "$1/index.html" ] && [ -n "$2" ] || { echo "usage: $0 <handbook folder> <file.pdf> [<language>]" >&2; exit 2; }
IN=$(cygpath -m "$(cd "$1" && pwd)" 2>/dev/null || (cd "$1" && pwd)); OUT=$(cygpath -w "$2" 2>/dev/null || echo "$2")
"$HB_EDGE" --headless=new --disable-gpu "--user-data-dir=$(cygpath -w "$HB_WORK/hb-edge-pdf" 2>/dev/null || echo "$HB_WORK/hb-edge-pdf")" --no-pdf-header-footer "--print-to-pdf=$OUT" "file:///$IN/index.html${3:+?lang=$3}" >/dev/null 2>&1
ls -la "$2"
