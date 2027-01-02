# Trial handbooks with screenshots

Tools for writing a user handbook for the staff of one trial: a static HTML page with screenshots of what
such a user really sees, and a PDF printed from it. The screenshots are taken by a headless browser that
replays step files, so they can be retaken after a UI change or in another UI language.

| File | Purpose |
|---|---|
| `conf.sh` | settings read by all scripts (`HB_WORK`, `HB_PORT`, `HB_MAP`, `HB_BASEURL`, `HB_GUARD`, ...) |
| `edge.sh` | starts (`edge.sh`) or stops (`edge.sh stop`) the headless browser |
| `run.sh` | replays a step file in that browser |
| `login.sh` | logs a test user in, with the verification code of two-factor logon |
| `totp.sh` | prints the current verification code for a TOTP secret |
| `Cdp.java` | the browser driver (DevTools protocol, no dependencies); its header lists all steps |
| `lib.js` | helpers for step files (`H.id`, `H.btn`, `H.sel`, `H.msgs`, `H.mark`, ...) |
| `pdf.sh` | prints the finished page to PDF |
| `template/index.html` | page skeleton: chapter list, numbered steps, pictures, hints, warnings, tables, print layout |

Needed: Windows with Git Bash, Edge (or Chrome in `HB_EDGE`), Java 11 or later (`HB_JAVA`), Python (`py`)
for `totp.sh`.

## Where things go

- **These tools**: here.
- **The handbook** (`index.html`, `img/`, the PDF): in the configuration repository of the installation,
  one folder per trial, e.g. `handbooks/<trial>/`. It names sites and the setup of one trial, so it does
  not belong into this repository.
- **Work folder** (`HB_WORK`): outside every repository. Step files, raw pictures, TOTP secrets of test
  users, notes. Not the temp folder: the step files are needed again for every later change.
- **Passwords**: nowhere in files. Step files write `${HB_PASSWORD}` (any `${HB_...}` is replaced by the
  environment variable of that name).

## Ask first

A handbook covers what the users of this trial do, not everything the application can. Settle before
starting:

- **Who** reads it (site staff, monitors, investigators), which parent user and profiles they have, and
  which sites and UI languages are involved (translations wanted?).
- **Which parts of the trial are used**: proband creation and randomization (stratified?), enrollment
  status, list attributes (visit appointments?), eCRFs (repeatable forms, photos, sketches, calculated
  fields?), eCRF status up to signing, eCRF issues/monitoring.
- **ePRO / Signup**: do probands fill in questionnaires themselves, and through which Signup site? Without
  ePRO the chapter, the Signup setup on the test system and its test users are skipped.
- **Accounts**: how users get them (account e-mail, two-factor logon), whom to name as contact.
- **Where it is published**, and whether search engines may index it.
- Whether a fresh production backup may be taken and which test VM gets it.

## Procedure

### 1. Test system with the real setup

A handbook shows the trial as its users see it: its eCRFs, list attributes, visits, permission profiles.
Rebuilding that by hand takes longer than a copy and never matches. So:

1. Restore a backup of the production database on a test VM. The large `job` and error tables can be left
   out; the files (`external_files`) are only needed if a script or picture stored as a file is used
   (field calculations often load a script file of the trial).
2. **Before the first start with production data, nothing may leave the VM**: move the cron file of the
   instance away, point the SMTP host of the application and of the bulk processor to a local mail sink,
   and check both by reading the effective settings. The account e-mails in the sink are useful later.
3. Build the same version as production, apply the schema updates, deploy.
4. Let the names of the production system resolve to the VM on the VM (`/etc/hosts`) and in the browser
   (`HB_MAP`). Links in mails, ePRO links and the Signup site then work unchanged.
5. Copy only the secrets the test needs (site passwords for creating users, Signup users for ePRO), and
   only with the owner's consent.

### 2. Test users

Create them the way the real users are created (same parent user, same site, same profiles), with
invented names: one for data entry, one monitor, one investigator if signing is described. Add them to the
trial team with the rights their role needs (verify, resolve, sign). Keep their TOTP secrets as files in
the work folder. What the test users can not do is a finding for the trial setup, not something to work
around with an administrator account.

Remove or avoid other people's data: every proband and person in a picture has to be invented. Look at
each picture before it is used.

### 3. Explore, then take the pictures

```
export HB_WORK=D:/handbook-work/<trial> HB_PORT=9533 HB_BASEURL=https://<name of the application>
export HB_MAP="<name of the application>=<VM address> <name of the Signup site>=<VM address>"
export HB_GUARD=<host name the production page footer shows>
tools/handbook/edge.sh
HB_PASSWORD=... tools/handbook/login.sh <user> $HB_WORK/<user>.totp
tools/handbook/run.sh $HB_WORK/steps/11-proband-list.txt
```

A step file is a list of clicks and checks:

```
nav ${HB_BASEURL}/trial/trial.jsf?trialid=123
click H.tabs() && H.txt(/^Proband List/,'.p-tabs-nav li a')[0]
aj
eval H.msgs() + ' | ' + H.btns()
eval H.mark(H.btn(/^Create proband and add$/), '1')
shot shots/11-proband-list.png
eval H.unmark()
```

- Explore with `eval` steps that print what is on the page (`H.btns()`, `H.inputs()`, `H.tabs()`,
  `H.msgs()`, `H.rows(tableId)`, `H.text()`), then write the step file of the picture.
