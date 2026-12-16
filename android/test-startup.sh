#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Run on an unlocked test device with the APK installed and no active session.
set -eu
package=io.github.kayowillian.touchofcthulhu
adb shell am start -S -W -n "$package/.MainActivity"
pid=$(adb shell pidof "$package")
sleep 5
adb shell dumpsys activity activities | grep -E "(topResumedActivity|mResumedActivity).*\b$package/\.MainActivity"
# Keep the hierarchy in the pipe. It may include private pairing details.
adb exec-out uiautomator dump /dev/tty | grep -F "package=\"$package\"" | grep -Fq '6-digit pairing PIN'
test "$pid" = "$(adb shell pidof "$package")"
echo "Pairing screen visible and process stable."
