#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Run on an unlocked test device with the APK installed and no active session.
set -eu
package=io.github.kayowillian.touchofcthulhu
adb shell am start -S -W -n "$package/.MainActivity"
pid=$(adb shell pidof "$package")
sleep 5
activity_id() {
    adb shell dumpsys activity "$package/.MainActivity" |
        sed -n 's/.*Local Activity \([[:xdigit:]]*\) State:.*/\1/p'
}
instance=$(activity_id)
if [[ ${1:-} == --session && -z $instance ]]; then
    echo "Cannot verify Activity identity on this device." >&2
    exit 1
fi

check_screen() {
    local screen=$1 hierarchy bounds width height id
    if [[ -n $instance ]]; then
        test "$instance" = "$(activity_id)"
    fi
    test "$pid" = "$(adb shell pidof "$package")"
    adb shell dumpsys activity activities | grep -Eq "(topResumedActivity|mResumedActivity).*\b$package/\.MainActivity"
    # Inspect the app window in memory only. Never print pairing details.
    hierarchy=$(adb exec-out uiautomator dump /dev/tty)
    bounds='bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"'
    [[ $hierarchy == *"package=\"$package\""* && $hierarchy =~ $bounds ]]
    width=$((BASH_REMATCH[3] - BASH_REMATCH[1]))
    height=$((BASH_REMATCH[4] - BASH_REMATCH[2]))
    if [[ $screen == setup ]]; then
        (( height > width ))
        for id in address secret mouse connect advanced; do
            [[ $hierarchy == *"$package:id/$id\""* ]]
        done
        [[ $hierarchy == *'Linux PC IPv4 address'* && $hierarchy == *'Pair controller'* ]]
        [[ $hierarchy != *"$package:id/certificate\""* && $hierarchy != *"$package:id/legacy\""* ]]
    else
        (( width > height ))
        [[ $hierarchy != *"$package:id/connect\""* ]]
    fi
    echo "$screen visible at ${width}x${height}, process stable."
}

check_screen setup
if [[ ${1:-} == --session ]]; then
    read -rp "Pair with the authorized test receiver, then press Enter. "
    check_screen controller
    read -rp "Rotate to the other landscape side, then press Enter. "
    check_screen controller
    read -rp "Disconnect or go back, then press Enter. "
    check_screen setup
fi
