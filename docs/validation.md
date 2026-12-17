**English** | [Português brasileiro](pt-BR/validation.md)

# Initial validation (2026-12-14, local time)

## Environment

- Fedora 45, Linux 7.3.8-300.fc45.x86_64, Wayland.
- Go 1.27.5 (reported by the test machine).
- Terraria installed through Steam; Steam Linux Runtime 1.0 selected.
- Android / Termux on a local 5 GHz Wi-Fi connection.
- /dev/uinput available; experiments executed with elevated permissions.

## Experiment 01: local virtual gamepad

From experiments/01-virtual-gamepad:

```sh
go build -o terraria-gamepad-test terraria-gamepad-test.go
sudo ./terraria-gamepad-test
```

Focus Terraria within 15 seconds, in a safe test world. The program sends three sequences of horizontal movement and gamepad button A. Steam displayed an Xbox 360 Controller connection notification. The tester confirmed movement in two runs. Individual button mapping and all analog axes were not independently validated.

## Experiment 02: UDP input

From experiments/02-udp-control:

```sh
go build -o terraria-udp-test terraria-udp-test.go
sudo ./terraria-udp-test -listen <LINUX_LAN_IP>
```

Replace the placeholder with the actual LAN IPv4 address. Allow UDP port 45678 temporarily only from the trusted Android IP if required by the local firewall. Copy terraria-android-test.py to Termux using SCP or another local transfer method. Run python terraria-android-test.py, enter the PC LAN IP and the receiver's temporary token, and focus the game. The sender performs one automatic movement sequence. Stop the receiver with Ctrl+C after testing. Never publish session tokens or raw private network logs.

Observed results reported by the tester:

| Metric | Result |
| --- | ---: |
| Sent datagrams | 1335 |
| Received matching acknowledgments | 1334 |
| Acknowledgment ratio | 99.925% |
| Median observed RTT | 8.67 ms |

The tester confirmed normal character movement. One missing acknowledgment does not establish whether an input datagram itself was lost. RTT includes the Python receive polling interval and is neither a one-way latency measurement nor touch-to-display latency. No percentile, jitter, extended stability or USB benchmark is available yet. The tests do not validate the full mobile layout, simultaneous control inputs or synchronized inventory.

## Next milestones at the initial checkpoint

1. Verify essential gamepad mappings and neutral-state behavior under interruption.
2. Define a versioned input protocol and measure latency distribution under load.
3. Build a minimal Kotlin multitouch controller and test real manual gameplay.
4. Compare Wi-Fi and USB networking; add customizable controls and inventory navigation.
5. Investigate optional inventory visualization independently of gameplay input.

## Experiment 04 Phase 1 (2026-12-15)

The following results apply to commit `be012ef`, before the Phase 2 input changes. The receiver ran on Fedora 45, Linux amd64. The Galaxy A34 used wireless ADB for installation and the local network for controller traffic. The selected Terraria profile was `Custom`. Per-game Steam Input settings were not independently verified.

| Artifact | SHA-256 |
| --- | --- |
| Go receiver | `4f95f77b22551a659ff54ccbee40f8735a8d5765f6b380da99b8699954f701c6` |
| Android debug APK | `c11c510a006ddec98fca0c9ded65b1410c2c4ed5a899b15356d1486eb85c1a07` |

