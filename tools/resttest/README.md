# REST test

Sends the same calls to two servers and compares the answers: status, headers, body. Made for the PrimeFaces upgrade, which
moved the REST API from Jersey 2.48 (converted javax classes) to Jersey 3.1 (jakarta), to show that the API still behaves as on
master. Python without packages.

    py resttest.py https://<reference> https://<tested> -o work/run

Exit code 0: no difference; 1: differences or failed checks, see `report.md` in the output folder; 2: it did not run.

| Suite | What it calls |
| --- | --- |
| `read` | every GET and HEAD of the API document with the ids of the test data, unknown and invalid ids, paging, sorting, filters |
| `upload` | the 8 multipart forms and the 3 value uploads: sizes, file names, parts, content types; reads back what was stored |
| `download` | files, PDFs, pictures, the calendar: ranges, conditions, HEAD, public files |
| `auth` | users of every state, basic headers, JWTs, every operation without a login, too many password checks |
| `write` | one entity of every kind: create, change, change with an old version, delete |
| `error` | wrong bodies, content types, paths, methods, parameters, Accept, CORS |
| `client` | the bulk-processor on the server: exports that upload files, imports that read one; not with the others, some minutes |
| `hosts` | trusted hosts, not part of a normal run, see below |

## What is compared

- Status, all headers except `Date`, `Keep-Alive` and `Connection`.
- JSON as data, PDFs by their streams, spreadsheets and zips by their entries, all else byte by byte.
- Left out (`compare.py`): times within the run, generated JWTs, checksums of PDFs made for the call, their embedded fonts if a time
  is printed (other digits). An id or uuid given out during the run stands for one of the other server, and has to do so everywhere.
- `swagger.json` by its operations only; its format differs (Swagger 2.0 and OpenAPI 3).
- Differences that are meant are in `intended.py`, each with its reason, and are listed apart in the report.

## The servers

Both need the same test data (that of the page walk, `../pagewalk/README.md`, with `CLOCK=` for the real time) and the same
settings. **Use servers made for tests only: the test changes data, and cron has to be off.** Before every complete run, on both:

    CLOCK= tools/pagewalk/vm/restore.sh
    tools/resttest/vm/settings.sh

`settings.sh` sets the same host name in addresses (they are in mails, lists and QR codes of PDFs). It also marks the job types with
a file as daily ones: the others are started when they are added, a JVM for each, and the suite `upload` adds about 80. On a
server with 12 GB that took all memory and the kernel killed Tomcat. The suite refuses to run without it.

The complete data is needed as the calls change it: PDFs write journal entries, suites add users and fields. Single suites can
be repeated without a restore, except `upload` and `read`.

`--only reference` sends the calls to one server, to try a suite. Two runs against the same server show what differs by itself.

Two builds can also be compared on one server, one after the other, each on restored data:

    py resttest.py https://<server> https://<server> --only reference --doc swagger.json --save work/master.pickle
    py resttest.py https://<server> https://<server> --answers work/master.pickle -o work/run

A run takes 15 to 25 minutes and about 500 MB of memory. `--save` keeps the answers of the tested server too, with `--answers`.
Look at the free space of the server before (`df /`): a restore is needed after each run, a full disk makes uploads fail with 422.

`--doc` is the API document of the new build (`/rest/swagger.json`), from which the operations are taken.

## Trusted hosts

    py resttest.py ... --suites auth                                       # prints the run, e.g. 101500; makes the users
    tools/resttest/vm/expire.sh                                            # on both servers: an expired password
    tools/resttest/vm/settings.sh trusted_ip_ranges=127.0.0.1              # on both servers
    py resttest.py ... --suites hosts --run 101500 --label "not trusted" -o work/hosts

## Downloads in the pages

    py ui_download.py https://<server> [regex of the kinds]

Downloads a stored file of every kind as a user does, with the browser of the page walk, and compares it with what the API answers.
To be run after a complete run, while the files that the suites stored are there.
