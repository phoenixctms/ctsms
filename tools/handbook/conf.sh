# Sourced by the scripts in this folder. Settings come from the environment or from the file named by
# HB_CONF (default: ./handbook.conf in the current directory), a shell file with lines like HB_WORK=...
# A setting of the environment is used in place of the one in the file.
#   HB_WORK     work folder outside every repository (step files, pictures, browser profile); required
#   HB_PORT     DevTools port of the browser (default 9533); use another port per session and per user
#   HB_MAP      "name=ip name=ip ...": host names the browser resolves to the test VM; every other name
#               is blocked, so the browser cannot reach the production server or anything else
#   HB_ALLOW    "name name ...": other hosts the browser may reach as they are, for pictures of a page that
#               loads something from them (e.g. the app store badges of the two-factor logon); never a
#               name of HB_MAP or of the production system
#   HB_BASEURL  address of the application as its users type it, e.g. https://phoenix.example.org
#   HB_GUARD    comma separated texts that must never be on a page (e.g. the production host name the
#               page footer shows); the run aborts when one is found
#   HB_JAVA     java (11 or later) for Cdp.java (default: java)
#   HB_EDGE     path of msedge.exe or chrome
if [ -f "${HB_CONF:-./handbook.conf}" ]; then
	declare -A ENV_SETTINGS
	for v in "${!HB_@}"; do ENV_SETTINGS[$v]=${!v}; done
	. "${HB_CONF:-./handbook.conf}"
	for v in "${!ENV_SETTINGS[@]}"; do printf -v "$v" '%s' "${ENV_SETTINGS[$v]}"; done
fi
: "${HB_WORK:?set HB_WORK (work folder) in the environment or in handbook.conf}"
HB_PORT=${HB_PORT:-9533}
HB_JAVA=${HB_JAVA:-java}
HB_EDGE=${HB_EDGE:-C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe}
# an entry without an address would become "MAP name name": the real server
for m in $HB_MAP; do
	case "$m" in
		*=*=*|=*|*=) m=;;
		*=*) [ "${m%%=*}" != "${m#*=}" ] || m=;;
		*) m=;;
	esac
	[ -n "$m" ] || { echo "HB_MAP: every entry has to be name=ip, e.g. HB_MAP=\"phoenix.example.org=10.0.0.5\"" >&2; exit 4; }
done
HB_WORK=$(cygpath -m "$HB_WORK" 2>/dev/null || echo "$HB_WORK")
HB_PROFILE="$HB_WORK/hb-edge-$HB_PORT"
# the profile folder as the command line of the browser names it, for a PowerShell '...' string: a browser
# belongs to this work folder only if its command line holds this path (the port number alone can be the
# browser of another session with another work folder)
HB_PROFILE_PS=$(cygpath -w "$HB_PROFILE" 2>/dev/null || echo "$HB_PROFILE"); HB_PROFILE_PS=${HB_PROFILE_PS//\'/\'\'}
export HB_GUARD HB_BASEURL HB_WORK
hb_rules() {
	# host-resolver-rules: the mapped names go to the VM, everything else is not resolved
	r=""; x=""
	for m in $HB_MAP; do r="${r}MAP ${m%%=*} ${m#*=}, "; x="$x, EXCLUDE ${m#*=}"; done
	# an EXCLUDE of a mapped name would cancel its MAP: the name would lead to the real server
	for a in $HB_ALLOW; do
		for m in $HB_MAP; do [ "$a" != "${m%%=*}" ] || { echo "HB_ALLOW must not name the mapped host $a" >&2; exit 4; }; done
		x="$x, EXCLUDE $a"
	done
	echo "${r}MAP * ~NOTFOUND$x, EXCLUDE localhost, EXCLUDE 127.0.0.1"
}