- **Build and install.** Gradle 9.3.1 executed 34 tasks in 27 seconds. APK signature verification passed. Wireless `adb install -r` succeeded and the installed base APK matched the local SHA-256.
- **Isolation.** The default zone allowed UDP 1025-65535. Before startup, a temporary nftables input chain restricted the receiver IPv4 and UDP port 45678 to the phone IPv4 on the intended LAN interface. The chain ran ahead of firewalld. Its counters recorded 31,262 packets matching that exception and one deliberately blocked local probe. These are firewall counts. Application acceptance, packet loss and latency were not measured.
- **Linux input.** The receiver created an Xbox-compatible virtual joystick without sudo using the active user's uinput ACL. During about 369 seconds of observation, evdev showed all eight aim sectors with RT active, opposite horizontal movement and aim, 59 RT activations and 59 releases, 71 LT activations and neutral axes at the end. The observer sampled state after batches of events. It did not observe simultaneous LT and RT or movement with both triggers.
- **Gameplay.** The maintainer reported that AIM + USE worked in Terraria. Individual directions, item-specific behavior and simultaneous flight and attack were not separately confirmed in-game. Earlier sustained wing flight with LT remains a separate result.
- **Cleanup.** After SIGINT the joystick disappeared and UDP 45678 was free. The temporary table was removed and its absence verified. The ADB transport was disconnected. The original broad firewall policy is back in effect. Reestablish and verify isolation before another live run.

### Phase 1 regression plan

Repeat the baseline with the Phase 2 build in a safe world. Check short taps, stationary holds, eight directions, movement opposite to aim, and flight while aiming and using an item. Record Linux events separately from in-game observations. Verify release on cancellation, focus loss, UI stall, transport loss and shutdown before longer sessions.

## Experiment 04 Phase 2 (2026-12-15)

The tested source matched the reviewed patch on top of `be012ef`, subsequently committed as `4b87054` and `685937b`. The Galaxy A34 received the debug APK via wireless `adb install -r`. Its installed SHA-256 matched the signed local build. The profile file selected `Custom`.

| Artifact | SHA-256 |
| --- | --- |
| Go receiver | `9fef1df83663ec6e1a831e67ac1e93ba005579808cec494b67f3bde96fc22a34` |
| Android debug APK | `6e09cb2f7e9040aa7820c3ee43748cc92f4165e20e3c5a12f4a757c9a6de2672` |

The receiver ran without sudo after an isolated temporary input chain restricted its LAN IPv4 and UDP 45678 to the intended phone and interface. One local probe hit the drop rule before startup. The phone rule counted 19,217 matching datagrams. This counter does not measure accepted inputs or losses.

### Linux observations

The observer followed only the virtual joystick and evaluated state at each SYN_REPORT. It saw 3,798 reports, including 3,311 with multiple mapped changes, and zero SYN_DROPPED indications. The final state was neutral.

| Control | Presses | Releases |
| --- | ---: | ---: |
| BAG (Y) | 24 | 24 |
| JUMP (LT) | 46 | 46 |
| AIM + USE (RT) | 5 | 5 |

- Y press-to-release intervals measured from evdev timestamps ranged from 61.19 to 185.75 ms, with a median of about 99.22 ms. Thirteen lasted under 100 ms. These are Linux button durations, independent of physical touch duration and game sampling. The session did not exercise sub-frame Y pulses at 60 Hz.
- All eight aim sectors occurred with RT active. Horizontal movement opposite to aim was observed. No report showed LT and RT held together, including during movement.
- SIGINT stopped the receiver. The virtual device disappeared, UDP 45678 was free, removal of the session table was verified and the ADB transport was disconnected. The original broad firewall policy remains in effect.

### Gameplay report

The maintainer reported normal gameplay, a successful inventory toggle for every BAG tap attempted, working JUMP and AIM + USE, and no stuck commands. The player did not separately count the taps or distinguish the planned normal and rapid series. The 24 pairs are an evdev count. There is no frame-by-frame game record or measured end-to-end success rate. Simultaneous flight and attack, forced UI stalls and the precise focus-loss sequence remain unverified.

## Experiment 04 PIN pairing (2026-12-15)

