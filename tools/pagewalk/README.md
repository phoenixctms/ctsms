# Page walk

Opens every page and tab of the web application in a headless browser, clicks dialogs, tables, pickers and menus, and
records script errors, failed requests, error messages, the visible text, the time and a screenshot of every step. Two
runs are compared: one before a change of the UI, one after it. Built for the PrimeFaces upgrade (3.3.1 to 17); the same
walk runs on both versions.

## Run and compare

On the VM, in the source tree to walk (`git fetch`, `git checkout`), after `mvn install -DskipTests`:

    MIGRATE=none tools/pagewalk/vm/deploy.sh   # unpacks the war; without MIGRATE=none it is converted to jakarta first (PrimeFaces 3.3.1)
    tools/pagewalk/vm/restore.sh               # test data, fixed clock, starts Tomcat; before EVERY run, takes 15 s

On the machine with the browser (Python 3.9 or later, Edge or Chrome, no packages), in the source tree with the same `.xhtml` files:

    cd tools/pagewalk
    py walk.py work/mine --url https://<VM with the build and the test data>
    py compare.py <baseline> work/mine -o work/mine.md

Baselines in `D:\ctsms\pagewalk`: `run-17-j` (first state on PrimeFaces 17) to see what a change did on the branch,
`baseline-3.3.1` to see what is still different from master. A run takes 15 to 19 minutes. Exit code 0 of `compare.py` means nothing new. It ignores the numbers that count the logins and searches of the walk itself. `--only 'trial/trial visits'` walks a part, `--passes pages` leaves the
clicks out: both for looking at one problem, a change is checked with a full run.

## What a run does

| Pass | What |
|---|---|
| `pages` | every page; every tab of the entity pages by its address (`?trialid=..&tab=n`); tabs within tabs by click |
| `widgets` | on the same pages: fieldsets, menu bar, menu buttons, select menus, date pickers, autocompletes, select a row (and a row of a table that only appears with that selection, e.g. proband, then eCRF), show collisions, expand a row and open its tabs, next page, sort, filter, open and close each dialog that a visible button opens |
| `write` | on throw-away entities: save without a change; add, select, change and delete a row in one or more tabs of each |

The list of pages, tabs and component ids comes from the `.xhtml` files (`views.py`), so a new page or tab is found by
itself. By hand are only, at the top of `walk.py`: the address parameter of each entity page, a few more entities whose
tabs look different, and the fields of the write pass. A page with tabs that is missing there stops the walk. The end of
the report lists the `.xhtml` files no step has shown.

A step is one line in `steps.jsonl`: `problem` (what the walk could not do), `errors` (script errors, console errors,
responses from 400 on, `<error>` in an ajax response), `messages` (error messages on the page), `text`, `values` (of the
controls, by id), `ids` (components of the `.xhtml` files), `ms`, `shot`.

Not covered: what a button does apart from those of the write pass (most need a click that changes data), downloads, uploads,
PDF and Excel files, drag and drop, dialogs that only another action opens, the layout (look at the screenshots), languages
other than English, users with fewer permissions, the two-factor and single sign-on logins, the Google calendar links (need a setting),
and Firefox. Errors that are on master already are not reported again; `steps.jsonl` of the baseline has them.

## What another version needs

Everything that depends on the PrimeFaces version is in `adapter.js`, with an entry for 3.3.1 and one for 17. Ids of
components are the same in both, and the rest of the walk uses only those, addresses and visible text. The entry is chosen
by `PrimeFaces.VERSION`.

- When a kind of step fails everywhere after an update ("not found", "nothing opened", or a kind is missing in the
  report), the selector of that kind in `adapter.js` is wrong, not the page. `noise()` has the texts a version renders
  that no user sees as part of the page (icon texts, options of menus); `inner()` the controls a component brings along.
- `busy()`: when the page is at rest. A version with another ajax queue or other animations needs it here. No step may
  get a sleep instead: a step that is unstable has a reason.
- `p:dialog` openers are found by `show()` in the `onclick` of a button. If a version moves that out of `onclick` (CSP
  mode), the kind `dialog` in `collect.js` needs another way to find them.
- Keys are sent like real ones, one by one, with their `code`: PrimeFaces 17 filters and suggests only after a key, and its
  menus close on the `code` of Escape.
- Changes made on purpose (other texts, a removed component) show up as differences. Look at each once; when they are
  right, the run becomes the next baseline.
- Texts beside an icon (counters of the eCRF status) are in `icons`, not in `text`: the baseline of 3.3.1 was made without
  them. They are compared when both runs have them.
- If a change needs another schema, `restore.sh` applies `core/db/schema-up-master.sql` of the tree to the old dump.

## Test data

`vm/restore.sh [folder]` needs the folder written by `vm/save.sh`: `~/pagewalk` on 192.168.1.162, a copy in
`D:\ctsms\pagewalk\data`. To use another VM: copy the folder there, then `deploy.sh` and `restore.sh`. The VM needs the
package `libfaketime`, no second factor at the login (`trusted_host_2fa_required=false` in its `/ctsms/properties`) and the
same settings as the VM of the baseline. It **replaces** the
database `ctsms` and `/ctsms/external_files` (those of before the first restore stay as `external_files.before`) and stops
cron. `CLOCK= vm/restore.sh` starts with the real time; afterwards `sudo systemctl start cron`.

The server clock starts at 2027-01-04 09:00 (package `libfaketime`, only for Tomcat), the browser follows it; the walk asks
for the time with a REST logon (`lastLogonAttemptTimestamp`), Apache sends the real one. So "today",
calendars and overviews are the same in every run; points in time within the run are recorded as `<now>`, the same time on
another day as `<now-14d>`, ids of rows the run has added as `<new id>`.

The entities "PW ..." belong to the walk; the demo data of the application (`dbtool -ldd`) gives the searches some volume.
To build the data again, for example with a new kind of entity: `data/initdb.sh` (15 min, empty database with reference
data, the user `walk` and demo data), `python3 data/fill.py > calls.jsonl`, `data/calls.sh calls.jsonl ids.json` (has to report
`failed: 0`), `vm/save.sh ids.json`, and copy `entities.json` from there to `data/`. The ids change with that, so a new
baseline is needed.
