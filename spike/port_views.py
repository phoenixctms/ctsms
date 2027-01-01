"""SPIKE: copies the webapp of the web module to <out> and moves the views to jakarta and PrimeFaces 17, every rule counted.
usage: port_views.py <web/src/main/webapp> <out> """
import re, sys, pathlib, collections, shutil
src, out = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
count = collections.Counter(); files = collections.defaultdict(set); cur = None
def sub(name, pat, rep, s, flags=re.M | re.S):
    s, k = re.subn(pat, rep, s, flags=flags)
    if k: count[name] += k; files[name].add(cur)
    return s
ICONS = {'close': 'times', 'extlink': 'external-link', 'refresh': 'refresh', 'plusthick': 'plus', 'plus': 'plus', 'disk': 'save', 'trash': 'trash', 'search': 'search',
 'wrench': 'wrench', 'xls': 'file-excel', 'pdf': 'file-pdf', 'arrowreturn-1-n': 'undo', 'triangle-1-w': 'caret-left', 'triangle-1-e': 'caret-right', 'person': 'user',
 'arrowreturnthick-1-w': 'undo', 'gear': 'cog', 'check': 'check', 'cart': 'shopping-cart', 'arrowthickstop-1-s': 'download', 'pencil': 'pencil',
 'squaresmall-plus': 'plus-circle', 'squaresmall-minus': 'minus-circle', 'signature': 'verified', 'arrowrefresh-1-e': 'sync', 'link': 'link', 'copy': 'copy',
 'cancel': 'ban', 'arrowstop-1-e': 'step-forward', 'star': 'star', 'minusthick': 'minus', 'help': 'question', 'flag': 'flag', 'circle-check': 'check-circle',
 'video': 'video', 'unlocked': 'lock-open', 'team': 'users', 'suitcase': 'briefcase', 'scissors': 'clipboard', 'print': 'print', 'play': 'play', 'arrowthick-1-n': 'arrow-up',
 'arrowreturnthick-1-e': 'directions', 'arrow-2-e-w': 'arrows-h', 'stop': 'stop', 'squaresmall-close': 'times-circle', 'seek-prev': 'angle-left', 'seek-next': 'angle-right',
 'seek-first': 'angle-double-left', 'seek-end': 'angle-double-right', 'pin-s': 'thumbtack', 'pause': 'pause', 'mail-closed': 'envelope', 'image': 'image', 'document': 'file',
 'clock': 'clock', 'circlesmall-close': 'times-circle', 'arrowthick-1-w': 'arrow-left', 'arrowthick-1-s': 'arrow-down'}
ATTRS = r'((?:\s+[\w:.-]+\s*=\s*(?:"[^"]*"|\'[^\']*\'))*\s*)'
def attrs(s): return dict((m[0], m[1]) for m in re.findall(r'([\w:.-]+)\s*=\s*("[^"]*"|\'[^\']*\')', s))
def text(d): return ''.join(' %s=%s' % x for x in d.items())
def icon(m): return 'pi pi-' + ICONS.get(m[1], 'circle')
def data_view(s):
    for old, item in (('dataList', 'dataViewListItem'), ('dataGrid', 'dataViewGridItem')):
        while True: # innermost first
            m = re.search(r'<p:%s\b%s>((?:(?!<p:%s\b).)*?)</p:%s>' % (old, ATTRS, old, old), s, re.S)
            if not m: break
            a = attrs(m[1]); a.pop('type', None); a.pop('itemType', None); cols = a.pop('columns', '"1"')
            a['layout'] = '"list"' if old == 'dataList' else '"grid"'
            facets = ''.join(re.findall(r'<f:facet name="(?:header|footer)">.*?</f:facet>', m[2], re.S)) if old == 'dataList' else ''
            body = re.sub(r'<f:facet name="(?:header|footer)">.*?</f:facet>', '', m[2], flags=re.S) if old == 'dataList' else m[2]
            if old == 'dataList': # a definition list renders the facet description, and columns as plain content
                body = re.sub(r'<f:facet name="description">(.*?)</f:facet>', r'\1', body, flags=re.S)
                body = re.sub(r'<p:column\b(?:\s+style="([^"]*)")?\s*>', lambda k: '<h:panelGroup style="%s">' % (k[1] or ''), body).replace('</p:column>', '</h:panelGroup>')
            s = s[:m.start()] + '<p:dataView%s>%s<p:%s%s>%s</p:%s></p:dataView>' % (text(a), facets, item, '' if old == 'dataList' else ' columns=' + cols, body, item) + s[m.end():]
            count['p:%s -> p:dataView' % old] += 1; files['p:%s -> p:dataView' % old].add(cur)
    return s
