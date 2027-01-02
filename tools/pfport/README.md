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

- `pom.xml`, `web/pom.xml`, `swagger/pom.xml` (the converted jar of swagger 1.6), `.github/workflows/`
- `WEB-INF/web.xml`, `faces-config.xml`, `beans.xml`, `ctsms-taglib.xml`, `META-INF/templates/*.xhtml`
- own components in `org.phoenixctms.ctsms.web.component`: `datatable`, `datagrid`, `schedule`, `photocam`, `captcha`, `tagcloud`, `sketchpad`
- `org.phoenixctms.ctsms.web.scope`, `model.chart` (with `DepartmentChartBean`, `EnrollmentChartBean`), `LazyDataModel`, `LazyScheduleModelBase`,
  `ScheduleEventBase`, `RecentEntityMenuBase`, `ResourceHandlerWrapper`, `DefaultTreeNode`, `IDVOTreeNode`, the schedule dates in `DateUtil`,
  `SessionScopeBean.getTheme()` and `getImage()`, the time range and the group title of `TimelineTrialTimelineEventBean`, the time range of `ProbandEcrfChartsBean`, `DefaultSettings`, `SettingCodes`
- the `ajaxPrefilter` for uploads in `primefacesOverrides.js`: only the processed components are sent, Tomcat takes 50 parts in a request; the cursor stays in the field of a `DatePicker`, what is typed there is neither swallowed nor rounded
- `GsonMessageBodyHandler.isWriteable()`: leaves the swagger.json to Swagger
- `inventoryBookingSchedule.xhtml`, `dutyRosterSchedule.xhtml`: no FullCalendar script of our own
- `resources/js/primefacesOverrides.js` was written again, `photoCam.js` and `tagCloud.js` are components of PrimeFaces 17 now; the trial timeline in `trial.js`
- an application bean with `eager = true` has to be added to `EagerBeans`, the script says so when it drops the attribute
- a script that uses widgets in a `load` handler of the window has to wait for `ready()` too, jQuery 4 can run it later: `transposeTabIndexes.xhtml`, `baseTemplate.xhtml`
- `resources/css/primeicons.css` is a copy of the one in the library with the address of the font as JSF resource, to be copied again with a new version
- names of the JSF loggers in `core/src/main/resources/ctsms-logging.properties`
- `themes.properties` and the theme settings in `settings.properties`
- removed: the PrimeFaces 3.3.1 files in `repository/`, the patched jQuery and `tools/jquery`, `jqplot*.js`, `jquery.fullCalendar.js`, `fullcalendar*.css`, `primefaces*MessageProperties.js`
  (PrimeFaces has the texts of all its languages)
