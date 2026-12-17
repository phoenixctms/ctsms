#!/usr/bin/env python3
"""Writes the jQuery/jQuery UI file of the web application with security fixes backported.

PrimeFaces 3.3.1 bundles jQuery 1.7.2 and jQuery UI 1.8.20 in one file
(META-INF/resources/primefaces/jquery/jquery.js). Newer jQuery versions do not work with it,
so the fixes of the known vulnerabilities are applied to that file. The result is written to
web/src/main/webapp/resources/primefaces/jquery/jquery.js, which JSF serves instead of the
file of the jar: resources of the web application come before resources of jars with the same
library ("primefaces") and name ("jquery/jquery.js").

With a PrimeFaces upgrade that file has to be removed (or written again from the new jar), otherwise
it keeps replacing the jQuery of the new PrimeFaces version.

Usage: py tools/jquery/patch_jquery.py [path of primefaces-3.3.1.jar]

Every edit must match the original exactly once, otherwise nothing is written.
"""
import os
import sys
import zipfile

RESOURCE = 'META-INF/resources/primefaces/jquery/jquery.js'
DEFAULT_JAR = os.path.join(os.path.expanduser('~'), '.m2', 'repository', 'org', 'primefaces', 'primefaces', '3.3.1',
                           'primefaces-3.3.1.jar')
OUTPUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'web', 'src', 'main', 'webapp', 'resources',
                      'primefaces', 'jquery', 'jquery.js')

# html of the datepicker is built from strings, text options are escaped for it
DATEPICKER_ESCAPE = ('function dpEscapeText(t){return(t==null?"":""+t).replace(/&/g,"&amp;").replace(/</g,"&lt;")'
                     '.replace(/>/g,"&gt;").replace(/"/g,"&quot;").replace(/\'/g,"&#39;")}')

# the response is parsed in a document of its own (no script runs, nothing is loaded), script elements are dropped
LOAD_PARSE = ('b((function(h){var d=av.implementation&&av.implementation.createHTMLDocument?'
              'av.implementation.createHTMLDocument(""):av,c=d.createElement("div");c.innerHTML=h;'
              'b(c).find("script").remove();return c})(bD)).find(e)')

