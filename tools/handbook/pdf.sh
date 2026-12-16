#!/bin/bash
# Prints a handbook page to PDF with the headless browser: pdf.sh <folder with index.html> <file.pdf> [<language>]
# <language>: for a page that holds several languages (config-medunigraz handbooks/build.py), e.g. de
. "$(dirname "$0")/conf.sh"
[ -f "$1/index.html" ] && [ -n "$2" ] || { echo "usage: $0 <handbook folder> <file.pdf> [<language>]" >&2; exit 2; }
IN=$(cygpath -m "$(cd "$1" && pwd)" 2>/dev/null || (cd "$1" && pwd)); 
# the browser has another current directory: a relative name would lead into its program folder
OUT=$(cygpath -wa "$2" 2>/dev/null || realpath -m "$2")
rm -f "$2"
[ ! -e "$2" ] || { echo "$2 can not be replaced (open in a viewer?)" >&2; exit 3; }
"$HB_EDGE" --headless=new --disable-gpu "--user-data-dir=$(cygpath -w "$HB_WORK/hb-edge-pdf" 2>/dev/null || echo "$HB_WORK/hb-edge-pdf")" --no-pdf-header-footer "--print-to-pdf=$OUT" "file:///$IN/index.html${3:+?lang=$3}" >/dev/null 2>&1
[ -s "$2" ] || { echo "the browser wrote no $2" >&2; exit 5; }
ls -la "$2"
