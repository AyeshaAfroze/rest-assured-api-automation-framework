#!/usr/bin/env bash
set -euo pipefail
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle is not installed. Install Gradle 8+ or 9+, then run: gradle clean test"
  exit 1
fi
gradle clean test
