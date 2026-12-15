# Experiment 04: manual touchscreen controller

Status: Android debug APK compiled successfully on the Fedora test machine; installation, receiver build and manual gameplay validation pending.

The Android activity renders two multitouch joysticks and three buttons on a black background. No proprietary artwork or game data is included. The receiver creates a virtual gamepad using the same Linux amd64 uinput setup as the earlier Go experiments. This is a temporary experiment, not the production protocol.

## Wire format

UDP port 45678; 30 bytes, network byte order:

| Offset | Field |
| ---: | --- |
| 0 | 16-byte temporary token |
| 16 | uint32 sequence |
| 20 | int16 left X |
| 22 | int16 left Y |
| 24 | int16 right X |
| 26 | int16 right Y |
| 28 | uint16 button mask (bit 0 A, bit 1 right trigger, bit 2 Y) |

The receiver rejects invalid packets and stale sequence numbers, binds to a single peer, and attempts to neutralize inputs after 150 ms of silence. The Android sender sends current state on input changes and periodically, with a nominal idle interval of 8 ms. Short transitions may be coalesced or lost; there is no acknowledgment or verified connection indicator yet. No performance claims are made.

## Build and test

From the repository root:

```sh
mkdir -p build
go build -o build/toc-manual experiments/04-manual-controller/receiver.go
sudo ./build/toc-manual -listen <LOCAL_IPV4>
```

Build the Android debug APK using Android SDK 36 and Gradle 9.3.1 (AGP 9.1.1, built-in Kotlin):

```sh
cd android
gradle --no-daemon :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Allow UDP 45678 only from the trusted phone using the local firewall. Open the app, enter the receiver's local IPv4 and temporary token, and focus Terraria in a safe test world. Test both sticks, simultaneous touches and each button. The labels JUMP, USE and BAG correspond to A, right trigger and Y; actual Terraria mapping must be verified. Stop the receiver after testing.

This prototype requires elevated access to uinput and uses an unencrypted token. Never expose it outside a trusted local test network. Inventory mirroring, precision modes, custom layouts, measured latency and USB validation are deferred.

## Initial Android build result

The tester reported `BUILD SUCCESSFUL in 2m 8s` with 34 actionable tasks executed using Gradle 9.3.1. Kotlin compilation emitted a deprecation warning for `onBackPressed()`, not a build failure. APK installation and gameplay have not yet been verified.
