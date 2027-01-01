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
| `checkviews.py` | lists the tags and attributes in the views the libraries do not know: `py tools/pfport/checkviews.py web/src/main/webapp <primefaces.jar> <primefaces-extensions.jar>` |

## Changed by hand

A merge from `master` that touches one of these needs a look, the script does not convert them:

- `pom.xml`, `web/pom.xml`, `swagger/pom.xml` (the converted jar of swagger 1.6), `.github/workflows/`
- `WEB-INF/web.xml`, `faces-config.xml`, `beans.xml`, `ctsms-taglib.xml`, `META-INF/templates/*.xhtml`
- own components in `org.phoenixctms.ctsms.web.component`: `datatable`, `datagrid`, `schedule`, `photocam`, `captcha`, `tagcloud`, `sketchpad`
- `org.phoenixctms.ctsms.web.scope`, `model.chart`, `LazyScheduleModelBase`, `ScheduleEventBase`, `RecentEntityMenuBase`, `ResourceHandlerWrapper`, `IDVOTreeNode`,
  the schedule dates in `DateUtil`, `SessionScopeBean.getTheme()`, the time range of `TimelineTrialTimelineEventBean` and `ProbandEcrfChartsBean`
- `resources/js/primefacesOverrides.js` was written again, `photoCam.js` and `tagCloud.js` are components of PrimeFaces 17 now; the trial timeline in `trial.js`
- `themes.properties` and the theme settings in `settings.properties`
- removed: the PrimeFaces 3.3.1 files in `repository/`, the patched jQuery and `tools/jquery`, `jqplot*.js`, `jquery.fullCalendar.js`, `fullcalendar*.css`, `primefaces*MessageProperties.js`
  (PrimeFaces has the texts of all its languages)
