"""The rules for the java source of the web module."""
import re

from rules_views import icon

SCOPES = 'org.phoenixctms.ctsms.web.scope'

# what the rule changes, pattern, replacement
RULES = [
    ('java: @ManagedBean -> @Named, same default names', r'^import javax\.faces\.bean\.ManagedBean;', 'import jakarta.inject.Named;'),
    ('java: eager = true dropped, CHECK: an application bean has to be added to EagerBeans', r'^@ManagedBean\(eager = true\)', '@Named'),
    ('java: @ManagedBean -> @Named, same default names', r'^@ManagedBean\b', '@Named'),
    ('java: JSF bean scopes -> own CDI scopes', r'^import javax\.faces\.bean\.(View|Session|Application|Request)Scoped;',
        r'import %s.\1Scoped;' % SCOPES),
    ('java: javax.* -> jakarta.*',
        r'\bjavax\.(faces|servlet|ws\.rs|el|inject|activation|xml\.bind|validation)\b', r'jakarta.\1'),
    ('java: javax.* -> jakarta.*', r'\bjavax\.annotation\.(PostConstruct|PreDestroy|Priority)\b', r'jakarta.annotation.\1'),
    ('java: RequestContext -> PrimeFaces', r'^import org\.primefaces\.context\.RequestContext;', 'import org.primefaces.PrimeFaces;'),
    ('java: RequestContext -> PrimeFaces', r'\bRequestContext\.getCurrentInstance\(\)', 'PrimeFaces.current()'),
    ('java: RequestContext -> PrimeFaces', r'(?<![\w.])RequestContext\b(?= \w+)', 'PrimeFaces'),
    ('java: RequestContext -> PrimeFaces', r'(?<=\brequestContext)\.(addCallbackParam|update)\(', r'.ajax().\1('),
    ('java: RequestContext -> PrimeFaces', r'(?<=\brequestContext)\.execute\(', '.executeScript('),
    ('java: RequestContext -> PrimeFaces', r'(?<=PrimeFaces\.current\(\))\.(addCallbackParam|update)\(', r'.ajax().\1('),
    ('java: RequestContext -> PrimeFaces', r'(?<=PrimeFaces\.current\(\))\.execute\(', '.executeScript('),
    ('java: uploaded file, package and getters', r'\borg\.primefaces\.model\.UploadedFile\b', 'org.primefaces.model.file.UploadedFile'),
    ('java: uploaded file, package and getters', r'(?<=ploadedFile)\.getContents\(\)', '.getContent()'),
    ('java: uploaded file, package and getters', r'(?<=ploadedFile)\.getInputstream\(\)', '.getInputStream()'),
    ('java: uploaded file, package and getters', r'\.getFile\(\)\.getContents\(\)', '.getFile().getContent()'),
    ('java: uploaded file, package and getters', r'\.getFile\(\)\.getInputstream\(\)', '.getFile().getInputStream()'),
    ('java: org.primefaces.json -> shaded.json', r'\borg\.primefaces\.json\.', 'org.primefaces.shaded.json.'),
    ('java: DateSelectEvent -> SelectEvent', r'^import org\.primefaces\.event\.DateSelectEvent;', 'import org.primefaces.event.SelectEvent;'),
    ('java: DateSelectEvent -> SelectEvent', r'\bDateSelectEvent\b', 'SelectEvent'),
    ('java: menu model package', r'^import org\.primefaces\.model\.(DefaultMenuModel|MenuModel);', r'import org.primefaces.model.menu.\1;'),
    ('java: menu model, item instead of component', r'^import org\.primefaces\.component\.menuitem\.MenuItem;',
        'import org.primefaces.model.menu.DefaultMenuItem;'),
    ('java: menu model, item instead of component', r'^import org\.primefaces\.component\.submenu\.Submenu;',
        'import org.primefaces.model.menu.DefaultSubMenu;'),
    ('java: jQuery UI icon -> PrimeIcons', r'\bui-icon ui-icon-([a-z0-9-]+)', icon),
    ('java: names of the widgets without widgetVar', r'"widget_"', '"pf_"'),
    ('java: schedule events', r'\borg\.primefaces\.event\.ScheduleEntry(Move|Resize)Event\b', r'org.primefaces.event.schedule.ScheduleEntry\1Event'),
    ('java: schedule events', r'\borg\.primefaces\.event\.ScheduleEntrySelectEvent\b', 'org.primefaces.event.SelectEvent'),
    ('java: schedule events', r'\bScheduleEntrySelectEvent\b', 'SelectEvent'),
    ('java: schedule events', r'\bselectEvent\.getScheduleEvent\(\)', '(ScheduleEvent) selectEvent.getObject()'),
    ('java: schedule events', r'\bselectEvent\.getDate\(\)', 'DateUtil.fromScheduleDate((java.time.LocalDateTime) selectEvent.getObject())'),
    ('java: schedule events', r'\bresizeEvent\.get(Day|Minute)Delta\(\)', r'resizeEvent.get\1DeltaEnd()'),
    ('java: schedule event dates, LocalDateTime in the base class', r'^\t@Override\n\tpublic Date get(Start|End)Date\(\)',
        lambda m: '\t@Override\n\tprotected Date get%s()' % {'Start': 'Start', 'End': 'Stop'}[m[1]]),
    ('java: resource handler package', r'\borg\.primefaces\.application\.PrimeResourceHandler\b', 'org.primefaces.application.resource.PrimeResourceHandler'),
    ('java: chart model -> own model for Chart.js', r'\borg\.primefaces\.model\.chart\.', 'org.phoenixctms.ctsms.web.model.chart.'),
    ('java: chart model -> own model for Chart.js', r'\borg\.phoenixctms\.ctsms\.web\.model\.CartesianChartModel\b', 'org.phoenixctms.ctsms.web.model.chart.CartesianChartModel'),
    ('java: timeline moved from the extensions', r'\borg\.primefaces\.extensions\.(model|event)\.timeline\.', r'org.primefaces.\1.timeline.'),
]

