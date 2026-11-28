#!/usr/bin/env bash
# Capture previews while the runner's emulator is still alive. Preserve the test exit status.
set +e
adb logcat -G 8M || true
./gradlew --no-daemon connectedDebugAndroidTest
atlas_test_status=$?
adb logcat -d -s AtlasVisual:I '*:S'
if [ "$atlas_test_status" -eq 0 ]; then
  python3 tools/check_reset_on_device.py
  atlas_test_status=$?
fi
exit "$atlas_test_status"
