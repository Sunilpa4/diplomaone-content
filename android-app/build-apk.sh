#!/usr/bin/env bash
# Build a debug APK for DiplomaOne.
#
# Prerequisites:
#   - Android Studio (recommended) OR Android SDK cmdline-tools + JDK 17
#   - JAVA_HOME set to JDK 17
#   - ANDROID_HOME or ANDROID_SDK_ROOT set to Android SDK location
set -e
cd "$(dirname "$0")"

if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
  for candidate in "$HOME/Android/Sdk" "$HOME/Library/Android/sdk" "$HOME/AppData/Local/Android/Sdk"; do
    [ -d "$candidate" ] && export ANDROID_HOME="$candidate" && break
  done
fi

chmod +x gradlew 2>/dev/null || true
./gradlew assembleDebug

echo ""
echo "=============================================="
echo "✅ Debug APK built successfully!"
find app/build -name "*.apk" -type f 2>/dev/null
echo ""
echo "Install on connected device:"
echo "  adb install -r app/build/outputs/apk/debug/app-debug.apk"
