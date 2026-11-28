#!/usr/bin/env bash
# Capture previews while the runner's emulator is still alive. Preserve the test exit status.
set +e
adb logcat -G 8M || true
./gradlew --no-daemon connectedDebugAndroidTest
atlas_test_status=$?
adb logcat -d -s AtlasVisual:I '*:S'
if [ "$atlas_test_status" -eq 0 ]; then
  # UTP may uninstall the target APK during cleanup. Restore the built app for the separate reset journey.
  adb shell pm path au.edu.jcu.shiruichen.starlitatlas || true
  adb install -r -t app/build/outputs/apk/debug/app-debug.apk || exit 1
  python3 tools/check_reset_on_device.py
  atlas_test_status=$?
fi
exit "$atlas_test_status"
