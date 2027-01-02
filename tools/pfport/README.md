# Port of the web module to PrimeFaces 17

`port.py` converts the `web` module from PrimeFaces 3.3.1 (javax) to PrimeFaces 17 on Jakarta Faces 4. It can be run again at
any time: on a converted tree it changes nothing, and code that comes from `master` with a merge is converted by the next run.

    py tools/pfport/port.py            # converts, and prints how many places each rule changed
    py tools/pfport/port.py --check    # only prints

| File | Content |
|---|---|
| `rules_java.py` | Java: packages, CDI annotations and scopes, API of PrimeFaces |
| `rules_views.py` | xhtml: namespaces, components and attributes, icons, style classes |
| `rules_web.py` | our scripts and style sheets, `WEB-INF/*.xml` |
| `rules_texts.py` | texts in `.properties` files that held parts of a script |
| `checkviews.py` | lists the tags and attributes in the views the libraries do not know: `py tools/pfport/checkviews.py web/src/main/webapp <primefaces.jar> <primefaces-extensions.jar>` |

## Changed by hand

A merge from `master` that touches one of these needs a look, the script does not convert them. The list is what is left
when the script runs on the tree before the port and the result is compared with this one:

- `pom.xml`, `web/pom.xml`, `.github/workflows/`
- `WEB-INF/web.xml`, `faces-config.xml`, `beans.xml`, `ctsms-taglib.xml`, `META-INF/templates/*.xhtml`
- own components in `org.phoenixctms.ctsms.web.component`: `datatable`, `datagrid`, `schedule`, `photocam`, `captcha`, `tagcloud`, `sketchpad`, `menubar`
- `org.phoenixctms.ctsms.web.scope`, `model.chart` (with `DepartmentChartBean`, `EnrollmentChartBean`), `LazyDataModel`, `LazyScheduleModelBase`,
  `ScheduleEventBase`, `RecentEntityMenuBase`, `ResourceHandlerWrapper`, `DefaultTreeNode`, `IDVOTreeNode`, the schedule dates in `DateUtil`,
  `SessionScopeBean.getTheme()` and `getImage()`, the time range and the group title of `TimelineTrialTimelineEventBean`, the time range of `ProbandEcrfChartsBean`, `DefaultSettings`, `SettingCodes`
- the `ajaxPrefilter` for uploads in `primefacesOverrides.js`: only the processed components are sent, Tomcat takes 50 parts in a request; the cursor stays in the field of a `DatePicker`, what is typed there is neither swallowed nor rounded (`baseTemplate.xhtml` loads `datepicker/datepicker.js` for that, before our script)
- `RestApiDocument`, `RestApiReader`, `ByteArrayConverter`, `RestApiDocumentResource` and `jersey.Application`: the swagger.json with Swagger 2, instead of `RestApiConfig` and `SwaggerSecurity`.
  The script converts `@Api` and a hidden `@ApiOperation`, other annotations of Swagger 1.6 (`@ApiResponse` in `SearchResource`) are changed by hand
- `inventoryBookingSchedule.xhtml`, `dutyRosterSchedule.xhtml`: no FullCalendar script of our own
- `resources/js/primefacesOverrides.js` was written again, `photoCam.js` and `tagCloud.js` are components of PrimeFaces 17 now; the trial timeline in `trial.js`
- the code editors use CodeMirror 5: `showCodeMirrorHint` and what belongs to it in `common.js`, the change and key events in `search.js`, `massMail.js`,
  `inputField.js`, the suggestions in `trial.js`. The height belongs to `.CodeMirror`, not to `.CodeMirror-scroll`
- `disableBrowserAutofill` in `common.js` leaves out the widgets that do not work while their field is read-only
- an application bean with `eager = true` has to be added to `EagerBeans`, the script says so when it drops the attribute
- a script that uses widgets in a `load` handler of the window has to wait for `ready()` too, jQuery 4 can run it later: `transposeTabIndexes.xhtml`, `baseTemplate.xhtml`
- `resources/css/primeicons.css` is a copy of the one in the library with the address of the font as JSF resource, to be copied again with a new version
- names of the JSF loggers in `core/src/main/resources/ctsms-logging.properties`
- `themes.properties` and the theme settings in `settings.properties`
- removed: the PrimeFaces 3.3.1 files in `repository/`, the patched jQuery and `tools/jquery`, `jqplot*.js`, `jquery.fullCalendar.js`, `fullcalendar*.css`, `primefaces*MessageProperties.js`
  (PrimeFaces has the texts of most languages, see below)

## Texts of PrimeFaces

`resources/primefaces/locales` holds files that take the place of those in the jar, or that the jar does not have. They are made by

    java tools/pfport/Locales.java <folder with locale-no.js and locale-de.js of the jar> web/src/main/webapp/resources/primefaces/locales

for the 14 languages PrimeFaces does not have (names of months and days, the rest is English) and for German (our own texts of the date
pickers at the end). Run it again with a new version of PrimeFaces. kg has no names in the JDK and stays English.

## The former overrides of PrimeFaces 3.3.1

| Override | Now |
|---|---|
| `AjaxUtils.send`: only the processed components are sent | `primefaces.SUBMIT` = `partial` in `web.xml` |
| wait dialog, session timers, `includeDisabled` | `primefacesOverrides.js` |
| a select menu opens after its own change request, loading sign of tabs, `onTabShow` only with the content, the fields of the tab that is left are not sent | `primefacesOverrides.js` |
| spinner: a typed value out of range stays and is reported, steps without rounding, empty field | `primefacesOverrides.js` |
| progress bar: nothing at 0, text over the whole bar | `primefacesOverrides.js`, `default.css` |
| titles and values (`getTitle`, `setTabTitle`, `getValue`, `setValue`, ...), password strength, highlighted blanks, row count after a filter | `primefacesOverrides.js` |
| filter keeps the page if no value changed | `component/datatable` |
| the selected row goes to the bean when the model is updated, not when the request is decoded or the table rendered | `component/datatable/SelectionFeature` |
| CSRF token | `CsrfFormRenderer` |
| `clearSelection`, effects wrapper of menus, widgets in hidden containers, single change event of button selections, double events after an update, left-over tooltips, labels of checkbox menus and of the section filter, growl, position of menu and split buttons, clicks in nested tables, keys of select menus, upload, autocomplete | done by PrimeFaces 17 |
| charts (`LineChart`, `DonutChart`) | `model.chart` with Chart.js |
