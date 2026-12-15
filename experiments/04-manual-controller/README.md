# Experiment 04: manual touchscreen controller

Status: initial manual gameplay tested over Wi-Fi; movement, attack, inventory opening and touch release reported working. Jump was subsequently fixed and validated; aiming and inventory usability require debugging.

The Android activity renders two multitouch joysticks and two buttons (JUMP and BAG) on a black background. No proprietary artwork or game data is included. The receiver creates a virtual gamepad using the same Linux amd64 uinput setup as the earlier Go experiments. This is a temporary experiment, not the production protocol.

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
| 28 | uint16 button mask (bit 0 left trigger, bit 1 right trigger, bit 2 Y) |

The receiver rejects invalid packets and stale sequence numbers, binds to a single peer, and attempts to neutralize inputs after 150 ms of silence. The Android sender sends current state on input changes and periodically, with a nominal idle interval of 8 ms. Short transitions may be coalesced or lost; there is no acknowledgment or verified connection indicator yet. No performance claims are made.

## Build and test

From the repository root:

```sh
mkdir -p build
go build -o build/toc-manual experiments/04-manual-controller/receiver.go
# Run only after verifying effective network restrictions and uinput access.
./build/toc-manual -listen <LOCAL_IPV4>
```

Build the Android debug APK using Android SDK 36 and Gradle 9.3.1 (AGP 9.1.1, built-in Kotlin). If Gradle is not on PATH, use the installation described in [CODEX.md](../../CODEX.md):

```sh
cd android
gradle --no-daemon :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Verify that effective firewall policy restricts UDP 45678 to the intended trusted phone before starting the receiver. A narrow allow rule alone does not override existing broad permissions. Open the app, enter the receiver's local IPv4 and temporary token, and focus Terraria in a safe test world. Test both sticks, simultaneous touches and each button. JUMP maps to LT; the right stick combines analog aiming and RT use; BAG maps to Y. Actual Terraria behavior must be verified. Stop the receiver after testing.

This prototype requires access to uinput and uses an unencrypted token. The 2026-12-15 local audit found an ACL granting the session user write access; unprivileged gamepad creation remains to be tested. Do not default to sudo or make the device world-writable. Never expose it outside a trusted local test network. Inventory mirroring, precision modes, custom layouts, measured latency and USB validation are deferred.

## Initial Android build result

The tester reported `BUILD SUCCESSFUL in 2m 8s` with 34 actionable tasks executed using Gradle 9.3.1. Kotlin compilation emitted a deprecation warning for `onBackPressed()`, not a build failure. At that historical checkpoint, APK installation and gameplay had not yet been verified; see subsequent reports below.

## Initial manual gameplay report

The debug APK was installed via wireless ADB. The tester reported good movement, successful use/attack and inventory opening, simultaneous touches, and successful release of controls. The jump button did not work; despite initially marking aim as working, the tester clarified that the AIM stick had no noticeable effect. Inventory navigation was difficult. Treat effective aiming and simultaneous movement/aim as unverified until retested. No end-to-end latency, sustained reliability or full mapping claims are supported. Next: inspect raw Linux input events and in-game/Steam bindings before changing button codes; then improve touch layout and inventory interaction.

## Raw Linux input verification

A subsequent evtest capture of the virtual gamepad showed five BTN_SOUTH press/release pairs, 352 ABS_RX and 352 ABS_RY changes, twelve ABS_RZ activation/release pairs, 133 ABS_X and 119 ABS_Y changes, and four BTN_WEST press/release pairs. All tested axes ended at zero. This verifies input delivery to evdev in this capture, not Steam or Terraria bindings or end-to-end latency. The next diagnostic step is Steam's device input tester, followed by checking the active Terraria gameplay controller bindings (particularly jump and right-stick aim). No mapping changes were made in this diagnostic step.

## Steam device input test

A 16.8-second screen recording shows Steam recognizing the virtual Xbox 360 controller, reporting nonzero values on both sticks, highlighting A and reporting a full right trigger value. The supplied SDL mapping assigns left stick to a0/a1, right stick to a3/a4, and triggers to a2/a5. These observations support correct delivery of the tested controls through Steam's device tester, but do not establish the per-game Steam Input layout or Terraria's active bindings. Next, check the in-game controller profile and test aim with a ranged weapon. No code changes were made.

## Jump mapping revision

The jump bit now emits ABS_Z (left trigger) instead of BTN_SOUTH (A), to test the Terraria controller profile that uses LT for jump. The Android wire format is unchanged, so rebuilding the APK is unnecessary. The earlier Steam and evdev observations apply to the previous A mapping. The tester confirmed that the new mapping works in Journey mode, including sustained wing flight while holding JUMP. Aim remains unresolved.

The tester also reported an unusually small Terraria interface, with `UIScale` set to `0.4888889`. This is a local game configuration issue to investigate separately from the controller. No latency or long-duration reliability measurements were made.

## Combined aim and use revision

The standalone USE button was removed. The right stick now sets the existing use bit when its radial displacement reaches 20% of nominal travel, clears it below or at 15%, and clears it immediately on touch release or cancellation. The hysteresis is a provisional UI choice to reduce accidental toggling. The existing 30-byte protocol and Go receiver are unchanged. JUMP remains LT and BAG remains Y. Rebuild and reinstall the Android APK. The tester subsequently reported a successful 23-second build, but installation failed with adb: no devices/emulators found. The local audit identified matching APK content; installation and gameplay of this revision remain unverified. This revision it does not independently solve the previously reported lack of visible aiming in Terraria. The game's inventory behavior with RT also needs a separate navigation mode in a future revision.