# only in files that use the menu model
MENU_RULES = [
    ('java: menu model, item instead of component', r'(?<![\w.])MenuItem\b', 'DefaultMenuItem'),
    ('java: menu model, item instead of component', r'(?<![\w.])Submenu\b', 'DefaultSubMenu'),
    ('java: menu model, item instead of component', r'(?<=\w)\.getChildren\(\)(?=\.add\(\w*MenuItem\)|\.add\(\w*Menu\))', '.getElements()'),
    ('java: menu model, item instead of component', r'\.add(?:MenuItem|Submenu)\((?=\w+\);)', '.getElements().add('),
    ('java: menu model, item instead of component', r'\.getChildren\(\)(?=\.add\(get\w+MenuItem\(\)\))', '.getElements()'),
    ('java: menu model, item instead of component', r'\.getContents\(\)', '.getElements()'),
    ('java: menu model, item instead of component', r'\.addActionListener\(WebUtil\.createActionListenerMethodBinding\((.*?)\)\);', r'.setCommand(\1);'),
]

# only in files with annotations of Swagger 1.6. What else is used of them has to be changed by hand
SWAGGER_ANNOTATIONS = 'io.swagger.v3.oas.annotations'
SWAGGER_RULES = [
    ('java: Swagger 1.6 annotations -> Swagger 2', r'^@Api\(value\s*=\s*"\w+", hidden = true\)', '@Hidden'),
    ('java: Swagger 1.6 annotations -> Swagger 2', r'^@Api\(value\s*=\s*("\w+")\)', r'@Tag(name = \1)'),
    ('java: Swagger 1.6 annotations -> Swagger 2', r'@ApiOperation\(value = "\w+", hidden = true\)', '@Operation(hidden = true)'),
    ('java: Swagger 1.6 annotations -> Swagger 2', r'^import io\.swagger\.annotations\.ApiOperation;', 'import %s.Operation;' % SWAGGER_ANNOTATIONS),
]


