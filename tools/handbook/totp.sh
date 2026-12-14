#!/bin/bash
# Prints the current verification code (TOTP, SHA-1, 30 s, 6 digits) for a base32 secret: totp.sh <secret file>
# The secret of a test user is the text below the QR code of its first logon, or its row in the test database.
py -c "
import hmac,base64,struct,hashlib,time,sys
s=open(sys.argv[1]).read().strip().replace(' ','').upper(); k=base64.b32decode(s+'='*((8-len(s)%8)%8))
c=int(time.time())//30; h=hmac.new(k,struct.pack('>Q',c),hashlib.sha1).digest(); o=h[19]&15
print('%06d'%((struct.unpack('>I',h[o:o+4])[0]&0x7fffffff)%1000000))" "$1"
