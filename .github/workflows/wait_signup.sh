#!/bin/bash
# Waits for the Signup web app (setup_signup.sh), which needs the REST API of Tomcat.
for i in $(seq 1 36); do
  code=$(curl -sk -o /dev/null -w "%{http_code}" --max-time 20 https://127.0.0.1/signup/ || true)
  if [ "$code" = "200" ]; then
    echo "Signup responded with HTTP 200"
    exit 0
  fi
  echo "Signup: HTTP $code"
  sleep 5
done
curl -sk --max-time 20 https://127.0.0.1/signup/ | head -c 2000 || true
sudo tail -n 50 /var/log/apache2/error.log || true
exit 1
