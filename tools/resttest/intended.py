"""Differences between the two servers that are right: (text for the report, function(call, where, a, b))."""


def package(name, where, a, b):
    return str(a).replace('javax.ws.rs.', 'jakarta.ws.rs.') == str(b) != str(a)


def package_length(name, where, a, b):
    # answers to HEAD have no body, only the length of the one that GET would give
    return 'HEAD' in name and where == 'header content-length' and a.isdigit() and b.isdigit() and int(b) - int(a) == len('jakarta') - len('javax') and int(a) < 200


def theme(name, where, a, b):
    return where.endswith('.theme') and (a, b) == ('aristo', 'aura')


RULES = [
    ('exceptions of JAX-RS are named jakarta.ws.rs instead of javax.ws.rs', package),
    ('the length of such an exception in the answer to HEAD', package_length),
    ('the default theme of the user interface is aura instead of aristo', theme),
]
