#!/bin/bash
# Logs a user in, with the verification code if the page asks for one:
#   HB_PASSWORD=... login.sh <user> [<file with the TOTP secret (base32)>]
# The password comes from the environment, so it is in no file and no command line.
# Exit code 0: logged in; 5: the logon was refused; 4: a verification code is needed; others: see run.sh.
D="$(dirname "$0")"; . "$D/conf.sh"
set -o pipefail
shown() { grep -E '^=|^GUARD|^FAILED'; }
refused() { echo "not logged in as $1" >&2; exit 5; }
[ -n "$1" ] && [ -n "$HB_PASSWORD" ] && [ -n "$HB_BASEURL" ] || { echo "usage: HB_PASSWORD=... $0 <user> [<totp secret file>] (HB_BASEURL set)" >&2; exit 2; }
export HB_PASSWORD
mkdir -p "$HB_WORK/steps"
cat > "$HB_WORK/steps/_login1.txt" <<X
size 1400 900
cdp Network.clearBrowserCookies {}
nav $HB_BASEURL/login.jsf
click H.id('login_form:username')
type $1
click H.id('login_form:password')
type \${HB_PASSWORD}
click H.id('login_form:login_button')
wait 4500
aj
eval (H.vis(H.id('login_form:otp')) ? 'code asked, QR codes shown: ' + H.qa('#otpRegistrationInfo img').length : 'no code asked: ' + location.href + ' ' + H.msgs())
X
OUT=$("$D/run.sh" "$HB_WORK/steps/_login1.txt" 2>&1 | shown); RC=$?; echo "$OUT"
[ $RC = 0 ] || exit $RC
case "$OUT" in *"code asked,"*) ;; */login.jsf*) refused "$1";; *) exit 0;; esac
[ -f "$2" ] || { echo "the page asks for a verification code: give the TOTP secret file" >&2; exit 4; }
cat > "$HB_WORK/steps/_login2.txt" <<X
click H.id('login_form:otp')
type $("$D/totp.sh" "$2")
click H.qa('#login_form button').filter(H.vis)[0]
wait 5000
aj
eval location.href + ' ' + H.msgs()
X
OUT=$("$D/run.sh" "$HB_WORK/steps/_login2.txt" 2>&1 | shown); RC=$?; echo "$OUT"
[ $RC = 0 ] || exit $RC
case "$OUT" in */login.jsf*) refused "$1";; esac