The maintainer exercised the locally modified `feature/pin-pairing` candidate, based on `ee2ae67`. This is a functional hardware smoke test, not a release certification. The final source changes were subsequently committed as `eeed01a` and merged into main at `a93bd0c` ([PR #1](https://github.com/kayo-willian/touch-of-cthulhu/pull/1)). Source and test-vector Git blob SHAs checked during integration matched the tested commit. No additional hardware tests were performed.

### Automated evidence

OpenCode reported the final local Go build, gofmt, vet, 12 tests and race detector passing (Go 1.27.5). Gradle 9.3.1/JDK 25 completed offline testDebugUnitTest, lintDebug and assembleDebug: 19 unit tests (13 InputBufferTest, 6 PinPairingTest), zero failures, 10 lint warnings and zero lint errors. The agent reported installing the debug APK on the Galaxy A34 and provisioning the pinned certificate fingerprint via wireless ADB. The maintainer independently rebuilt the Go receiver locally and started it without sudo. No full APK hash comparison on the installed device was supplied during this final manual session.

### Hardware observations

| Case | Result |
| --- | --- |
| Correct PIN over pinned TLS 1.3 | Receiver logged PIN accepted |
| Initial authenticated UDP connection | Receiver logged Authenticated controller connected; maintainer saw working controls |
| Normal Terraria controls | Maintainer reported all tried controls working normally, no apparent error |
| Android Home/background | Maintainer reported disconnection after a few seconds |
| Receiver shutdown via Ctrl+C | After a fresh PIN connection, maintainer confirmed return to setup |

A temporary nftables chain restricted TCP and UDP 45678 at the receiver IPv4 to the intended phone and LAN interface. Final counters: 23,543 packets / 1,930,678 bytes matched the allowed peer rule; zero packets hit the drop rule. These are combined TCP/UDP firewall counters, not game actions, successful datagram counts, loss or latency measurements. The maintainer ran the temporary-table removal command without a reported error and ADB reported disconnection. No post-cleanup socket/table inspection was supplied; verify before another session.

### Remaining coverage

Wrong/expired PIN, attempt exhaustion, wrong/rotated certificate, initial ACK loss, controlled replay, forced UI stall, measured neutralization, long-duration reliability, simultaneous flight/attack, USB and legacy-mode regression with this exact build remain pending on hardware. Automated coverage is distinct from these checks. The known timestamp-based fingerprint limitation and delayed unseen authenticated datagram limitation remain. Do not publish real PINs, keys, addresses or personal device identifiers. Reestablish effective isolation before every live receiver run.

## Phase 3.1 Mobile Experience (2026-12-16)

**Approved on the Galaxy A34.** The maintainer tested the new Android interface and approved the appearance, placement of the controls, initial ergonomics and operation of MOVE, AIM + USE, JUMP and BAG. The [device screenshot](design/previews/terramobile.png) shows the layout used in this test.

### Build and installation

All 24 Android JVM tests passed, including five geometry tests. Lint reported zero errors and ten warnings. The debug APK passed v2 signature verification. Wireless `adb install -r` preserved the app UID and saved receiver identity. The installed base APK matched the local SHA-256 digest `8030bcac339741e384cfb91c15d5e5d2e180552bc0120dd34154e6b1ae9bc20f`.

### Test session and cleanup

The existing Go receiver ran without elevated privileges. A temporary nftables chain restricted TCP and UDP 45678 at the receiver address to the Galaxy A34 on the intended LAN interface. Local TCP and UDP probes were blocked before startup. The phone paired by PIN and established an authenticated UDP session.

After the session, the cleanup routine deleted the temporary table and verified its absence in the nftables table list. The receiver had exited, both ports were free and the virtual gamepad was gone. The wireless ADB connection was disconnected. Restore peer isolation before the next live test.

Approval covers the current mobile layout and existing controls. Sustained two-thumb flight and combat, long sessions and other screen sizes still need separate evaluation. BAG toggles the inventory. [Navigation and touch selection](design/README.md#future-improvements) remain future work.

## Phase 3.2 binding checks

On 2026-12-16 the installed Terraria input profile selected `Custom`. Read-only inspection confirmed these gameplay bindings. The [control guide](design/README.md#phase-32-preview) shows their positions. The bindings establish what to send. Only an authorized game test can confirm the resulting actions.

| Action | Profile binding | Conflict or limit |
| --- | --- | --- |
| Hotbar 1 through 10 | D1–D9, D0 | Top-row digits only. The profile has no equivalent direct gamepad selection. |
| Grapple | E | The gamepad also maps B to Grapple. The dedicated hook avoids the shared binding. |
| Mount, lock-on | A, X | In gamepad UI these become confirm and grapple. |
| Interact / secondary | MouseRight on gamepad B | Shared with grapple. Context and item determine the effect. In gamepad UI, B can close inventory. |
| Quick Heal, Mana, Buff | H, J, B on keyboard | Keyboard B is distinct from gamepad B. No gamepad shortcuts were present for these three. |
| Smart Cursor, Smart Select | Left, right stick clicks | Smart Cursor toggle is enabled. The right click on the stick maps to mount in gamepad UI. |
| Zoom in, out | ViewZoomIn / ViewZoomOut on OemPlus / OemMinus | Test the equals and minus positions under the active keyboard layout. Map zoom has separate Add / Subtract bindings. |
| Full map, minimap style | Start, Back | MapStyle cycles styles. Back maps to Smart Select in gamepad UI. |
| Jump, use, inventory | LT, RT, Y | Aim Only suppresses automatic RT. In gamepad UI the triggers navigate the hotbar. |

### Mixed input and test limits

Gamepads were enabled, unfocused gamepad input was disabled and the gamepad cursor was set to invisible. The inspected Steam settings did not establish an effective per-game override. [Steam Input can remap gamepad events](https://partner.steamgames.com/doc/features/steam_controller/legacy_mode?language=english). Confirm the active per-game setting before attributing a conflict to transport.

The restricted keyboard can affect any focused application, including chat. The receiver cannot detect PC focus, menu state or the active input mode. A keyboard shortcut while a stick is held could change input mode or cursor behavior. Actual [device discovery by libinput](https://wayland.freedesktop.org/libinput/doc/latest/device-configuration-via-udev.html) and the delay before a newly created keyboard is usable remain unverified. A mobile ACK alone cannot establish desktop input delivery.

The Phase 3.2 candidate passed 31 Android JVM tests and 18 Go tests, including TLS loopback in both PIN modes, a shared authenticated mobile vector, held-slot edges and simulated short writes. Race, strict pointer checking, vet, formatting, APK assembly and v2 signature verification passed. Lint reported zero errors and ten warnings. These automated checks preceded the separately authorized device trial.

### Phase 3.2 Galaxy A34 trial

**Partially validated on 2026-12-16.** The installed APK matched the local build by SHA-256. The app UID and trusted receiver identity were preserved. The phone paired by PIN with the Go receiver running with `-mobile` under temporary peer isolation.

[Actual controller screenshot from this trial](design/previews/phase-3.2-device.webp). This capture documents the interface, not proof of individual game actions.

**Maintainer observations in Terraria.** The maintainer approved the overall design, direct selection of all ten hotbar slots, full map, minimap and inventory opening. The stick navigated the inventory. Picking up and placing items still requires a left-click equivalent. Opening presents and boss bags requires a right-click equivalent in inventory. Pressing grapple worked. Directional drag aiming, pause and settings remain missing. Potion and buff effects remain unverified. See the [layout revisions](design/README.md#phase-32-device-feedback).

**Linux evdev observations.** The monitor counted 4,393 gamepad reports and 88 keyboard reports. Counts below are complete press/release pairs at the virtual devices. They do not measure successful game actions.

| Input | Observed pairs |
| --- | --- |
| Hotbar | Slot 1 × 12, 2 × 2, 3 × 1, 5 × 1, 9 × 2, 10 × 2 |
| Keyboard shortcuts | Grapple 6, heal 1, mana 2, buff 0, zoom out 12, zoom in 3 |
| Triggers and inventory | LT 16, RT 8, BAG 7 |
| Other gamepad buttons | Map 4, minimap 5, mount 1, interact 1, lock-on 2 |

The ten-slot result comes from the maintainer. The monitor recorded no pairs for slots 4, 6, 7 or 8. It observed movement with aim, movement with LT and movement with RT, plus aim without RT. It did not record LT and RT together or a slot held during movement, aiming or trigger use. Simultaneous movement, flight and attack remain unverified.

Every observed press had a matching release. The last sample had zero axes and no held keys or buttons. No SYN_DROPPED was reported. This does not establish lossless UDP delivery. The receiver and monitor exited, both virtual devices disappeared, TCP and UDP 45678 were free, the cleanup routine verified removal of the temporary firewall table and ADB was disconnected.

### Next authorized device trial

1. Recheck peer isolation, uinput permissions, the active profile and Steam Input. Use a safe world, close chat and keep Terraria focused.
2. Verify all ten top-row press/release pairs and visible slot changes. Repeat while moving and aiming. Compare evdev output with the game and check for mode switching.
3. Check dedicated grapple versus B in context, quick actions, mount, lock-on, both stick clicks, zoom and map styles. Compare Aim Only, combined use and independent use with opposing axes.
4. Verify short taps, long holds and simultaneous keyboard/gamepad release on Android focus loss, cancellation, disconnect and receiver stop. Recheck the classic layout separately. Inspect cleanup after the session.

## Phase 3.3 local navigation trial

The maintainer approved the Phase 3.2 visual direction on a Galaxy A34. The initial Phase 3.3 APK failed during startup because setup requested WindowInsetsController before installing its content. Codex corrected the ordering and reported a 491 ms cold launch on Galaxy A34 (Android 17), visible pairing UI, stable foreground process, 42 passing Android tests and no new crash observed. The maintainer subsequently paired and exercised both interfaces, reported the touchpad initially usable, and supplied device captures. The right-side position still feels too far inward; see [device feedback](design/README.md#phase-33-device-feedback). No individual inventory or chest action, simultaneous sustained flight, loss recovery or long-duration session has been independently confirmed in this trial. The following checklist remains open.

1. Check the active Terraria bindings, Steam Input profile and LAN peer isolation first. Use a safe world. The virtual mouse can affect any focused desktop application. Keep Terraria focused and stop the receiver before switching windows.
2. Pair with **Enable touchpad (-mouse)** and the matching PIN receiver. Check all four edges in immersive landscape, including the camera cutout, transient bars and both rotation directions. Test the ten hotbar slots.
3. BAG requests the existing Y action. **MOUSE** switches the phone locally without sending an inventory command. Use either order. On an already open chest or NPC panel, use MOUSE alone. **FIGHT** returns locally. Lift contacts before toggling BAG in navigation. The hand still sends gamepad B, whose meaning depends on the current profile and context.
4. Slide in the touchpad, lift and reposition. One logical unit gives three relative counts before desktop acceleration. Try single-cell corrections, long sweeps and both clicks. Hold LEFT with one thumb and move the cursor with the other. Try pickup, placement, swaps, transfers to the hotbar, equipment and crafting. Try RIGHT taps and holds on stacks, presents and bags. Check right-click on doors, chests, crafting stations and NPCs within reach.
5. Watch for gamepad prompts, hidden cursor, radial menus or focus changes after Y or B. The touchpad suppresses combat output and idle gamepad reports should stop. Check whether moving the pointer restores mouse interaction. Compare Steam Input profiles only with separate approval. Avoid inferring a network fault from menu behavior alone.
6. Switch modes while attacking, flying or dragging. Check release on cancellation, focus loss, stop, disconnect and fresh pairing. Check opposite movement and aim, stationary holds, dedicated jump, chevron flight, whip attacks, hook, quick actions and map controls in combat.

No game state is read. Terraria decides what clicks mean. Wheel, modifiers, text entry and directional hook dragging remain outside this revision.

## Phase 3.4 setup and rotation trial (pending)

**Maintainer approval:** the private Phase 3.4 build was exercised on the Galaxy A34. The maintainer approved the portrait setup and launcher icon, supplied three [actual captures](design/README.md#phase-34-setup-and-app-identity), and reported normal operation. Codex's earlier automated results were 42/42 Android tests on both build configurations, successful builds, valid signatures and 0 lint errors / 10 warnings. The implementation and captures are published on main. This is user-reported functional validation, not an independently recorded run of the instrumented startup/session script below. Retain the remaining formal checks for final regression.

On an authorized, unlocked Galaxy A34 with the private build installed and no active session, run `bash android/test-startup.sh` for cold startup. Use `bash android/test-startup.sh --session` for an interactive run with an isolated test receiver. The script checks geometry and process continuity. The session run also requires an Activity instance ID from dumpsys.

1. Inspect launcher cropping and portrait setup. Check keyboard scrolling, cutouts, large text, certificate editing, touchpad exclusion and explicit legacy opt-in. Avoid screenshots with pairing details.
2. Confirm rejection and a missing initial ACK stay in portrait. With a fresh PIN, verify both landscape directions without reconnecting. Check receiver continuity independently. A stable PID alone cannot establish this.
3. Check neutral output on focus loss, fresh touches on return and shutdown on backgrounding. Repeat with Back and receiver loss. Verify visible bars and portrait setup each time, then pair again.

## Phase 3.5 Galaxy A34 geometry and editor

On 2026-12-17 the Galaxy A34 reported a 2340 × 1080 PadView, a 75 px left cutout and hidden status/navigation bars. Mandatory gesture sources still reported 84 px at the top and 135 px at the right. Subtracting these gesture strips from the playable surface caused the recorded offset. The immersive canvas now reserves visible bars and the cutout. Drawing and touch use the same origin and scale.

The following centers come from visible sprite bounds in a real full-resolution screenshot of the official debug APK, divided by two for comparison. Pixel thresholds, sprite asymmetry and rounding limit precision to about one reference pixel.

| Control | Reference (1170 × 540) | A34 measurement |
| --- | --- | --- |
| MOVE | 221, 434 | 220.5, 433.5 |
| AIM | 990, 434 | 990, 433.5 |
| JUMP | 1096, 361 | 1096.5, 361.5 |
| BAG | 63, 25 | 63, 24.25 |

The device test used synthetic legacy input and a UDP sink bound to phone loopback. Both sticks produced axis changes. JUMP and BAG produced the expected button bits. Menu and editing traffic stayed neutral. Moving JUMP, resizing to 105%, saving, cancelling a later change, backgrounding during a draft, cold restart, reset, resume and disconnect were exercised. The saved target survived restart. The default was restored and the same Activity returned to portrait on disconnect.

The four-control trial excludes authenticated pairing and extended gameplay. Unit tests exercise the extended layout, mouse mode, scaling, conflicts, cancellation and shared wire vectors. Next, validate the official build with the isolated PIN receiver in both mobile and mouse modes. Check sustained two-thumb flight, hotbar selection, clicks, focus loss, receiver loss during editing and both landscape directions in a safe world.

## v0.0.1 release validation

Published on 2026-12-17 as an experimental pre-release from `e873ebf`. The maintainer approved Phase 3.5 functional behavior and reported successful desktop mouse use outside Terraria. Codex reported 51 Android and 21 Go tests passing, Go vet/race/checkptr, isolated source builds, valid v2/v3 APK signatures, lint with 0 errors and 11 warnings, and real nftables cleanup in an isolated namespace. Authenticated PIN pairing, ACK and loss neutralization were tested on loopback. Both distribution checksums passed on the maintainer's machine before upload. The release metadata and three assets were verified remotely. No new physical-device or gameplay tests were performed during publication.

The approved device installation was the debug build, not the release-signed APK. Full gameplay regression, release APK installation on physical hardware, and a complete live-LAN regression of the packaged receiver remain unverified. These checks are deferred; the pre-release is not presented as stable. Initial development is concluded.
