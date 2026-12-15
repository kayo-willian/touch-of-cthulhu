# Touch of Cthulhu | Development context

Last reviewed: 2026-12-15. Baseline audited: local 666f3ea, remote 95b0fec. This is a checkpoint, not a statement of the live Git state. Read [AGENTS.md](AGENTS.md) first.

## Current stage

Functional experimental prototype with partial real-device and in-game validation. Codex CLI completed a read-only local/remote audit on 2026-12-15. Findings below are consolidated from that report, the recorded gameplay tests and repository source; no new hardware tests were performed when creating this checkpoint.

The audit found 18 identical tracked files shared by both trees and one remote-only documentation commit (mobile controls research). The local tree was clean at audit time. Recheck before pulling or editing.

## Working environment (dated observations)

- Local repository: `~/Projects/touch-of-cthulhu`, main branch. Fedora Workstation 45, linux/amd64, kernel 7.3.8-300.fc45 at audit time; Core i7-3770, GNOME/Wayland, 1366x768 display at approximately 60 Hz.
- Android test device: Galaxy A34, Termux, wireless ADB, 5 GHz Wi-Fi in previous tests. No compatible USB cable available for testing at the checkpoint.
- Observed tools: Go 1.27.5, Rust/Cargo 1.100.0, Python 3.15.2, JDK 25, Gradle 9.3.1, AGP 9.1.1, SDK platform 36, Build Tools 36.0.0, Platform Tools 37.0.3. Confirm current versions instead of assuming.
- Android SDK: `~/Android/Sdk`; local Gradle executable: `~/.local/opt/gradle-9.3.1/bin/gradle`. Gradle was not on PATH during the audit. The SDK ADB and Fedora-packaged ADB coexist.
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
| 04 combined AIM + USE | Build reported successful in 23 s; local APK contains matching strings per audit. ADB reported no devices/emulators found; installation and gameplay remain pending |

The Python sender polls ACKs during sending and closes without a dedicated final drain. An absent final ACK may be a measurement artifact, not demonstrated network loss. The Go/Rust figures do not establish either language's superiority, one-way delay or touch-to-display latency.

Raw evdev and Steam tester observations establish right-stick axis delivery and return to neutral in earlier tests; actual directional aiming in Terraria is unresolved. Inventory opens but is not comfortably navigable. UI scale was corrected from approximately 0.489 to 1.0 in local game settings.

## Active implementation

- Kotlin: `android/app/src/main/java/io/github/kayowillian/touchofcthulhu/MainActivity.kt`. Native Canvas and MotionEvent, immutable PadState, AtomicReference, semaphore and dedicated UDP sender.
- Go: `experiments/04-manual-controller/receiver.go`. Single-peer UDP receiver and virtual gamepad.
- Current app shows MOVE, AIM + USE, JUMP and BAG on black landscape canvas. Right stick engages RT at 20% radial travel and releases at or below 15%, or on release/cancel. This behavior has not yet been tested in-game.
- Experimental manual format: 30 bytes, big-endian, UDP 45678. Token 16 bytes, sequence uint32, LX/LY/RX/RY int16 each, button mask uint16. Bits 0/1/2 map to LT/RT/Y. No ACK or version field. Nominal watchdog 150 ms, peer expiry about 2 s, idle sender wait 8 ms (not a guaranteed 125 Hz rate).
- Earlier 23-byte format is incompatible; see [protocol PoC](docs/protocol-poc.md) and [manual experiment](experiments/04-manual-controller/README.md).

## Known gameplay bindings

