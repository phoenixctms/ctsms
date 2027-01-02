"""Rules for the views (*.xhtml): namespaces, components and attributes that PrimeFaces renamed or replaced, icons, style classes.

Tags are changed in place, attribute by attribute, so the formatting stays and a later merge has little to fight with."""
import re

ICONS = {'arrow-2-e-w': 'arrows-h', 'arrowrefresh-1-e': 'sync', 'arrowreturn-1-n': 'undo', 'arrowreturnthick-1-e': 'directions',
    'arrowreturnthick-1-w': 'undo', 'arrowstop-1-e': 'step-forward', 'arrowthick-1-n': 'arrow-up', 'arrowthick-1-s': 'arrow-down',
    'arrowthick-1-w': 'arrow-left', 'arrowthickstop-1-s': 'download', 'cancel': 'ban', 'cart': 'shopping-cart', 'check': 'check',
    'circle-check': 'check-circle', 'circlesmall-close': 'times-circle', 'clock': 'clock', 'close': 'times', 'copy': 'copy', 'disk': 'save',
    'document': 'file', 'extlink': 'external-link', 'flag': 'flag', 'gear': 'cog', 'help': 'question', 'image': 'image', 'link': 'link',
    'mail-closed': 'envelope', 'minusthick': 'minus', 'pause': 'pause', 'pdf': 'file-pdf', 'pencil': 'pencil', 'person': 'user', 'pin-s': 'thumbtack',
    'play': 'play', 'plus': 'plus', 'plusthick': 'plus', 'print': 'print', 'refresh': 'refresh', 'scissors': 'clipboard', 'search': 'search',
    'seek-end': 'angle-double-right', 'seek-first': 'angle-double-left', 'seek-next': 'angle-right', 'seek-prev': 'angle-left', 'signature': 'verified',
    'squaresmall-close': 'times-circle', 'squaresmall-minus': 'minus-circle', 'squaresmall-plus': 'plus-circle', 'star': 'star', 'stop': 'stop',
    'suitcase': 'briefcase', 'team': 'users', 'trash': 'trash', 'triangle-1-e': 'caret-right', 'triangle-1-w': 'caret-left', 'unlocked': 'lock-open',
    'video': 'video', 'wrench': 'wrench', 'xls': 'file-excel'}
# class names of PrimeFaces 3.3.1 whose successor is not just called p-... (the rest is)
CLASSES = {'widget': 'component', 'widget-content': 'component-content', 'widget-header': 'component-header', 'helper-hidden': 'hidden',
    'helper-hidden-accessible': 'hidden-accessible', 'editor': 'texteditor', 'datalist': 'dataview', 'datalist-content': 'dataview-content',
    'datalist-data': 'dataview-list-container', 'datalist-item': 'dataview-row', 'datatable-data-empty': 'datatable-empty-message'}
KEYWORDS = ('abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|final|finally|float|for|goto|if|'
    'implements|import|int|interface|long|native|new|package|private|protected|public|return|short|static|super|switch|synchronized|this|throw|throws|'
    'transient|try|void|volatile|while')
ATTRIBUTES = r'(?:\s+[\w:.-]+\s*=\s*(?:"[^"]*"|\'[^\']*\'))*'


def wanted(name):
    return name.endswith('.xhtml')


def style_class(name):
    """ name: without ui- """
    return 'p-' + CLASSES.get(name, name)


def icon(match):
    return 'pi pi-' + ICONS[match[1]]


class Tag:
    """ The start tag of a component; the attributes can be changed in place. """

    def __init__(self, match):
        self.attributes = match['attributes']
        self.end = match['end']
        self.changed = False
        self.content = ''

    def get(self, name):
        """ the value with its quotes, None if the attribute is not there """
        match = re.search(r'(?<=\s)%s\s*=\s*("[^"]*"|\'[^\']*\')' % re.escape(name), self.attributes)
        return match[1] if match else None

    def drop(self, *names):
        for name in names:
            self.attributes, n = re.subn(r'\s+%s\s*=\s*(?:"[^"]*"|\'[^\']*\')' % re.escape(name), '', self.attributes)
            self.changed |= n > 0

    def replace(self, name, new_name, value=None):
        """ value: with its quotes, the old one if not given """
        self.attributes, n = re.subn(r'(?<=\s)%s(\s*=\s*)("[^"]*"|\'[^\']*\')' % re.escape(name),
            lambda m: new_name + m[1] + (value if value is not None else m[2]), self.attributes)
        self.changed |= n > 0

    def add(self, name, value):
        """ separated like the last attribute """
        space = re.findall(r'(\s+)[\w:.-]+\s*=\s*(?:"[^"]*"|\'[^\']*\')', self.attributes)
        self.attributes += '%s%s="%s"' % (space[-1] if space else ' ', name, value)
        self.changed = True