# (title, original, replacement)
EDITS = [
    # ---- file headers and version ----
    ('header jQuery',
     ' * jQuery JavaScript Library v1.7.2\n',
     ' * jQuery JavaScript Library, based on v1.7.2 (as bundled in PrimeFaces 3.3.1)\n'
     ' *\n'
     ' * Changed for Phoenix CTMS by tools/jquery/patch_jquery.py, fixes backported for:\n'
     ' * CVE-2012-6708, CVE-2015-9251, CVE-2019-11358, CVE-2020-7656, CVE-2020-11022, CVE-2020-11023 (jQuery),\n'
     ' * CVE-2021-41182, CVE-2021-41183, CVE-2021-41184 (jQuery UI 1.8.20 below)\n'),
    ('version jQuery',
     'jquery:"1.7.2"',
     'jquery:"1.7.2+ctsms.1"'),
    ('header jQuery UI',
     '/*\n * jQuery UI 1.8.20\n',
     '/*\n * jQuery UI, based on 1.8.20, changed for Phoenix CTMS (see the top of this file)\n'),

    # ---- CVE-2012-6708: a string is html only if it starts with "<" (leading whitespace allowed), as since jQuery 1.9/1.10 ----
    ('CVE-2012-6708',
     r'bY=/^(?:[^#<]*(<[\w\W]+>)[^>]*$|#([\w\-]*)$)/',
     r'bY=/^(?:\s*(<[\w\W]+>)[^>]*|#([\w\-]*))$/'),

    # ---- CVE-2015-9251: a cross domain response is not evaluated as script unless dataType "script" is requested ----
    ('CVE-2015-9251',
     'b.ajaxPrefilter("script",function(e){if(e.cache===L){e.cache=false}',
     'b.ajaxPrefilter(function(e){if(e.crossDomain){e.contents.script=false}});'
     'b.ajaxPrefilter("script",function(e){if(e.cache===L){e.cache=false}'),

    # ---- CVE-2019-11358: jQuery.extend does not copy "__proto__" ----
    ('CVE-2019-11358',
     'for(b2 in b9){b0=b5[b2];b1=b9[b2];if(b5===b1){continue}',
     'for(b2 in b9){b0=b5[b2];b1=b9[b2];if(b2==="__proto__"||b5===b1){continue}'),

    # ---- CVE-2020-7656: load() with a selector does not run scripts of the response ----
    ('CVE-2020-7656',
     'b("<div>").append(bD.replace(a7,"")).find(e)',
     LOAD_PARSE),

    # ---- CVE-2020-11022: html is not rewritten (<x/> to <x></x>) before it is inserted ----
    ('CVE-2020-11022 html()',
     'by=by.replace(R,"<$1></$2>");try{',
     'try{'),
    ('CVE-2020-11022 clean()',
     'bG=bG.replace(R,"<$1></$2>");var bN=',
     'var bN='),

    # ---- CVE-2020-11023: option elements are not wrapped in a select element ----
    ('CVE-2020-11023 wrap',
     'ax={option:[1,"<select multiple=\'multiple\'>","</select>"],legend:',
     'ax={legend:'),
    ('CVE-2020-11023 optgroup',
     'ax.optgroup=ax.option;',
     ''),

    # ---- CVE-2021-41184 (jQuery UI): position(), a string as "of" option is a selector, not html ----
    ('CVE-2021-41184',
     'var n=g(j.of),m=n[0],',
     'var n=typeof j.of==="string"?g(document).find(j.of):g(j.of),m=n[0],'),

    # ---- CVE-2021-41182 (jQuery UI): datepicker, a string as altField option is a selector, not html ----
    ('CVE-2021-41182',
     '$(altField).each(function(){$(this).val(dateStr)})',
     '$(document).find(altField).each(function(){$(this).val(dateStr)})'),

    # ---- CVE-2021-41182 in the timepicker addon of the same file, it reads the altField option, too ----
    ('CVE-2021-41182 timepicker',
     'tp_inst.$altInput=$(o.altField).css(',
     'tp_inst.$altInput=$(document).find(o.altField).css('),

    # ---- CVE-2021-41183 (jQuery UI): datepicker, text options are text, not html ----
    ('CVE-2021-41183 helper',
     '$.extend($.ui,{datepicker:{version:"1.8.20"}});var PROP_NAME=',
     '$.extend($.ui,{datepicker:{version:"1.8.20"}});' + DATEPICKER_ESCAPE + 'var PROP_NAME='),
    ('CVE-2021-41183 appendText',
     '">\'+appendText+"</span>");',
     '">\'+dpEscapeText(appendText)+"</span>");'),
    ('CVE-2021-41183 prevText',
     'this._getFormatConfig(inst)));var prev=(',
     'this._getFormatConfig(inst)));prevText=dpEscapeText(prevText);var prev=('),
    ('CVE-2021-41183 nextText',
     'this._getFormatConfig(inst)));var next=(',
     'this._getFormatConfig(inst)));nextText=dpEscapeText(nextText);var next=('),
    ('CVE-2021-41183 currentText',
     'this.formatDate(currentText,gotoDate,this._getFormatConfig(inst)));var controls=(',
     'this.formatDate(currentText,gotoDate,this._getFormatConfig(inst)));currentText=dpEscapeText(currentText);var controls=('),
    ('CVE-2021-41183 closeText',
     '\'+this._get(inst,"closeText")+"</button>"',
     '\'+dpEscapeText(this._get(inst,"closeText"))+"</button>"'),
]


def patch(source):
    result = source
    for title, original, replacement in EDITS:
        count = source.count(original)
        if count != 1 or result.count(original) != 1:
            raise SystemExit('%s: %d matches in the original instead of 1' % (title, count))
        result = result.replace(original, replacement)
    return result


def main():
    jar = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_JAR
    with zipfile.ZipFile(jar) as archive:
        source = archive.read(RESOURCE).decode('utf-8')
    result = patch(source)
    output = os.path.normpath(OUTPUT)
    os.makedirs(os.path.dirname(output), exist_ok=True)
    with open(output, 'w', encoding='utf-8', newline='') as file:
        file.write(result)
    print('%s: %d edits' % (output, len(EDITS)))


if __name__ == '__main__':
    main()
