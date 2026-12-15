# Touch of Cthulhu | Development context

Last reviewed: 2026-12-15. Current checkpoint: branch `feature/pin-pairing` at `ee2ae67` with uncommitted PIN completion changes; `origin/main` at `8d40d7e`. This is a checkpoint, not a statement of the live Git state. Read [AGENTS.md](AGENTS.md) first.

## Current stage

Phase 1 completed on 2026-12-15 at `be012ef`. The maintainer approved the [session results](docs/validation.md#experiment-04-phase-1-2026-12-15), including combined AIM + USE in Terraria. The Phase 2 changes started from that clean commit, verified against GitHub. Codex reported five passing Go tests and thirteen Kotlin tests. The build was installed and exercised on hardware. See the [Phase 2 record](docs/validation.md#experiment-04-phase-2-2026-12-15). The maintainer subsequently pushed the Phase 2 commits through `4f7dbfb`. Independent full patch review was not established.

## Working environment (dated observations)

- Local repository: `~/Projects/touch-of-cthulhu`, main branch. Fedora Workstation 45, linux/amd64, kernel 7.3.8-300.fc45 at audit time; Core i7-3770, GNOME/Wayland, 1366x768 display at approximately 60 Hz.
- Android test device: Galaxy A34, Termux, wireless ADB, 5 GHz Wi-Fi in previous tests. No compatible USB cable available for testing at the checkpoint.
- Observed tools: Go 1.27.5, Rust/Cargo 1.100.0, Python 3.15.2, JDK 25, Gradle 9.3.1, AGP 9.1.1, SDK platform 36, Build Tools 36.0.0, Platform Tools 37.0.3. Confirm current versions instead of assuming.
- Android SDK: `~/Android/Sdk`; local Gradle executable: `~/.local/opt/gradle-9.3.1/bin/gradle`. Gradle was still outside PATH during Phase 2. The SDK ADB and Fedora-packaged ADB coexist.
- Terraria installed metadata: 1.4.6.2, FNA 26.3.0.0 and bundled SDL3. Runtime-loaded libraries and the per-game Steam Input path are unverified.
- Local Terraria configuration directory: `~/.local/share/Terraria/`. Read relevant settings only; back up before authorized edits. Never publish full personal configuration.

## Evidence and experiments

| Experiment | Recorded result |
| --- | --- |
| 01 Go/uinput | Steam recognized virtual Xbox 360 controller; Terraria movement confirmed |
| 02 Go + Python/Termux UDP | 1,334/1,335 matching ACKs; observed median RTT 8.67 ms; movement confirmed |
| 03 Rust UDP | 1,353/1,354 matching ACKs; observed median RTT 8.68 ms; equivalent in-game validation not established |
| 04 Kotlin + Go manual | Initial APK installed wirelessly; movement, separate USE, inventory opening, multitouch and release reported working |
| 04 jump revision | LT replaced A; jump and sustained wing flight confirmed in Journey mode |
| 04 combined AIM + USE | After an earlier ADB failure, the rebuilt APK installed over wireless ADB. SHA-256 matched on the A34. Maintainer reported successful use in Terraria |

The Python sender polls ACKs during sending and closes without a dedicated final drain. An absent final ACK may be a measurement artifact, not demonstrated network loss. The Go/Rust figures do not establish either language's superiority, one-way delay or touch-to-display latency.

Phase 1 ran without sudo. Evdev showed all eight aim sectors with RT, opposite movement and aim, 59 RT presses and releases, 71 LT activations and neutral axes at the end. Simultaneous LT + RT was not observed in the sampled states. The gameplay report does not certify every direction, item or flight combination.

The temporary nftables chain counted 31,262 phone matches and one discarded local probe. The receiver stopped, the virtual joystick disappeared, the port was released, the temporary table was removed and ADB was disconnected. Restore effective peer isolation before another live run. The original firewall allows a broad UDP range.

Inventory opens but is not comfortably navigable. UI scale was corrected from approximately 0.489 to 1.0 in local game settings.

## Active implementation

- Kotlin: `android/app/src/main/java/io/github/kayowillian/touchofcthulhu/MainActivity.kt`. Native Canvas, MotionEvent, view heartbeat and dedicated UDP sender. Adjacent `InputBuffer.kt` handles immutable states, ordered button transitions, cancellation and big-endian encoding.
- Go: `experiments/04-manual-controller/receiver.go`. Single-peer UDP receiver and virtual gamepad.
- Current app shows MOVE, AIM + USE, JUMP and BAG on black landscape canvas. Right stick engages RT at 20% radial travel and releases at or below 15%, or on release/cancel. The Phase 1 maintainer report applies to the previous sender and receiver.
- Experimental manual format: 30 bytes, big-endian, UDP 45678. Token 16 bytes, sequence uint32, LX/LY/RX/RY int16 each, button mask uint16. Bits 0/1/2 map to LT/RT/Y. No ACK or version field. Nominal watchdog 150 ms, peer expiry about 2 s, idle sender wait 8 ms (not a guaranteed 125 Hz rate).
- Earlier 23-byte format is incompatible; see [protocol PoC](docs/protocol-poc.md) and [manual experiment](experiments/04-manual-controller/README.md).

## Known gameplay bindings

The Custom profile was reconfirmed before Phase 1. Reinspect before testing.

| Action | Gameplay | Gamepad UI |
| --- | --- | --- |
| Primary use / confirm | RT | A |
| Secondary use | B | LB |
| Movement / navigation | Left stick | Left stick / D-pad |
| Jump | LT | No direct binding found |
| Inventory | Y | B or Y |
| Hotbar previous/next | LB/RB | LT/RT |
| Smart Select | Right stick click | Back |
| Smart Cursor | Left stick click | RB |
| Grapple | B | X |
| Mount | A | Right stick click |
| Lock-on | X | Not mapped |

Right-stick profile deadzones were zero. InvisibleCursorForGamepad and SmartCursorToggle were true. None proves the cause of ineffective aiming. Current UI mode lacks A and RT may change hotbar selection in inventory. Future explicit navigation mode needs a user-accessible resynchronization mechanism because opening/closing may be ignored by the game.

## Audit backlog and priorities

| ID | Finding | Status |
| --- | --- | --- |
| H01 | FedoraWorkstation zone allowed broad TCP/UDP high-port ranges including UDP 45678. A narrow allow rule alone was insufficient to restrict peer access. | Mitigated temporarily in both sessions. Repeat the isolation check before each live run |
| H02 | Steam udev uaccess rule and ACL allowed current user write access to /dev/uinput. | Confirmed unprivileged gamepad creation in both phases. Recheck ACL each session |
| H03 | Plaintext token lacks production cryptographic authentication/integrity. | Experimental limitation; no untrusted deployment |
| H04 | Latest-state-only Kotlin publication can erase fast press/release pairs. | All attempted BAG toggles reported successful. No per-tap correlation or guarantee for briefer inputs |
| H05 | A stalled UI can leave sender retransmitting stale non-neutral state, satisfying network watchdog. | Local fix with independent UI heartbeat and stale gesture reset. Real UI stall test pending |
| H06 | Go emits individual SYN_REPORTs for each axis/button change. | Grouped reports observed on hardware. Partial write recovery tested with a fake writer |
| H07 | Pointer-to-uintptr conversion through ioctl helper needs Go memory-safety review. | Typed setup arguments converted only in syscall.Syscall. Gamepad creation succeeded with the revised calls |
| H08 | Combined AIM + USE needed gameplay validation. | Positive reports in both phases. Individual directions verified at evdev only |
| H09 | Gameplay and inventory mappings differ. | Need explicit UI navigation/confirm/cancel |
| H10 | Separate movement, jump and aim require three contacts for simultaneous flight/combat. | Need configurable two-thumb jump/flight gesture |

## Phase 2 local implementation (2026-12-15)

- H04/H05. A FIFO holds at most 32 button-mask transitions. Pure axis changes update the latest state. At 100 ms of queued age, overflow or a 150 ms UI heartbeat gap, pending work is discarded and output returns to neutral. A 32 ms main-thread heartbeat keeps a stationary hold valid. Reset clears pointer ownership and rejects old gestures. The limits are provisional. Sender shutdown attempts three neutral datagrams, including after a send failure.
- H06/H07. The receiver validates its bind address and opens the UDP socket before creating uinput. One write contains the entire changed frame. On a short or failed write, the receiver exits and attempts a full neutral frame before device destruction. A persistent write failure can still prevent neutralization. The Go pointer conversion now follows [unsafe.Pointer rule 4](https://pkg.go.dev/unsafe#Pointer).
- The layout, hysteresis, button assignments and 30-byte packet remain unchanged. Both suites use `experiments/04-manual-controller/testdata/manual-state.hex`. JUnit 4.13.2 is a test-only dependency. No production dependency was added.
- Baseline artifacts were preserved locally under ignored `build/phase1/` before rebuilding the default outputs. See the [validation record](docs/validation.md#experiment-04-phase-1-2026-12-15) for baseline hashes. The unchanged version code alone cannot identify which build is installed.

### Local verification

From the repository root, the following checks passed on 2026-12-15. Go ran five tests, also repeated with the race detector and strict pointer checking. Go vet reported no issues and gofmt listed no files. Thirteen Kotlin JVM tests passed with no skips. Gradle executed 49 tasks in 47 seconds. Android lint reported zero errors and nine warnings. The build also warned about SDK XML compatibility and deprecated back handling. APK v2 signature verification passed.

```sh
(
  cd experiments/04-manual-controller
  gofmt -l receiver.go receiver_test.go
  go vet receiver.go receiver_test.go
  go test -count=1 -v receiver.go receiver_test.go
  go test -race -gcflags=all=-d=checkptr=2 -count=1 receiver.go receiver_test.go
  go build -o ../../build/toc-manual receiver.go
)
(
  cd android
  ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon --rerun-tasks :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --continue
)
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose android/app/build/outputs/apk/debug/app-debug.apk
git diff --check
```

The initial Gradle run resolved test and lint dependencies online. Offline reproduction requires a populated cache. Tests used a simulated clock, sender and output writer. These automated checks preceded the separate hardware session below.

| Local Phase 2 artifact | SHA-256 |
| --- | --- |
| Go receiver | `9fef1df83663ec6e1a831e67ac1e93ba005579808cec494b67f3bde96fc22a34` |
| Debug APK | `6e09cb2f7e9040aa7820c3ee43748cc92f4165e20e3c5a12f4a757c9a6de2672` |

## Phase 2 hardware regression

Source commits `4b87054` and `685937b` match the reviewed implementation. The APK hash above matched the installed base APK. Linux recorded 24 complete Y pairs, 46 LT pairs and five RT pairs, eight aim sectors with RT and movement opposite to aim. There was no LT + RT overlap in the observed reports. The maintainer reported that every attempted BAG tap toggled the inventory, JUMP and AIM + USE worked and no input stuck. No independent in-game count was recorded. The last state was neutral. Temporary protection was removed after shutdown. Recheck isolation before another receiver run.

## ChatGPT handoff: Phase 3 and pairing (2026-12-15)

Codex is temporarily closed because its five-hour quota is low. ChatGPT is coordinating the next work; do not assume parallel local implementation. The maintainer requested that every meaningful decision and implementation be recorded here before Codex resumes.

- Phase 2 is the working baseline. Preserve the existing layout as a fallback, the input buffer, grouped evdev reports, watchdogs and the 30-byte experimental format for the first layout work.
- Codex completed a mobile design research report at the maintainer's local `~/Downloads/toc-mobile-design.md` (reported 7,253 words and 39 references). ChatGPT reviewed the provided report and checked relevant Go decoder and Kotlin buffer code at `ca01232`; the external references were not all independently revalidated. The report is a proposal, not an implemented or tested layout. Do not publish private local artifacts indiscriminately.
- The maintainer approved the mobile layout concept: see [design direction](docs/design/README.md), intended image `docs/design/mobile-layout-v1.png`. Verify the PNG exists on the actual branch. Preserve the independent hand logo, wordmark and concise themed public README.
- First gameplay changes: height-scaled anchored layout respecting safe insets, upper-outer jump, original pixel-style controls, opt-in left-thumb swipe/hold LT while moving, and Aim Only / Aim + Use. Keep unsupported buttons hidden; no simulated live inventory. Validate simultaneous LT/RT and opposing axes, stationary holds, cancellation and rotation on the A34. Exact geometry and thresholds remain proposed pending device trials.
- **New maintainer priority: replace manual entry of the 32-character temporary token with a six-digit PIN as early as practicable. QR code is a later option.** Pairing is a separate workstream, not permission to weaken authentication. See [pairing requirements](docs/pairing.md). Keep the existing token path until the new path is implemented, reviewed and validated; do not silently fall back to a weaker mode. That was the pre-implementation checkpoint; see the subsequent PIN handoff.

## PIN pairing implementation handoff (2026-12-15)

ChatGPT implemented the experimental candidate on [feature/pin-pairing](https://github.com/kayo-willian/touch-of-cthulhu/tree/feature/pin-pairing), based on main `e135b46`. Source and test documentation checkpoint: `0e8e98b7a857`. Main remains the working Phase 2 baseline; do not merge until the full build and hardware regression have been reviewed. No Codex tasks were issued. No local device, firewall, or uinput changes were made.

- Selected a dependency-free transitional design: pre-provision the exact receiver certificate SHA-256 fingerprint once, then authenticate the six-digit PIN over pinned TLS 1.3 on TCP 45678. This is not PIN-only first trust or PAKE; QR and PAKE remain future options. Provision via trusted ADB or manual copy, retain identity outside repository. The app remembers the fingerprint, not the PIN. Five total accepted TCP attempts and a 120-second single-use window.
- Fresh random 32-byte session key delivered only inside TLS; incompatible experimental 54-byte UDP input (TOC1, uint64 sequence, four axes, button mask, HMAC-SHA256). Same three mapped buttons and Phase 2 InputBuffer/gamepad implementation. Session binds to authenticated source IP and first neutral UDP source port. Non-increasing sequence and wrong HMAC are rejected; watchdog remains 150 ms nominal, PIN session ends after 2 s inactivity. Datagram content is authenticated, not encrypted. Delayed previously unreceived packets, ongoing authenticated liveness/ACK and detailed disconnect UI are open limitations.
- Files: `experiments/04-manual-controller/{receiver.go,pairing.go,pairing_test.go,testdata/pin-state.hex}`, Android `{MainActivity.kt,PinPairing.kt}` and `PinPairingTest.kt`. Updated feature branch AGENTS.md, manual experiment README and [pairing design/setup](https://github.com/kayo-willian/touch-of-cthulhu/blob/feature/pin-pairing/docs/pairing.md). Explicit legacy mode on both ends remains available.
- Correction 2026-12-15 (OpenCode): the isolated results in this bullet were reported by ChatGPT and were not independently reproduced by OpenCode. They are kept as reported evidence. The tests actually executed by OpenCode on the current branch are recorded in "Completed task: PIN completion" and docs/pairing.md.
- Actual isolated evidence (as reported by ChatGPT): blob-verified pairing.go and pairing_test.go with matching minimal state type passed four Go tests, race detector and vet (Go 1.23.2). Blob-verified PinPairing.kt and InputBuffer.kt compiled in Kotlin 1.9.0/JDK 21 using a standalone harness. Shared HMAC vector matched; actual Go/Kotlin TLS loopback rejected bad certificate and PIN, then authenticated a valid PIN and decoded a Kotlin UDP packet. Test file was formatted after checks; only whitespace changes. No full receiver build, Android Gradle/JUnit build, hardware integration or gameplay claim.
- Next: on a clean local tree fetch and check out the feature branch, run full Go tests/build and Android test/assemble/lint using the commands in its pairing.md. Review source diff, including lifecycle and bounds. Before any authorized live run restrict BOTH TCP and UDP 45678 to the intended peer, provision identity, install debug APK and validate pairing and Phase 2 regressions. Confirm disconnect behavior and consider initial authenticated UDP ACK prior to merge. No mobile geometry/gesture changes yet. Do not spend Codex quota before the maintainer resumes it.

## Next work package

1. Prioritize PIN pairing design and the Terraria Mobile control layout, appearance and gestures with independently drawn artwork. Focus on inventory navigation and two-thumb movement, flight and directional use. Preserve the validated bindings as a baseline.
2. Keep manual inventory mode recoverable when game and controller diverge. The controller cannot infer live inventory state. Compare intended input, evdev reports and visible gameplay separately for short taps and simultaneous controls.
3. Keep UI stall and output failure simulation distinct from device evidence. Recheck focus loss, long holds and disconnect with maintainer participation when authorized.
4. Develop TOCP requirements as gameplay and reliability needs emerge. Reserve a dedicated protocol/ specification and networking section. Evaluate continuous analog snapshots plus identifiable discrete actions, versioning, sessions, replay protection and established security (e.g. DTLS as a candidate, not a selected design). Add shared test vectors, synthetic capture examples, performance methodology and Wireshark decoding.
5. Build independent Rust toc-diagnostics incrementally: offline decoding/conformance, then sequence metrics, structured reports, evdev and benchmarks as justified. No second production receiver. USB, long-duration testing and boss acceptance remain future validation.

## Testing and open decisions

- Kotlin: normalization, hysteresis, pointer lifecycle, cancellation, fast transitions, UI responsiveness, reconnection.
- Go: decoder bounds, invalid packets, modular sequence wrap, peer ownership, watchdog, grouped output and partial failures with fake output.
- Cross-language: common vectors; invalid input and bounded fuzzing in isolated tests.
- Network: count sent, received, accepted, discarded and applied states separately; report RTT distributions and intervals without equating them to end-to-end latency.
- Open decisions: fixed vs dynamic aim origin, center-crossing behavior, jump gesture, inventory synchronization, logical-vs-physical action representation, pairing implementation and security (PIN-first UX selected; security mechanism open), supported platforms. Do not treat suggestions as frozen requirements.

## Shared agent policy (2026-12-15)

The maintainer approved Ponytail as the default engineering approach for ChatGPT, Codex and OpenCode (including all subagents). Follow the simplicity section in [AGENTS.md](AGENTS.md); it is the shared source of truth, not a new runtime dependency. OpenCode's read-only multiagent trial reported successful delegation and consolidation on local main `f35ab05`; it did not test or review the PIN feature branch. Prefer focused next tasks, minimal complete changes and evidence-based reviews. No changes to application code or local agent configuration were made for this policy.

## Completed task: PIN completion (2026-12-15, uncommitted)

Owner: OpenCode (Savant orchestrating DeepSeek implementation and Iceman independent review). Branch `feature/pin-pairing`, base `ee2ae67`. All work below is in the working tree only: no commits or pushes. Do not discard it.

- Implemented an authenticated 44-byte UDP ACK (`TOCA`, confirmed uint64 sequence, HMAC-SHA256 over 12 bytes) sent only to the fixed authenticated peer after a datagram is accepted and applied. The Android sender validates it on a reader thread and requires a strictly increasing nonzero sequence, so repeated or old ACKs cannot renew liveness. The control appears only after the first authenticated ACK, with neutral states retransmitted every 8 ms during confirmation. The initial ACK deadline is 5 s; the active session keeps 2 s.
- Shutdown: `Sender.stop()` no longer joins threads or closes the UDP socket on the UI thread. It clears `running` under the state lock, closes only the pairing socket to unblock TLS, and resets; the worker leaves `transmitWhile`, attempts its final neutral states, and the `use` block closes the socket afterwards. `update`/`heartbeat` are gated by `running`. `onPause` stops the sender and returns to setup. The receiver watchdog remains the fallback.
- Clear TLS 1.3 messages: API 29+ gate, unavailable provider, untrusted certificate/fingerprint, rejected PIN, unreachable receiver and handshake timeout.
- `exchangePIN` checks the pairing window before generating or sending the session key. Fingerprint precedence now uses the most recent valid identity (provisioned file modification time versus the time the saved value was validated), so an old file cannot overwrite a later validated identity; `ReceiverTrust` still rejects unknown certificates at handshake time.
- Receiver session logic was extracted into `pinReceiver.accept` and `watchdogDue` and tested. The initial UDP phase expires after 5 s without the first authenticated datagram, which removes the previous "paired but never sends UDP" hang; the 150 ms watchdog and 2 s active-session timeout are preserved, and legacy behavior is unchanged.
- Iceman review findings were verified before action in both rounds. Round 1: fixed the missing ACK sequence check and the UI-thread joins; legacy watchdog behavior was confirmed unchanged. Round 2 (level 3, focused on changed code): fixed the initial-retransmission loop lacking its own 5 s deadline; locked the fingerprint tie-break rule with a test and documented the timestamp limitation; corrected the 5 s documentation.
- Actual local results on 2026-12-15: 12 Go tests passed, also with the race detector; gofmt and vet clean; Go build OK. Gradle `--offline --rerun-tasks :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` succeeded (49 tasks): 13 `InputBufferTest` + 6 `PinPairingTest`, zero failures; lint 10 warnings, 0 errors; signed debug APK SHA-256 `aa3d39d8b387855fc5cb6871f7c7af6ce4f4bfb061502aa83f3c01076b49e0b0`.
- Status 2026-12-15: the maintainer approved this implementation for the next validation step, with no merge or push. The concise report and the full patch against `ee2ae67`, exported for ChatGPT review, were updated after the final corrections.
- Not done: no device install, firewall change, hardware pairing or gameplay regression. Next task: after effective TCP+UDP 45678 peer isolation, install the debug APK, provision the certificate fingerprint, validate PIN success/rejection/expiry, disconnect detection, pause cleanup and Phase 2 gameplay regressions on the A34; then review and commit the branch.

## Agent workflow

ChatGPT coordinates with the maintainer. Codex is the primary local executor; OpenCode is the fallback when Codex is unavailable. Savant coordinates DeepSeek for implementation and Iceman for focused independent reviews. Only one implementation owner at a time. Update this file before switching executors, including interrupted work, actual branch/base, local changes, test evidence, risks and next action. See [AI workflow](docs/ai-workflow.md). The maintainer approves scope and hardware validation.

Each handoff should state the current base commit, task, relevant files, constraints, tests, actual results and remaining blockers. Update this checkpoint after meaningful work. Keep full private audit reports and local credentials out of the public repository. Historical evidence belongs in experiment documentation; public project status belongs in README.md.

## References

- [Agent guidelines](AGENTS.md)
- [Public project status](README.md)
- [Scope](docs/scope.md)
- [Validation](docs/validation.md)
- [Initial protocol](docs/protocol-poc.md)
- [Rust experiment](experiments/03-rust-receiver/README.md)
- [Manual controller](experiments/04-manual-controller/README.md)
- [Mobile control research](docs/mobile-controls-research.md)