def change_tags(text, report, rule, name, change, new_name=None):
    """ change(tag) edits the start tags called name; returning False keeps a tag. new_name also renames the end tags. """
    count = 0

    def start(match):
        nonlocal count
        tag = Tag(match)
        change(tag)
        if not tag.changed and not new_name:
            return match[0]
        count += 1
        end, close = tag.end, ''
        if tag.content:
            if end.endswith('/>'):
                end, close = '>', '</%s>' % (new_name or name)
        return '<%s%s%s%s%s' % (new_name or name, tag.attributes, end, tag.content, close)

    text = re.sub(r'<%s\b(?P<attributes>%s)(?P<end>\s*/?>)' % (name, ATTRIBUTES), start, text)
    if new_name:
        text = re.sub(r'</%s(\s*)>' % name, r'</%s\1>' % new_name, text)
    report.add(rule, count)
    return text


def calendar(tag):
    if 'DateTimePattern' in (tag.get('pattern') or ''):
        tag.add('showTime', 'true')
        tag.add('showButtonBar', 'true')
    if tag.get('showWeek') == '"true"':
        tag.add('weekCalculator', 'getIsoWeek')
    if tag.get('navigator') == '"true"':
        tag.replace('navigator', 'monthNavigator')
        tag.add('yearNavigator', 'true')


def time_picker(tag):
    separator = (tag.get('timeSeparator') or '":"')[1:-1]
    tag.replace('intervalMinutes', 'stepMinute')
    tag.replace('timeSeparator', 'pattern', '"HH%smm"' % separator)
    tag.drop('mode', 'showCloseButton', 'showNowButton')
    tag.add('timeOnly', 'true')
    tag.add('showButtonBar', 'true')


def confirm_dialog(tag):
    tag.replace('appendToBody', 'appendTo', '"@(body)"')


def file_upload(tag):
    tag.replace('fileUploadListener', 'listener')
    limits = ''.join(' %s=%s' % (name, tag.get(name)) for name in ('sizeLimit', 'allowTypes') if tag.get(name))
    if limits:
        tag.drop('sizeLimit', 'allowTypes')
        tag.content = '<p:validateFile%s />' % limits


def auto_complete(tag):
    # all were "true", which is what PrimeFaces does without the attribute
    tag.drop('global')
    if tag.get('onstart'):
        tag.content = '<p:ajax event="query" onstart=%s />' % tag.get('onstart')
        tag.drop('onstart')


def timeline(tag):
    tag.replace('axisOnTop', 'orientationAxis', '"top"')
    tag.replace('groupsChangeable', 'editableGroup')
    tag.replace('showButtonNew', 'editableAdd')
    tag.replace('timeZone', 'timeZone', '"#{applicationScopeBean.dateTimeUserTimeZone ? sessionScopeBean.timeZone : applicationScopeBean.defaultTimeZone}"')
    tag.drop('showNavigation', 'groupsOnRight', 'snapEvents', 'dragAreaWidth')
    timeline_defaults(tag)


def timeline_defaults(tag):
    """ as high as its events without the attribute, "auto" became a height of zero; "box" is used for events with an end, too, now """
    if tag.get('height') == '"auto"':
        tag.drop('height')
    if tag.get('eventStyle') == '"box"':
        tag.drop('eventStyle')


def schedule(tag):
    tag.replace('axisFormat', 'slotLabelFormat')
    tag.replace('centerTemplate', 'centerHeaderTemplate')
    tag.drop('editable')


def expression(value):
    """ an attribute value as argument of a method expression """
    if value is None:
        return 'null'
    value = value[1:-1]
    match = re.fullmatch(r'#\{(.*)\}', value, re.S)
    return match[1] if match else value


def line_chart(tag):
    names = ('minX', 'maxX', 'minY', 'maxY', 'stacked', 'fill', 'xaxisLabel', 'yaxisLabel', 'seriesColors')
    values = [expression(tag.get(name)) for name in names]
    values[4:6] = [x if x != 'null' else 'false' for x in values[4:6]]
    tag.replace('value', 'value', '"#{%s.toJson(%s)}"' % (expression(tag.get('value')), ', '.join(values)))
    tag.drop('legendPosition', *names)