def filters(s):
    def col(m):
        a = attrs(m[1]); o = a.pop('filterOptions')
        count['p:column filterOptions -> filter facet'] += 1; files['p:column filterOptions -> filter facet'].add(cur)
        return '<p:column%s>\n<f:facet name="filter"><p:selectOneMenu onchange="ctsmsFilter(this)"><f:selectItems value=%s /></p:selectOneMenu></f:facet>' % (text(a), o)
    return re.sub(r'<p:column\b((?=[^>]*filterOptions)%s)>' % ATTRS[1:-1], col, s, flags=re.S)
def retag(name, tag, fn, s):
    def r(m):
        a = attrs(m[1]); k = fn(a)
        if k: count[name] += 1; files[name].add(cur); return '<p:%s%s%s' % (k if isinstance(k, str) else tag, text(a), m[2])
        return m[0]
    return re.sub(r'<p:%s\b%s(/?>)' % (tag, ATTRS), r, s, flags=re.S)
def drop(*names):
    def f(a): return bool([a.pop(n) for n in names if n in a])
    return f
def calendar(a):
    for n in ('navigator',): a.pop(n, None)
    if re.search('(?i)datetime|timestamp', a.get('pattern', '') + a.get('styleClass', '')): a['showTime'] = '"true"'
    a['monthNavigator'] = '"true"'; a['yearNavigator'] = '"true"'; a['showIcon'] = '"true"'
    return 'datePicker'
def view(s):
    s = sub('namespace: faces', r'http://java\.sun\.com/jsf/(facelets|core|html|composite)', r'jakarta.faces.\1', s)
    s = sub('namespace: jstl', r'http://java\.sun\.com/jsp/jstl/(core|functions)', r'jakarta.tags.\1', s)
    s = sub('javax in EL or attributes', r'\bjavax\.faces\.', 'jakarta.faces.', s)
    s = sub('p:separator -> p:divider', r'<(/?)p:separator\b', r'<\1p:divider', s)
    s = re.sub(r'</p:calendar>', '</p:datePicker>', s)
    s = retag('p:calendar -> p:datePicker', 'calendar', calendar, s)
    s = data_view(s); s = filters(s)
    s = retag('p:dataTable sortOrder (on the column now)', 'dataTable', drop('sortOrder'), s)
    s = retag('p:autoComplete global/onstart dropped', 'autoComplete', drop('global', 'onstart'), s)
    s = retag('p:tree expanded dropped', 'tree', drop('expanded'), s)
    def app(a):
        if 'appendToBody' in a: a.pop('appendToBody'); a['appendTo'] = '"@(body)"'; return True
    s = retag('p:confirmDialog appendToBody -> appendTo', 'confirmDialog', app, s)
    def up(a):
        if 'fileUploadListener' in a: a['listener'] = a.pop('fileUploadListener'); [a.pop(n, None) for n in ('sizeLimit', 'allowTypes')]; return True
    s = retag('p:fileUpload listener, limits to p:validateFile', 'fileUpload', up, s)
    for t in ('password', 'rating', 'inputTextarea', 'inputMask', 'selectOneMenu'):
        s = retag('small attributes dropped', t, drop(*{'password': ('minLength', 'maxLength'), 'rating': ('label',), 'inputTextarea': ('autocomplete',), 'inputMask': ('placeHolder',), 'selectOneMenu': ('layout',)}[t]), s)
    s = re.sub(r'<p:(lineChart|donutChart)\b', r'<p:outputPanel', s); s = re.sub(r'</p:(lineChart|donutChart)>', '</p:outputPanel>', s)
    s = re.sub(r'<ctsms:(photoCam|captcha|schedule)\b', r'<p:outputPanel', s); s = re.sub(r'</ctsms:(photoCam|captcha|schedule)>', '</p:outputPanel>', s) # not ported
    s = sub('p:editor -> p:textEditor', r'<(/?)p:editor\b', r'<\1p:textEditor', s); s = s.replace('<p:textEditor ', '<p:textEditor secure="false" ')
    s = sub('pe:timeline -> p:timeline', r'<(/?)pe:timeline\b', r'<\1p:timeline', s)
    s = sub('pe:javascript -> p:callback', r'<(/?)pe:javascript\b', r'<\1p:callback', s)
    s = sub('pe:timePicker -> p:datePicker timeOnly', r'<pe:timePicker\b', '<p:datePicker timeOnly="true"', s); s = s.replace('</pe:timePicker>', '</p:datePicker>')
    s = sub('p:ajax timeSelect is gone (dateSelect)', r'<p:ajax\b[^>]*event="timeSelect"[^>]*?/>', '', s)
    s = re.sub(r'#\{[^}]*\}', lambda m: sub('EL: property named like a java keyword', r"(?<=[\w)])\.(abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|final|finally|float|for|goto|if|implements|import|int|interface|long|native|new|package|private|protected|public|return|short|static|super|switch|synchronized|this|throw|throws|transient|try|void|volatile|while)\b(?!\()", r"['\1']", m[0]), s)
    s = sub('p:tabView onTabShow index', r'index\.index\(\)', 'index', s)
    s = sub('jQuery UI icon -> PrimeIcons', r'(?:ui-icon )?ui-icon-([a-z0-9-]+)', icon, s)
    s = sub('style classes ui-* -> p-*', r'(?<=[\s"\'])ui-(?!icon)(?=[a-z])', 'p-', s); s = re.sub(r'\bp-widget\b', 'p-component', s); s = s.replace('p-widget-', 'p-component-')
    return s
