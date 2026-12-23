#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
source "$(dirname "$0")/env.sh"
echo "Building YouthCampRegistrationApp..."
mvn clean test package
echo "YouthCampRegistrationApp build succeeded."
