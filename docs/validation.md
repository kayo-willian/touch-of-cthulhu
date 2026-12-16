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
