#!/usr/bin/env bash
# Capture previews while the runner's emulator is still alive. Preserve the test exit status.
set +e
adb logcat -G 8M || true
./gradlew --no-daemon connectedDebugAndroidTest
atlas_test_status=$?
adb logcat -d -s AtlasVisual:I '*:S'
exit "$atlas_test_status"