def donut_chart(tag):
    tag.replace('value', 'value', '"#{%s.toJson(%s)}"' % (expression(tag.get('value')), expression(tag.get('seriesColors'))))
    tag.drop('legendPosition', 'fill', 'legendCols', 'shadow', 'sliceMargin', 'showDataLabels', 'dataFormat', 'seriesColors')


def nothing(tag):
    pass


def dropping(*names):
    return lambda tag: tag.drop(*names)


def text_editor(tag):
    tag.drop('controls')
    # the sanitizer of PrimeFaces needs a library; the mails are made by users who may write any HTML, like before
    tag.add('secure', 'false')


def checkbox_menu(tag):
    # the label shows the checked items, our override did that before
    if not tag.get('updateLabel'):
        tag.add('updateLabel', 'true')


# rule, tag, change, new name of the tag
TAGS = [
    ('views: p:autoComplete without global, onstart -> p:ajax event="query"', 'p:autoComplete', auto_complete, None),
    ('views: p:calendar -> p:datePicker', 'p:calendar', calendar, 'p:datePicker'),
    ('views: pe:timePicker -> p:datePicker timeOnly', 'pe:timePicker', time_picker, 'p:datePicker'),
    ('views: p:selectCheckboxMenu updateLabel', 'p:selectCheckboxMenu', checkbox_menu, None),
    ('views: p:confirmDialog appendToBody -> appendTo', 'p:confirmDialog', confirm_dialog, None),
    ('views: p:fileUpload listener, limits -> p:validateFile', 'p:fileUpload', file_upload, None),
    ('views: p:separator -> p:divider', 'p:separator', nothing, 'p:divider'),
    ('views: p:editor -> p:textEditor', 'p:editor', text_editor, 'p:textEditor'),
    ('views: p:tree expanded (the nodes are expanded in the beans)', 'p:tree', dropping('expanded'), None),
    ('views: small attributes that are gone', 'p:password', dropping('minLength', 'maxLength'), None),
    ('views: small attributes that are gone', 'p:selectOneMenu', dropping('layout'), None),
    ('views: small attributes that are gone', 'p:inputTextarea', dropping('autocomplete'), None),
    ('views: p:inputMask placeHolder -> slotChar', 'p:inputMask', lambda tag: tag.replace('placeHolder', 'slotChar'), None),
    ('views: pe:codeMirror readOnly -> readonly', 'pe:codeMirror', lambda tag: tag.replace('readOnly', 'readonly'), None),
    ('views: pe:timeline -> p:timeline', 'pe:timeline', timeline, 'p:timeline'),
    ('views: p:timeline height="auto" and eventStyle="box" dropped', 'p:timeline', timeline_defaults, None),
    ('views: pe:javascript -> p:callback', 'pe:javascript', nothing, 'p:callback'),
    ('views: p:lineChart, p:donutChart -> p:chart', 'p:lineChart', line_chart, 'p:chart'),
    ('views: p:lineChart, p:donutChart -> p:chart', 'p:donutChart', donut_chart, 'p:chart'),
    ('views: ctsms:schedule attributes', 'ctsms:schedule', schedule, None),
]


def data_views(text, report):
    """ p:dataGrid and p:dataList -> p:dataView; the grid is rendered as a table by our DataViewRenderer """
    for old, item in (('p:dataGrid', 'p:dataViewGridItem'), ('p:dataList', 'p:dataViewListItem')):
        pattern = r'<%s\b(?P<attributes>%s)(?P<end>\s*>)(?P<body>(?:(?!<%s\b).)*?)</%s>' % (old, ATTRIBUTES, old, old)
        while True:  # the innermost ones first
            match = re.search(pattern, text, re.S)
            if not match:
                break
            tag = Tag(match)
            columns = (tag.get('columns') or '"1"')
            tag.drop('columns', 'type', 'itemType')
            tag.add('layout', 'grid' if old == 'p:dataGrid' else 'list')
            if old == 'p:dataList':
                tag.add('emptyMessage', '')  # an empty p:dataList showed nothing
            body = match['body']
            facets = ''
            if old == 'p:dataList':
                # the header and footer are the ones of the list; the description of a definition list follows its term
                found = re.findall(r'\s*<f:facet name="(?:header|footer)">.*?</f:facet>', body, re.S)
                for facet in found:
                    body = body.replace(facet, '', 1)
                facets = ''.join(found)
                body = re.sub(r'<f:facet name="description">(.*?)</f:facet>', r'<h:panelGroup layout="block" styleClass="ctsms-datalist-description">\1</h:panelGroup>', body, flags=re.S)
                body = re.sub(r'<p:column\b(%s\s*)>' % ATTRIBUTES, r'<h:panelGroup styleClass="ctsms-datalist-column"\1>', body).replace('</p:column>', '</h:panelGroup>')
            text = '%s<p:dataView%s%s%s<%s%s>%s</%s></p:dataView>%s' % (text[:match.start()], tag.attributes, tag.end, facets, item,
                ' columns=' + columns if old == 'p:dataGrid' else '', body, item, text[match.end():])
            report.add('views: %s -> p:dataView' % old)
    return text


