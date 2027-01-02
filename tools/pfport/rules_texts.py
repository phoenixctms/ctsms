"""Rules for the texts of the web module (.properties files)."""
import re

# key of the text, what the rule changes, pattern, replacement
RULES = [
    ('timeline_trial_group_title', 'texts: group title of the timeline is HTML now, not a part of a script', r'\\\\"', '"'),
    ('timeline_trial_group_title', 'texts: group title of the timeline is HTML now, not a part of a script', r'>\{4\}<', '>{5}<'),
]


def wanted(name):
    return True


def port(name, text, report):
    for key, rule, pattern, replacement in RULES:
        line = re.search(r'^%s\s*=.*$' % key, text, re.MULTILINE)
        if line:
            new = re.sub(pattern, replacement, line[0])
            if new != line[0]:
                text = text[:line.start()] + new + text[line.end():]
                report.add(rule)
    return text