def css(s):
    s = sub('css: .ui-* -> .p-*', r'\.ui-(?!icon)', '.p-', s); return s.replace('.p-widget', '.p-component')
def js(s): return sub('js: ui-* -> p-*', r'(?<=[\s"\'.])ui-(?!icon)(?=[a-z])', 'p-', s).replace('p-widget', 'p-component')
if out.exists(): shutil.rmtree(out)
n = 0
for f in sorted(src.rglob('*')):
    if not f.is_file(): continue
    rel = f.relative_to(src).as_posix(); cur = rel
    t = out / rel
    if rel.startswith(('resources/primefaces', 'WEB-INF/web.xml', 'WEB-INF/faces-config.xml')) or rel.endswith('primefacesOverrides.js'): continue
    t.parent.mkdir(parents=True, exist_ok=True)
    if f.suffix == '.xhtml':
        t.write_text(view(f.read_text(encoding='utf-8')), encoding='utf-8'); n += 1
    elif f.suffix in ('.css', '.js') and '.min.' not in f.name:
        s = f.read_text(encoding='utf-8', errors='replace'); s = css(s) if f.suffix == '.css' else js(s)
        t.write_text(s, encoding='utf-8'); t.with_name(f.stem + '.min' + f.suffix).write_text(s, encoding='utf-8')
    elif rel == 'WEB-INF/ctsms-taglib.xml':
        t.write_text(f.read_text(encoding='utf-8').replace('http://java.sun.com/xml/ns/javaee"', 'https://jakarta.ee/xml/ns/jakartaee"').replace('http://java.sun.com/xml/ns/javaee ', 'https://jakarta.ee/xml/ns/jakartaee ')
            .replace('http://java.sun.com/xml/ns/javaee/web-facelettaglibrary_2_0.xsd', 'https://jakarta.ee/xml/ns/jakartaee/web-facelettaglibrary_4_0.xsd').replace('version="2.0"', 'version="4.0"').replace('javax.', 'jakarta.'), encoding='utf-8')
    else: shutil.copyfile(f, t)
