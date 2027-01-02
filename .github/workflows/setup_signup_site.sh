#!/bin/bash
set -e

# Creates a site and its Signup user (English only), as config-default's init_database.sh creates them for every
# language. Run as runner, after setup_signup.sh.

DEPARTMENT_PASSWORD=$(tr -dc 'a-zA-Z0-9' < /dev/urandom | head -c 32)
SIGNUP_PASSWORD=$(tr -dc 'a-zA-Z0-9' < /dev/urandom | head -c 32)
SIGNUP_PROFILES=$(grep -m1 -- '-u "$SIGNUP_USER"' /ctsms/install/init_database.sh | sed -r 's/.* -pp "([^"]+)".*/\1/')
test -n "$SIGNUP_PROFILES"
/ctsms/dbtool.sh -cd -dlk my_department -dp "$DEPARTMENT_PASSWORD"
/ctsms/dbtool.sh -cu -dlk my_department -dp "$DEPARTMENT_PASSWORD" -u my_department_signup_en -p "$SIGNUP_PASSWORD" -ul en -pp "$SIGNUP_PROFILES"
printf 'username=%s\npassword=%s\n' my_department_signup_en "$SIGNUP_PASSWORD" | /ctsms/dbtool.sh -ss signup/my_department_signup_en

# the settings name one user per language (a password, or since config-default#51 a secret file); here every language
# uses the one user created above: Signup does not start if a secret it names is missing
SETTINGS=/ctsms/bulk_processor/CTSMS/BulkProcessor/Projects/WebApps/Signup/settings.yml
sudo sed -r -i "s#^( +)(password: 'my_department_signup_[a-z]+'|secret: 'signup/my_department_signup_[a-z]+')#\\1secret: 'signup/my_department_signup_en'#" "$SETTINGS"
grep -c "secret: 'signup/my_department_signup_en'" "$SETTINGS"
if grep -nE "(password|secret): '(signup/)?my_department_signup_[a-z]+'" "$SETTINGS" | grep -v "secret: 'signup/my_department_signup_en'"; then
  echo "Signup settings still name other logins"
  exit 1
fi
sudo systemctl restart apache2

# for run_selenium_test.sh in the later steps: the ePRO test creates its user and subject in this department
if [ -n "$GITHUB_ENV" ]; then
  echo "::add-mask::$DEPARTMENT_PASSWORD"
  echo "CTSMS_TEST_SIGNUPURL=https://127.0.0.1/signup" >> "$GITHUB_ENV"
  echo "CTSMS_TEST_SIGNUP_DEPARTMENT_PASSWORD=$DEPARTMENT_PASSWORD" >> "$GITHUB_ENV"
fi
