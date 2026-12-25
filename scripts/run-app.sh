#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
source "$(dirname "$0")/env.sh"

if [[ ! -f target/YouthCampRegistrationApp-1.0.3.jar ]]; then
  echo "Build YouthCampRegistrationApp first: mvn clean package"
  exit 1
fi

MODULE_PATH="$(echo target/lib/javafx-*.jar | tr ' ' ':')"
CLASSPATH="target/YouthCampRegistrationApp-1.0.3.jar:target/lib/*"

echo "Starting Youth Camp Registration..."
java \
  --module-path "$MODULE_PATH" \
  --add-modules javafx.controls,javafx.fxml \
  --enable-native-access=javafx.graphics,ALL-UNNAMED \
  -classpath "$CLASSPATH" \
  com.youthcamp.registration.Launcher
