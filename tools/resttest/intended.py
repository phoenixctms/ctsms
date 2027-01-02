"""Differences between the two servers that are right: (text for the report, function(call, where, a, b))."""


def package(name, where, a, b):
    return str(a).replace('javax.ws.rs.', 'jakarta.ws.rs.') == str(b) != str(a)


def package_length(name, where, a, b):
    # answers to HEAD have no body, only the length of the one that GET would give
    return 'HEAD' in name and where == 'header content-length' and a.isdigit() and b.isdigit() and int(b) - int(a) == len('jakarta') - len('javax') and int(a) < 200


def theme(name, where, a, b):
    return where.endswith('.theme') and (a, b) == ('aristo', 'aura')


def no_content_type(name, where, a, b):
    # which of the two methods of a path, for JSON and for multipart, is named in the 415: in no defined order
    return 'no content type' in name and where == 'body.message' and isinstance(a, str) and isinstance(b, str) and a.startswith(READER) and b.startswith(READER)


def swagger_method(name, where, a, b):
    return 'application.wadl' in name and str(a).count('getListing') == 1 and str(a).replace('getListing', 'getDocument') == str(b)


READER = 'org.glassfish.jersey.message.internal.MessageBodyProviderNotFoundException: MessageBodyReader not found for media type=application/octet-stream, '
RULES = [
    ('exceptions of JAX-RS are named jakarta.ws.rs instead of javax.ws.rs', package),
    ('the length of such an exception in the answer to HEAD', package_length),
    ('the default theme of the user interface is aura instead of aristo', theme),
    ('without a content type: the 415 names the JSON method of the path or the multipart one', no_content_type),
    ('the method that answers /swagger.json has another name in the WADL', swagger_method),
    ('a file of the web application has the time of its build', lambda name, where, a, b: name == 'error: path /..' and where in ('header last-modified', 'header etag')),
    ('suite hosts: the time the password was set by the suite auth', lambda name, where, a, b: name.startswith('hosts ') and '/tools/logon' in name and where == 'body.timestamp'),
    ('a random password', lambda name, where, a, b: name == 'GET /tools/newpassword' and where == 'body.password' and isinstance(a, str) and isinstance(b, str) and len(a) == len(b)),
]
