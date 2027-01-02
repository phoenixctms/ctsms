"""Differences between the two servers that are right: (text for the report, function(call, where, a, b))."""


def package(name, where, a, b):
    return str(a).replace('javax.ws.rs.', 'jakarta.ws.rs.') == str(b) != str(a)


RULES = [
    ('exceptions of JAX-RS are named jakarta.ws.rs instead of javax.ws.rs', package),
]