def filters(text, report):
    """ p:column filterOptions -> a select as filter facet """
    def column(match):
        tag = Tag(match)
        options = tag.get('filterOptions')
        if not options:
            return match[0]
        tag.drop('filterOptions')
        report.add('views: p:column filterOptions -> filter facet')
        return ('<p:column%s>\n<f:facet name="filter"><p:selectOneMenu styleClass="ctsms-column-filter" autoWidth="false" onchange="filterDataTable(this)"><f:selectItems value=%s /></p:selectOneMenu></f:facet>'
            % (tag.attributes, options) + ('</p:column>' if tag.end.endswith('/>') else ''))
    return re.sub(r'<p:column\b(?P<attributes>%s)(?P<end>\s*/?>)' % ATTRIBUTES, column, text)


def timeline_events(text, report):
    """ "change" comes with every move of the mouse now, "changed" once at the end """
    def body(match):
        changed, n = re.subn(r'(<p:ajax\b[^>]*event=)"change"', r'\1"changed"', match[0])
        report.add('views: timeline event change -> changed', n)
        return changed
    return re.sub(r'<p:timeline\b.*?</p:timeline>', body, text, flags=re.S)


SIMPLE = [
    # the EL of Tomcat 10 leaves \\ in a text with expressions as it is, the selector threw and blocked all later requests
    ('views: quotes in selectors', r"\\\\'", "'"),
    ('views: style sheet of a CodeMirror mode dropped (gone)', r'[ \t]*<h:outputStylesheet\s+name="codemirror/mode/[^>]*/>\r?\n', ''),
    ('views: PrimeFaces.widget -> PrimeFaces.component', r'\bPrimeFaces\.widget\.', 'PrimeFaces.component.'),
    ('views: namespaces', r'http://java\.sun\.com/jsf/(facelets|core|html|composite)', r'jakarta.faces.\1'),
    ('views: namespaces', r'http://java\.sun\.com/jsp/jstl/(core|functions)', r'jakarta.tags.\1'),
    ('views: javax -> jakarta', r'\bjavax\.(faces|servlet)\.', r'jakarta.\1.'),
    ('views: p:component() -> p:resolveFirstComponentWithId()', r"\bp:component\(('[^']*')\)", r'p:resolveFirstComponentWithId(\1, view).clientId'),
    ('views: onTabShow gives the index', r'\bindex\.index\(\)', 'index'),
    ('views: onTabShow gives the index', r'(?<=AssociationTabShow\()index(?=\))', 'this.panelContainer.children().eq(index)'),
    ('views: p:ajax timeSelect -> dateSelect', r'(<p:ajax\b[^>]*event=)"timeSelect"', r'\1"dateSelect"'),
    ('views: jQuery UI icon -> PrimeIcons', r'(?:\bui-icon )?\bui-icon-([a-z0-9-]+)', icon),
    ('views: jQuery UI icon -> PrimeIcons', r'(?<=[\s"\'])ui-icon(?=[\s"\'])', 'pi'),
    ('views: style classes ui-* -> p-*', r'(?<=[\s"\'.])ui-([a-z][a-z0-9-]*)', lambda m: style_class(m[1])),
]


def port(name, text, report):
    for rule, tag, change, new_name in TAGS:
        text = change_tags(text, report, rule, tag, change, new_name)
    text = data_views(text, report)
    text = filters(text, report)
    text = timeline_events(text, report)
    for rule, pattern, replacement in SIMPLE:
        text, n = re.subn(pattern, replacement, text)
        report.add(rule, n)

    def keywords(match):
        found, n = re.subn(r"(?<=[\w)\]])\.(%s)\b(?!\()" % KEYWORDS, r"['\1']", match[0])
        report.add('views: EL property named like a java keyword', n)
        return found
    return re.sub(r'#\{[^}]*\}', keywords, text)
