#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
source "$(dirname "$0")/env.sh"
echo "Starting Youth Camp Registration..."
mvn javafx:run
