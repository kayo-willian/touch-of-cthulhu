**English** | [Português brasileiro](../../docs/pt-BR/experiments/04-manual-controller/README.md)

# Experiment 04: manual touchscreen controller

> Historical record. The [official receiver and installation instructions](../../receiver/README.md) now live in receiver/.

> Phase 3.3 adds an opt-in virtual mouse alongside the gamepad and restricted keyboard. The maintainer tested the FIGHT/MOUSE interfaces on Android; individual gameplay actions and exact alignment remain open. Read the [pairing and compatibility rules](../../docs/pairing.md#phase-33-mouse-extension).

The maintainer reported combined AIM + USE working in Terraria during [Phase 1](../../docs/validation.md#experiment-04-phase-1-2026-12-15). During the [Phase 2 regression](../../docs/validation.md#experiment-04-phase-2-2026-12-15), the maintainer reported successful BAG toggles, JUMP and AIM + USE with no stuck commands. The Linux observer recorded 24 complete Y pairs and no simultaneous LT and RT.

The default Android layout has two multitouch sticks (MOVE and AIM + USE), a double chevron for JUMP above and outside the right stick, and a satchel for BAG at the upper left. A turquoise ring indicates contact. An amber ring on AIM indicates local USE input. Select **Use classic control layout** before connecting to restore the previous layout for that session. The classic layout uses the original gamepad-only receiver. Legacy token mode retains only the Phase 3.1 or classic controls. No proprietary artwork or game data is included. The receiver creates a virtual gamepad using the same Linux amd64 uinput setup as the earlier Go experiments. This is a temporary experiment, not the production protocol.

## Wire format

| Android selection | Receiver option | Input | Output |
| --- | --- | --- | --- |
| Mouse PIN | `-mouse` | 64-byte TOC3 | Gamepad, restricted keyboard and mouse |
| Mobile PIN | `-mobile` | 55-byte TOC2 | Gamepad and restricted keyboard |
| Classic PIN | No additional flag | 54-byte TOC1 | Gamepad |
| Explicit legacy token | `-legacy-token` | 30-byte prototype | Gamepad |

All three PIN modes use the same TLS credentials and 44-byte authenticated ACK. See [pairing](../../docs/pairing.md#protocol) for the exact layouts. The following table describes explicit legacy mode only.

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

The receiver rejects invalid packets and stale sequence numbers, binds to a single peer, and attempts to neutralize inputs after 150 ms of silence. The Android sender sends current state on input changes and periodically, with a nominal idle interval of 8 ms. The sender now preserves button transitions within bounded local limits. UDP loss, reordering or game polling can still hide a short press. Legacy mode has no acknowledgment or verified connection indicator. No performance claims are made.

## Build and test

From the repository root:

```sh
mkdir -p build
go build -o build/toc-receiver receiver/receiver.go receiver/pairing.go
# Default PIN mode: follow ../../docs/pairing.md for certificate provisioning and launch.
# Legacy mode only, after verifying effective network restrictions and uinput access:
./build/toc-receiver -listen LOCAL_IPV4 -legacy-token
```

Build the single official Android test APK from the repository checkout. The standard build uses only the checked-in artwork and needs no local theme or init script. Use Android SDK 36 and Gradle 9.3.1 (AGP 9.1.1, built-in Kotlin). If Gradle is not on PATH, use the installation described in [CODEX.md](../../CODEX.md):

```sh
cd android
gradle --no-daemon :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Verify that effective firewall policy restricts UDP 45678 to the intended trusted phone before starting the receiver. A narrow allow rule alone does not override existing broad permissions. For legacy regression, explicitly select the app's legacy checkbox, enter the receiver's local IPv4 and temporary token, and focus Terraria in a safe test world. Test both sticks, simultaneous touches and each button. JUMP maps to LT; the right stick combines analog aiming and RT use; BAG maps to Y. Actual Terraria behavior must be verified. Stop the receiver after testing.

This prototype requires access to uinput. Legacy mode uses an unencrypted token; PIN mode uses authenticated, unencrypted UDP. The 2026-12-15 session confirmed gamepad creation without sudo on the test machine. Do not default to sudo or make the device world-writable. Never expose it outside a trusted local test network. Inventory mirroring, precision modes, measured latency and USB validation are deferred.

## Phase 3.3 mouse navigation

Compile `build/toc-receiver` and use the [isolated session helper](../../docs/pairing.md#phase-33-local-session-helper). Select **Enable touchpad (-mouse)** on Android. Do not combine `-mouse` with `-mobile`. MOUSE/FIGHT switches locally, with BAG remaining independent. The receiver emits relative motion and left/right buttons through uinput. See [TOC3 format and reliability](../../docs/pairing.md#phase-33-mouse-extension), the [shared vector](../../receiver/testdata/mouse-state.hex) and [device trial](../../docs/validation.md#phase-33-local-navigation-trial). Wheel and directional grapple remain deferred.

## Phase 3.2 input handling

With `-mobile`, a successful PIN exchange enables a second [uinput device](https://docs.kernel.org/input/uinput.html) with only 16 permitted keys. The Go receiver compares held states and writes changes in one frame per device. There is no atomic commit across two devices. A failed write stops the session and forces a full release attempt on both. The watchdog, shutdown path and Android pointer reset cover the keyboard as well as the gamepad. Key events can reach another application if PC focus changes.

The existing bounded queue now tracks hotbar edges alongside button changes. The [shared mobile vector](../../receiver/testdata/mobile-state.hex) uses a synthetic 32-byte key counting from 0 to 31, sequence `0102030405060708` (hex), axes −32768, 32767, −1 and 4660, all 16 bits set and slot 10.

## Phase 2 input handling

- The sender queues up to 32 button-mask changes in order. Each completed transition carries its original axes. The current mask uses the latest axes. Pending changes drain without the 8 ms idle wait. A reset discards queued inputs and sends neutral before any new gesture.
- While the pad is attached, the main thread schedules a heartbeat every 32 ms. A gap of 150 ms, a queued change aged 100 ms or queue overflow invalidates the gesture. The worker sends neutral until the view clears pointer ownership. A fresh touch is required. Stationary holds remain valid while the UI responds. These are provisional limits, subject to thread scheduling.
- The Go receiver submits changed axes and buttons in one write ending in one SYN_REPORT. Unchanged snapshots produce no events. A failed or short write terminates the session and triggers a best-effort full neutral frame before device destruction. A persistent output error can prevent delivery of the release.
- The wire format, trigger mappings and 20% / 15% AIM + USE thresholds are unchanged. Both test suites use [the same synthetic 30-byte vector](../../receiver/testdata/manual-state.hex).

Run the local tests from the repository root. The TLS tests use a temporary loopback listener. No phone or uinput access is required. JUnit is used only by the Android JVM tests.

```sh
(cd receiver && go test receiver.go pairing.go receiver_test.go pairing_test.go && go vet receiver.go pairing.go receiver_test.go pairing_test.go)
(cd android && gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug)
```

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

## Combined aim and use revision (before Phase 1)

The standalone USE button was removed. The right stick now sets the existing use bit when its radial displacement reaches 20% of nominal travel, clears it below or at 15%, and clears it immediately on touch release or cancellation. The hysteresis is a provisional UI choice to reduce accidental toggling. The existing 30-byte protocol and Go receiver are unchanged. JUMP remains LT and BAG remains Y. Rebuild and reinstall the Android APK. The tester subsequently reported a successful 23-second build, but installation failed with adb: no devices/emulators found. The local audit identified matching APK content; installation and gameplay of this revision remain unverified. This revision does not independently solve the previously reported lack of visible aiming in Terraria. The game's inventory behavior with RT also needs a separate navigation mode in a future revision.
