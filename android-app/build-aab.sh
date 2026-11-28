#!/usr/bin/env bash
# Build a RELEASE Android App Bundle (.aab) for Play Store upload.
#
# Prerequisites (beyond build-apk.sh):
#   1. Generate an upload keystore (run ONCE):
#        keytool -genkey -v -keystore release.keystore \
#          -alias diplomaone -keyalg RSA -keysize 2048 -validity 10000
#      Place the resulting release.keystore in the android-app/ folder.
#   2. Create keystore.properties in android-app/ (NEVER commit it):
#        storeFile=release.keystore
#        storePassword=YOUR_KEYSTORE_PASSWORD
#        keyAlias=diplomaone
#        keyPassword=YOUR_KEY_PASSWORD
#   3. Make sure JAVA_HOME points to JDK 17.
set -e
cd "$(dirname "$0")"

if [ ! -f keystore.properties ]; then
  echo "ERROR: keystore.properties not found."
  echo "Create it (see header of this script) before building a release AAB."
  echo ""
  echo "For testing you can still run ./build-apk.sh for a debug APK."
  exit 1
fi

if [ ! -f gradle/wrapper/gradle-wrapper.jar ]; then
  if command -v gradle >/dev/null 2>&1; then
    gradle wrapper --gradle-version 8.2.1
  else
    echo "ERROR: gradle-wrapper.jar missing. Open the project in Android Studio first."
    exit 1
  fi
fi

./gradlew bundleRelease

echo ""
echo "=============================================="
echo "✅ Release AAB built successfully!"
find app/build -name "*.aab" -type f 2>/dev/null
echo ""
echo "Upload the .aab file to Google Play Console → App bundle explorer."
