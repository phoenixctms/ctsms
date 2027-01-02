"""Rules for the scripts, style sheets and configuration files of the web module (not for the libraries in it): class names and calls of PrimeFaces and jQuery."""
import re

from rules_views import style_class

# libraries, and files that were written again for PrimeFaces 17
EXCLUDED = ('raphael-', 'raphael.min', 'd3', 'venn', 'js-joda', 'numerals', 'json2', 'sprintf', 'countdown', 'jquery.base64', 'primefacesOverrides')

JS = [
    ('js: ajax functions', r'\bPrimeFaces\.ajax\.AjaxRequest\b', 'PrimeFaces.ajax.Request.handle'),
    ('js: ajax functions', r'\bPrimeFaces\.ajax\.AjaxUtils\.send\b', 'PrimeFaces.ajax.Request.send'),
    ('js: ajaxComplete -> pfAjaxComplete (requests of PrimeFaces are not global ones of jQuery any more)', r'\bjQuery\(document\)\.ajaxComplete\(', "jQuery(document).on('pfAjaxComplete', "),
    ('js: names of the widgets without widgetVar', r"'widget_'", "'pf_'"),
    ('js: functions jQuery has no more', r'\bjQuery\.trim\(((?:[^()]|\((?:[^()]|\([^()]*\))*\))*)\)', r'(\1).trim()'),
    ('js: functions jQuery has no more', r'(?:\bjQuery|(?<!\w)\$)\.isArray\(', 'Array.isArray('),
    ('js: functions jQuery has no more', r'[ \t]*if \(jQuery\.browser\.msie\) \{[^}]*\}\r?\n', ''),
    ('js: PrimeFaces.widget -> PrimeFaces.component', r'\bPrimeFaces\.widget\.', 'PrimeFaces.component.'),
    ('js: style classes of the file upload', r'(?<=\.)fileupload-(content|buttonbar)\b', r'p-fileupload-\1'),
    ('js: style classes ui-* -> p-*', r'(?<=[\s"\'.()*])ui-(?!icon-)([a-z][a-z0-9-]*)', lambda m: style_class(m[1])),
]
CSS = [
    ('css: style classes of the file upload', r'(?<=\.)fileupload-(content|buttonbar)\b', r'p-fileupload-\1'),
    ('css: style classes ui-* -> p-*', r'(?<=[.( ])ui-(?!icon)([a-z][a-z0-9-]*)', lambda m: style_class(m[1])),
    ('css: style classes ui-* -> p-*', r'(?<=\[class\^=")ui-', 'p-'),
]
XML = [
    ('xml: javax -> jakarta', r'\bjavax\.(faces|ws|servlet|el)\b', r'jakarta.\1'),
]


def wanted(name):
    if re.fullmatch(r'WEB-INF/[\w-]+\.xml', name):
        return True
    file = name.rpartition('/')[2]
    return name.startswith(('resources/js/', 'resources/css/')) and name.endswith(('.js', '.css')) and '.min.' not in file and not file.startswith(EXCLUDED)


def port(name, text, report):
    for rule, pattern, replacement in {'js': JS, 'css': CSS, 'xml': XML}[name.rpartition('.')[2]]:
        text, n = re.subn(pattern, replacement, text)
        report.add(rule, n)
    return text