- `H.mark(element, '1')` draws the numbered marker the text refers to as `<span class="pin">1</span>`.
  The page is shown without a scroll bar, so a marker stays on its element in a region screenshot; still
  check on every picture that each box encloses its whole target.
- `shotel` cuts a region (a form, a dialog) instead of the whole window; pictures of 1400 px width or less
  stay readable in the PDF.
- One browser per user who is logged in at the same time (another `HB_PORT`), e.g. site user and monitor.
- A run stops at the first step that fails (no such element, element not shown, script error, page not
  loaded) with an exit code other than 0, and `login.sh` fails when the logon is refused. So commands can be
  chained with `&&`, and a picture is never taken of a page the steps before it did not reach.
- Dialogs of the browser (`alert`, `confirm`) are accepted and printed.
- Find elements by id where possible, not by their text: the same step file then works in every UI
  language. PrimeFaces ids are stable (`tabView:form:button`); texts are not.

Traps met so far:

- A port that is already used by another browser without the host mapping sends every click to the real
  server, and the browser of another session (another work folder) on the same port would get this
  session's clicks. `edge.sh` refuses a used port, and `run.sh` runs only in a browser that was started
  with the profile folder of `HB_WORK` and with the host mapping; do not bypass them. When `edge.sh`
  fails, do not go on to `run.sh` in the same command.
- In `--host-resolver-rules` an `EXCLUDE <name>` cancels the `MAP` of that name.
- Menu items of a split button exist only after its arrow was clicked; several menus can be open in the
  page, so pick the item by exact text or id.
- A dialog is found by its content, not by position: hidden dialogs of the page stay in the DOM.
- After `click`, wait with `aj` (ajax ended), not with a fixed time; selects opened by a click need
  about half a second for their panel.
- Verification codes are only asked from hosts that are not trusted. To show the two-factor pages, take
  the test network out of the trusted hosts of the VM.
- Clear the second level cache (restart) after changing rows by SQL.
- Step files written before PrimeFaces 17 have class names with `ui-`: most are the same with `p-` (`.p-tabs-nav`,
  `.p-splitbutton-menubutton`, `.p-menu-list`). Items of the menu bar have no ids any more, pick them by text.

### 4. Write

Copy `template/index.html`. Rules that worked:

- Chapters in the order a new user needs them; each task as numbered steps, one picture per step that
  needs one, buttons named exactly as on the screen (`<span class="ui">`), messages as shown
  (`<span class="msg">`).
- Write down what really happened on the test system, including what a user may not do and the message
  they get. Where the handbook and the application disagree, read the code and fix the cause in a pull
  request of its own; do not describe a workaround for a bug.
- Use the exact addresses of the production system as links (the trial page with its id, the settings and
  password pages): the test system is a copy, so ids are the same, and the reader can click instead of
  searching. A link to a page behind the login leads there after the login. `&tab=<number>` opens a tab
  (`trial.jsf?trialid=123&tab=15`); the number counts all tabs of the page, not only the visible ones, so
  it is the same for every user. Click the tab on the test system and read the number from the address.
  Try each link on the test system first.
- Stratified randomization: look at the value expressions of the stratum list attributes (for example
  the site, calculated from the proband's department). A field's value expression does not fill its own
  field: the user has to click the field's arrow button "Apply calculated value" (only another field's
  script can set it directly, with `setVariable(..., true)`; try it on the test system). Where the click is
  needed, say so in the step that enters the strata, name the button as the UI language shows it, and mark
  it in the picture.
- Give a contact, and say that personal data of probands is never sent by e-mail.

### 5. Verify

1. **Second pass**: a fresh login and a new proband, following the finished text literally, chapter by
   chapter and role by role. The first handbook had two wrong steps that only this pass found.
2. Every link, anchor and picture reference; every picture looked at for real names.
3. The mail sink of the VM: only mails caused by the test users.

### 6. PDF and publication

```
tools/handbook/pdf.sh <handbook folder> <handbook folder>/<trial>-phoenix-handbook.pdf
```

A page that holds several languages (see Translations) is printed once per language:
`pdf.sh <handbook folder> <handbook folder>/<lang>/<file>.pdf <lang>`.

Then commit to the configuration repository and upload the folder with the upload script kept there.
Rebuild the PDF after every change of the page.

Finally add the address of the published handbook to the trial as a hyperlink (trial tab "Hyperlinks",
or `POST /rest/link` with `trialId`, `categoryId`, `title`, `url`, `active`, `allDepartments`, `departmentIds`), so its users
find it where they work. Two things decide whether a site user sees it:

- the hyperlink has to be approved (`active`) **and** released for the user's site: tick "All sites"
  (`allDepartments`, also covers sites created later) or list every site of the trial in `departmentIds`.
  Without them only users with an "all sites" trial profile see the link;
- the tab `trialhyperlinks` has to be in the visible trial tabs of the users (or of their parent user).

### Translations

One address for all languages: the page holds every language, shows the browser language by default
and has a language dropdown (in `config-medunigraz`: one source page per language in `src/`, pictures in
`<lang>/img`, `handbooks/build.py` builds the page). Take every button, tab and message name from the language bundles of the
application, not from a free translation, and retake the pictures with the test user switched to that
language (the step files work unchanged if they find elements by id). Field titles and questionnaires
are only translated if the trial setup has translations for them.