# the base template: compat script in place of the overrides, no old editor and jquery resources
b = out / 'META-INF/templates/baseTemplate.xhtml'; s = b.read_text(encoding='utf-8')
s = re.sub(r'<h:output(Stylesheet|Script) library="primefaces" name="editor/[^>]*/>', '', s)
s = re.sub(r'<h:outputStylesheet name="fullcalendar\.min\.css"[^>]*/>', '', s)
s = s.replace('name="primefacesOverrides.min.js"', 'name="spikeCompat.js"').replace('name="jquery/jquery.js"\n\t\t\ttarget="head" />', 'name="jquery/jquery.js" target="head" /><h:outputScript library="primefaces" name="core.js" target="head" /><h:outputScript library="primefaces" name="components.js" target="head" />').replace('<html ', '<html data-p-density="#{sessionScope.spikeDensity eq \'dense\' ? \'compact\' : sessionScope.spikeDensity}" class="spike-#{sessionScope.spikeDensity}" style="color-scheme: #{sessionScope.spikeScheme}" ', 1)
s = s.replace('<h:outputStylesheet name="default.min.css"', '<link rel="stylesheet" href="#{request.contextPath}/webjars/primeicons/7.0.0/primeicons.css" />\n<h:outputStylesheet name="default.min.css" rendered="#{sessionScope.spikeCss ne \'none\'}"', 1)
s = s.replace('<h:outputStylesheet name="colors.min.css"', '<h:outputStylesheet name="spike.css" library="css" target="head" />\n<h:outputStylesheet name="colors.min.css"', 1)
b.write_text(s, encoding='utf-8')
print(n, 'views')
for k, v in count.most_common(): print('%6d in %4d files  %s' % (v, len(files[k]), k))
t = out / 'WEB-INF/ctsms-taglib.xml'
t.write_text(re.sub(r'<tag>\s*<tag-name>(?:photoCam|captcha|schedule)</tag-name>.*?</tag>', '', t.read_text(encoding='utf-8'), flags=re.S), encoding='utf-8')
# web.xml and faces-config.xml
w = (src / 'WEB-INF/web.xml').read_text(encoding='utf-8')
w = w.replace('http://xmlns.jcp.org/xml/ns/javaee"', 'https://jakarta.ee/xml/ns/jakartaee"').replace('http://xmlns.jcp.org/xml/ns/javaee \n', 'https://jakarta.ee/xml/ns/jakartaee \n').replace('http://xmlns.jcp.org/xml/ns/javaee/web-app_3_1.xsd', 'https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd').replace('version="3.1"', 'version="6.0"')
w = re.sub(r'\bjavax\.(faces|ws)\b', r'jakarta.\1', w)
w = re.sub(r'<filter>\s*<filter-name>PrimeFaces FileUpload Filter.*?</filter>\s*<filter-mapping>\s*<filter-name>PrimeFaces FileUpload Filter.*?</filter-mapping>', '', w, flags=re.S)
w = w.replace('<load-on-startup>11</load-on-startup>', '<load-on-startup>11</load-on-startup>\n\t\t<multipart-config><file-size-threshold>2097152</file-size-threshold></multipart-config>')
w = re.sub(r'<context-param>\s*<!--[^>]*?-->\s*<param-name>com\.sun\.faces\.expressionFactory.*?</context-param>', '', w, flags=re.S)
w = w.replace('#{sessionScopeBean.theme}', "#{empty sessionScope.spikeTheme ? 'aura' : sessionScope.spikeTheme}").replace('<path>/</path>', '<path>/pfspike</path>')
w = w.replace('<param-value>Production</param-value>', '<param-value>${spike.stage}</param-value>') if False else w
w = w.replace('<session-config>', '<context-param><param-name>jakarta.faces.FACELETS_REFRESH_PERIOD</param-name><param-value>1</param-value></context-param>\n\t<session-config>', 1)
# weld before every other listener of ours but the logging
w = w.replace('<listener>\n\t\t<listener-class>org.phoenixctms.ctsms.web.LogoutListener', '<listener>\n\t\t<listener-class>org.jboss.weld.environment.servlet.Listener</listener-class>\n\t</listener>\n\t<listener>\n\t\t<listener-class>org.phoenixctms.ctsms.web.LogoutListener')
w = w.replace('<description>Clinical Trial Site Management System</description>', '<description>SPIKE PrimeFaces 17</description>\n\t<filter><filter-name>SpikeFilter</filter-name><filter-class>org.phoenixctms.spike.SpikeFilter</filter-class></filter>\n\t<filter-mapping><filter-name>SpikeFilter</filter-name><url-pattern>*.jsf</url-pattern></filter-mapping>')
(out / 'WEB-INF/web.xml').write_text(w, encoding='utf-8')
c = (src / 'WEB-INF/faces-config.xml').read_text(encoding='utf-8')
c = c.replace('http://java.sun.com/xml/ns/javaee/web-facesconfig_2_1.xsd', 'https://jakarta.ee/xml/ns/jakartaee/web-facesconfig_4_0.xsd').replace('http://java.sun.com/xml/ns/javaee', 'https://jakarta.ee/xml/ns/jakartaee').replace('version="2.1"', 'version="4.0"').replace('javax.faces', 'jakarta.faces')
c = re.sub(r'<render-kit>\s*<renderer>(?:(?!</render-kit>).)*?(?:datatable\.DataTableRenderer|DataGridRenderer|ScheduleRenderer|PhotoCamRenderer)(?:(?!</render-kit>).)*?</render-kit>', '', c, flags=re.S)
c = re.sub(r'<component>\s*<component-type>ctsms\.PhotoCam.*?</component>', '', c, flags=re.S)
c = c.replace('<resource-handler>', '<system-event-listener><system-event-listener-class>org.phoenixctms.spike.EagerBeans</system-event-listener-class><system-event-class>jakarta.faces.event.PostConstructApplicationEvent</system-event-class></system-event-listener>\n\t\t<resource-handler>')
(out / 'WEB-INF/faces-config.xml').write_text(c, encoding='utf-8')
(out / 'WEB-INF/beans.xml').write_text('<beans xmlns="https://jakarta.ee/xml/ns/jakartaee" bean-discovery-mode="all" version="4.0"/>\n', encoding='utf-8')
