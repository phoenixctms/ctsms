"""SPIKE: copies the java source of the web module to <out> and moves it to jakarta / CDI / the given PrimeFaces.
usage: port.py <web/src/main/java> <out> [cdi view scope annotation] [package of the session and application scope]   (only text replacement, every rule is counted)"""
import re, sys, pathlib, collections, shutil
src, out = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
view_scope = sys.argv[3] if len(sys.argv) > 3 else 'org.phoenixctms.spike.scope.ViewScoped'
other = sys.argv[4] if len(sys.argv) > 4 else 'org.phoenixctms.spike.scope'
count = collections.Counter(); files = collections.defaultdict(set)
# rule name, pattern, replacement
JAKARTA = [
    ('bean: ManagedBean import', r'import javax\.faces\.bean\.ManagedBean;', 'import jakarta.inject.Named;'),
    ('bean: ViewScoped import', r'import javax\.faces\.bean\.ViewScoped;', 'import %s;' % view_scope),
    ('bean: other scope import', r'import javax\.faces\.bean\.(Session|Application)Scoped;', r'import %s.\1Scoped;' % other),
    ('bean: request scope import', r'import javax\.faces\.bean\.RequestScoped;', 'import jakarta.enterprise.context.RequestScoped;'),
    ('bean: @ManagedBean', r'@ManagedBean(\(eager = true\))?', '@Named'),
    ('namespace', r'\bjavax\.(faces|servlet|ws\.rs|el|inject|activation|xml\.bind|validation)\b', r'jakarta.\1'),
    ('namespace annotation', r'\bjavax\.annotation\.(PostConstruct|PreDestroy|Priority)\b', r'jakarta.annotation.\1'),
]
RULES = list(JAKARTA)
exec((pathlib.Path(__file__).parent / 'port_rules.py').read_text(encoding='utf-8'))
import os
if os.environ.get('SPIKE_ONLY_JAKARTA'): RULES, EXCLUDE, PER_FILE = list(JAKARTA), [], {} # to count what a PrimeFaces version costs
if out.exists(): shutil.rmtree(out)
n = 0
for f in sorted(src.rglob('*.java')):
    rel = f.relative_to(src).as_posix()
    if any(re.search(x, rel) for x in EXCLUDE): continue
    s = f.read_text(encoding='utf-8')
    for name, pat, rep in RULES + PER_FILE.get(f.name, []):
        s, k = re.subn(pat, rep, s, flags=re.M)
        if k: count[name] += k; files[name].add(rel)
    t = out / rel; t.parent.mkdir(parents=True, exist_ok=True); t.write_text(s, encoding='utf-8'); n += 1
print(n, 'files')
for k, v in count.most_common(): print('%6d in %4d files  %s' % (v, len(files[k]), k))
