# Running the tests

| | Linux (installed instance) | Windows (development) |
|---|---|---|
| unit tests | `tools/selenium/run.sh unit` | `tools\selenium\run.bat unit` |
| Selenium: forgotten password dialog | `tools/selenium/run.sh login` | `tools\selenium\run.bat login` |
| Selenium: candidate selection, ePRO | `tools/selenium/run.sh proband` | `tools\selenium\run.bat proband` |
| Selenium: eCRF data entry | `tools/selenium/run.sh trial` | `tools\selenium\run.bat trial` |
| all Selenium tests | `tools/selenium/run.sh all` | `tools\selenium\run.bat all` |

Build the source tree first: `mvn install -DskipTests`. Further arguments go to Maven.

The unit tests need nothing else. The Selenium tests need

- a running Phoenix CTMS of the same version: `CTSMS_TEST_BASEURL`, by default `http://localhost:8080` (Linux) or
  `http://localhost:8080/ctsms-web` (Windows);
- **its** database: the tests create their department, user and trial in it through the service layer, with the
  settings in `CTSMS_PROPERTIES`. The test data is not removed, so use a development or test database;
- the trial jobs of the instance (dbtool, bulk processor), which the tests start;
- Chrome. Selenium finds or downloads the matching ChromeDriver. On Debian:
  `sudo apt-get install chromium chromium-driver`;
- on Linux, read access to the secret store: `sudo usermod -aG ctsms $USER`, then log in again.

The ePRO test also needs the Signup web app of the bulk processor, and is skipped without `CTSMS_TEST_SIGNUPURL`, its
address (e.g. `https://127.0.0.1/signup`). It creates its user and subject in the department of a Signup site
(`CTSMS_TEST_SIGNUP_DEPARTMENT`, by default `my_department`), so it needs the password of that department in
`CTSMS_TEST_SIGNUP_DEPARTMENT_PASSWORD`.

Report, screenshots and logs are in `core/target/selenium`. A report is only mailed or uploaded, as in CI, if
`ctsms.test.emailrecipients` or `ftp.host` is set.

Options (`-D...`):

- `ctsms.test.headless=false`: show the browser
- `ctsms.test.probandcount=3`: less probands in the candidate selection test (10), which saves most of its run time

In an IDE the test classes run without VM arguments if the instance is at `http://localhost:8080`, otherwise with
`-Dctsms.test.baseurl=...`, plus `CTSMS_PROPERTIES` and the `--add-opens` options of the surefire plugin in `pom.xml`.
Do not set `webdriver.chrome.driver`: a fixed ChromeDriver stops working with the next Chrome update.
