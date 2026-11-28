#!/usr/bin/env bash
# Build a signed release AAB for Play Store.
# Prereq: keystore.properties in this folder (see README).
set -e
cd "$(dirname "$0")"

if [ ! -f keystore.properties ]; then
  echo "ERROR: keystore.properties not found. See README for setup."
  exit 1
fi

chmod +x gradlew 2>/dev/null || true
./gradlew bundleRelease

echo ""
echo "=============================================="
echo "✅ Release AAB built!"
find app/build -name "*.aab" -type f 2>/dev/null
echo "Upload to Play Console → App bundle explorer."
