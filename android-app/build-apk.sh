#!/usr/bin/env bash
# Build a debug APK for DiplomaOne Android app.
#
# Prerequisites:
#   - Android Studio installed (or Android SDK "cmdline-tools" + JDK 17 on PATH)
#   - JAVA_HOME set to a JDK 17 installation
#   - ANDROID_HOME or ANDROID_SDK_ROOT set to the Android SDK location
#     (e.g. ~/Android/Sdk on Linux, ~/Library/Android/sdk on macOS,
#      %LOCALAPPDATA%\Android\Sdk on Windows)
#
# If ANDROID_HOME isn't set, this script will try common Android Studio locations.

set -e
cd "$(dirname "$0")"

# ---- Try to locate Android SDK if not already set ----
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
  for candidate in \
    "$HOME/Android/Sdk" \
    "$HOME/Library/Android/sdk" \
    "$HOME/AppData/Local/Android/Sdk" \
    "/usr/local/lib/android/sdk"; do
    if [ -d "$candidate" ]; then
      export ANDROID_HOME="$candidate"
      break
    fi
  done
fi

if [ -z "$JAVA_HOME" ]; then
  echo "WARNING: JAVA_HOME is not set. Trying 'java' from PATH..."
fi

echo "Project:     $(pwd)"
echo "JAVA_HOME:   ${JAVA_HOME:-<using PATH>}"
echo "ANDROID_HOME: ${ANDROID_HOME:-<not set! build may fail>}"
echo ""

# The gradle-wrapper.jar is downloaded by Android Studio on first open.
# If it's missing, generate it using any available Gradle, or tell the user
# to open the project once in Android Studio first.
if [ ! -f gradle/wrapper/gradle-wrapper.jar ]; then
  echo "gradle-wrapper.jar not found. Attempting to generate with system gradle..."
  if command -v gradle >/dev/null 2>&1; then
    gradle wrapper --gradle-version 8.2.1
  else
    echo ""
    echo "ERROR: gradle-wrapper.jar is missing and 'gradle' is not on PATH."
    echo "Please open this project ONCE in Android Studio (it will auto-generate"
    echo "the wrapper), then re-run this script."
    exit 1
  fi
fi

./gradlew assembleDebug

echo ""
echo "=============================================="
echo "✅ Debug APK built successfully!"
echo "Location:"
find app/build -name "*.apk" -type f 2>/dev/null
echo ""
echo "Install directly to a connected device with:"
echo "  adb install -r app/build/outputs/apk/debug/app-debug.apk"