def arguments(text, start):
    """ the arguments of the call whose opening bracket is at start, and the position behind its closing bracket """
    found, depth, begin, i, quote = [], 0, start + 1, start, None
    while True:
        c = text[i]
        if quote:
            if c == '\\':
                i += 1
            elif c == quote:
                quote = None
        elif c in '"\'':
            quote = c
        elif c in '([{':
            depth += 1
        elif c in ')]}':
            depth -= 1
            if depth == 0:
                last = text[begin:i].strip()
                return found + ([last] if last else []), i + 1
        elif c == ',' and depth == 1:
            found.append(text[begin:i].strip())
            begin = i + 1
        i += 1


def streamed_content(text, report):
    """ new DefaultStreamedContent(stream, type, name) -> the builder """
    rule = 'java: DefaultStreamedContent constructor -> builder'
    while True:
        m = re.search(r'\bnew DefaultStreamedContent\(', text)
        if not m:
            return text
        args, end = arguments(text, m.end() - 1)
        new = 'DefaultStreamedContent.builder()'
        if not args or args[0] in ('', 'null'):
            # the builder insists on a stream, which may give nothing
            new += '.stream(() -> null)'
        for method, value in zip(('stream(() -> %s)', 'contentType(%s)', 'name(%s)'), args):
            if value not in ('', 'null'):
                new += '.' + method % value
        text = text[:m.start()] + new + '.build()' + text[end:]
        report.add(rule)


def wanted(name):
    return True


def servlet(text, report):
    """ @ManagedBean on a servlet never had an effect """
    if re.search(r'^public (?:abstract )?class \w+ extends \w*Servlet(?:Base)?\b', text, flags=re.M):
        text, n = re.subn(r'^@ManagedBean\b.*\n', '', text, flags=re.M)
        report.add('java: @ManagedBean on a servlet dropped (it never was a bean)', n)
        text = re.sub(r'^import javax\.faces\.bean\.ManagedBean;\n', '', text, flags=re.M)
    return text


def swagger(text, report):
    if not re.search(r'^import io\.swagger\.annotations\.', text, flags=re.M):
        return text
    for rule, pattern, replacement in SWAGGER_RULES:
        text, n = re.subn(pattern, replacement, text, flags=re.M)
        report.add(rule, n)
    annotation = 'Hidden' if re.search(r'^@Hidden\b', text, flags=re.M) else 'tags.Tag'
    return re.sub(r'^import io\.swagger\.annotations\.Api;', 'import %s.%s;' % (SWAGGER_ANNOTATIONS, annotation), text, flags=re.M)


def port(name, text, report):
    text = swagger(servlet(text, report), report)
    for rule, pattern, replacement in RULES:
        text, n = re.subn(pattern, replacement, text, flags=re.M)
        report.add(rule, n)
    if re.search(r'^import org\.primefaces\.model\.menu\.', text, flags=re.M):
        for rule, pattern, replacement in MENU_RULES:
            text, n = re.subn(pattern, replacement, text, flags=re.M | re.S if 'addActionListener' in pattern else re.M)
            report.add(rule, n)
    if re.search(r'^(public|abstract).* class \w+Event extends ScheduleEventBase\b', text, flags=re.M):
        text, n = re.subn(r'\bget(Start|End)Date\(\)', lambda m: {'Start': 'getStart()', 'End': 'getStop()'}[m[1]], text)
        report.add('java: schedule event dates, LocalDateTime in the base class', n)
    if 'org.primefaces.model.timeline.TimelineEvent' in text:
        text, n = re.subn(r'\bevent\.set(Start|End)Date\((?!DateUtil\.toScheduleDate\()(.*)\);', r'event.set\1Date(DateUtil.toScheduleDate(\2));', text)
        report.add('java: timeline dates are LocalDateTime', n)
        text, n = re.subn(r'(?<!DateUtil\.fromScheduleDate\()\btrialTimelineEvent\.get(Start|End)Date\(\)', r'DateUtil.fromScheduleDate(trialTimelineEvent.get\1Date())', text)
        report.add('java: timeline dates are LocalDateTime', n)
    return streamed_content(text, report)
