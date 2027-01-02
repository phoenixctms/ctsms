@echo off
rem Runs the tests of a built source tree (mvn install -DskipTests), see README.md:
rem   tools\selenium\run.bat unit^|login^|proband^|trial^|all [mvn options]
setlocal
cd /d "%~dp0..\.."

if "%CTSMS_PROPERTIES%"=="" set CTSMS_PROPERTIES=C:\ctsms\properties
if "%CTSMS_JAVA%"=="" set CTSMS_JAVA=C:\ctsms\java
if "%CTSMS_TEST_BASEURL%"=="" set CTSMS_TEST_BASEURL=http://localhost:8080/ctsms-web
if "%CTSMS_TEST_SIGNUP_DEPARTMENT%"=="" set CTSMS_TEST_SIGNUP_DEPARTMENT=my_department

rem not %2 %3 ..., which are split at the = of an option
set OPTIONS=
for /f "tokens=1,*" %%a in ("%*") do set OPTIONS=%%b
set TESTS=
set NAME=
if "%1"=="unit" goto run
if "%1"=="login" set TESTS="-Dtest=**/selenium/login/*Test"
if "%1"=="login" set NAME=Login Tests
if "%1"=="proband" set TESTS="-Dtest=**/selenium/proband/*Test"
if "%1"=="proband" set NAME=Proband Tests
if "%1"=="trial" set TESTS="-Dtest=**/selenium/trial/*Test"
if "%1"=="trial" set NAME=Trial Tests
if "%1"=="all" set TESTS="-Dtest=**/selenium/**/*Test"
if "%1"=="all" set NAME=Tests
if "%NAME%"=="" (
  echo usage: %~nx0 unit^|login^|proband^|trial^|all [mvn options] 1>&2
  exit /b 2
)
curl -fsSLk -o NUL --max-time 60 "%CTSMS_TEST_BASEURL%/"
if errorlevel 1 (
  echo no Phoenix CTMS at %CTSMS_TEST_BASEURL% ^(CTSMS_TEST_BASEURL^) 1>&2
  exit /b 1
)

:run
set SECRETS=
if not "%CTSMS_SECRETS%"=="" set SECRETS="-DCTSMS_SECRETS=%CTSMS_SECRETS%"
call mvn -pl core resources:testResources compiler:testCompile surefire:test --no-transfer-progress -DskipTests=false %TESTS% "-DCTSMS_PROPERTIES=%CTSMS_PROPERTIES%" "-DCTSMS_JAVA=%CTSMS_JAVA%" %SECRETS% "-Dctsms.test.baseurl=%CTSMS_TEST_BASEURL%" "-Dctsms.test.signupurl=%CTSMS_TEST_SIGNUPURL%" "-Dctsms.test.signupdepartment=%CTSMS_TEST_SIGNUP_DEPARTMENT%" "-Dctsms.test.signupdepartmentpassword=%CTSMS_TEST_SIGNUP_DEPARTMENT_PASSWORD%" -Dctsms.test.windowsize=1560,900 "-Dctsms.test.directory=%CD%\core\target\selenium" "-Dctsms.test.name=%NAME%" %OPTIONS%
set RESULT=%ERRORLEVEL%
if not "%NAME%"=="" echo report: %CD%\core\target\selenium\%NAME%.html
exit /b %RESULT%