The audit confirmed the active Custom profile at that time. Reinspect before testing.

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
| H01 | FedoraWorkstation zone allowed broad TCP/UDP high-port ranges including UDP 45678. A narrow allow rule alone was insufficient to restrict peer access. | Local audit finding; verify effective policy before live receiver tests |
| H02 | Steam udev uaccess rule and ACL allowed current user write access to /dev/uinput. | Check real unprivileged creation when authorized; avoid sudo by default |
| H03 | Plaintext token lacks production cryptographic authentication/integrity. | Experimental limitation; no untrusted deployment |
| H04 | Latest-state-only Kotlin publication can erase fast press/release pairs. | Confirmed by source inspection; preserve discrete transitions |
| H05 | A stalled UI can leave sender retransmitting stale non-neutral state, satisfying network watchdog. | Code-derived risk; separate UI health from transport |
| H06 | Go emits individual SYN_REPORTs for each axis/button change. | Confirmed by source; group logical frames |
| H07 | Pointer-to-uintptr conversion through ioctl helper needs Go memory-safety review. | Code-derived risk; no observed corruption |
| H08 | In-game directional aim not validated. | Next controlled gameplay investigation |
| H09 | Gameplay and inventory mappings differ. | Need explicit UI navigation/confirm/cancel |
| H10 | Separate movement, jump and aim require three contacts for simultaneous flight/combat. | Need configurable two-thumb jump/flight gesture |

Additional work: session-specific error callbacks, pause handling, bounded rate and queues, partial-write neutralization, ABI/build-tag checks, named constants and gofmt, safer initialization, explicit connection state, joystick initial-touch ergonomics, safe areas, Gradle Wrapper, build identity, unit tests and CI. Do not infer a performance bottleneck without measurement.

## Next work package

1. Synchronize safely after checking the working tree and remote head. Preserve user changes.
2. Codex CLI should inspect effective network restrictions and uinput ACL, propose any required changes, and obtain authorization before system/device changes. Use least privilege. Do not start a network receiver until the intended test scope is safe.
3. Reconnect wireless ADB with the current endpoint shown on the phone's Wireless debugging main screen (not the pairing port). Verify with adb devices; rebuild the current revision and install only with task authorization. Record commit/build identity and actual installation outcome.
4. In a safe world with the existing Custom profile, test an easily observable directional item in eight directions, then whips, opposite movement/aim, sustained flight, and release. If aim fails, change one variable at a time: visible cursor, Smart Cursor, per-game Steam Input and item behavior. Consider SDL-level diagnostics if necessary. Do not substitute mouse emulation prematurely.
5. Address H04-H07 and related reliability risks with focused tests before expanding live tests; design a safe neutralization strategy. Test in-game after changes.
6. Evolve original mobile-inspired visuals and two-thumb ergonomics alongside reliable gameplay. Implement configurable jump/flight, aim-only mode, hotbar, native lock-on, quick actions, explicit inventory navigation, then layout editor, radial and sliding gestures.
7. Develop TOCP requirements as gameplay and reliability needs emerge. Reserve a dedicated protocol/ specification and networking section. Evaluate continuous analog snapshots plus identifiable discrete actions, versioning, sessions, replay protection and established security (e.g. DTLS as a candidate, not a selected design). Add shared test vectors, synthetic capture examples, performance methodology and Wireshark decoding.
8. Build independent Rust toc-diagnostics incrementally: offline decoding/conformance, then sequence metrics, structured reports, evdev and benchmarks as justified. No second production receiver. USB, long-duration testing and boss acceptance remain future validation.

## Testing and open decisions

- Kotlin: normalization, hysteresis, pointer lifecycle, cancellation, fast transitions, UI responsiveness, reconnection.
- Go: decoder bounds, invalid packets, modular sequence wrap, peer ownership, watchdog, grouped output and partial failures with fake output.
- Cross-language: common vectors; invalid input and bounded fuzzing in isolated tests.
- Network: count sent, received, accepted, discarded and applied states separately; report RTT distributions and intervals without equating them to end-to-end latency.
- Open decisions: fixed vs dynamic aim origin, center-crossing behavior, jump gesture, inventory synchronization, logical-vs-physical action representation, pairing and security, supported platforms. Do not treat suggestions as frozen requirements.

## Agent workflow

ChatGPT and Codex CLI are both active project collaborators. Codex should handle substantial local implementation, build/test work and general development assistance when assigned, independently review changes and flag contradictions. ChatGPT can implement remote changes, review and coordinate. Neither agent should duplicate unfinished work or claim access to the other's runtime. The maintainer validates gameplay and approves scope changes.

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
