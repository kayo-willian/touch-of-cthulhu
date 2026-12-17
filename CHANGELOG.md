**English** | [Português brasileiro](docs/pt-BR/CHANGELOG.md)

# Changelog

This development log records completed work, evidence and pending integration. No stable release or normative TOCP version is implied.

## v0.0.1 — Initial experimental release (2026-12-17)

- Published the signed Android APK, GNU/Linux amd64 archive and SHA256SUMS from source commit `e873ebf` as a [pre-release](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1).
- Reported 51 Android and 21 Go tests passing, successful isolated builds, signature verification, and loopback authenticated pairing and neutralization checks. The maintainer verified both artifact checksums before uploading.
- Full gameplay regression and installation of the release-signed APK on a physical phone remain pending. Initial development is concluded without a stable-release claim.

- Phase 3.5 adds local layout editing and texture import and corrects landscape alignment. The maintainer approved gameplay on Galaxy A34 and tested desktop mouse control outside Terraria.
- Moved the Go receiver, tests and vectors to receiver/. Added per-user installation, the toc command and signed Android and Linux packaging.

## Unreleased (2026-12-16)

### Phase 3.4 Setup Interface and App Identity

- Added portrait connection setup, automatic landscape controls after successful pairing, and return to portrait setup on disconnect.
- Redesigned the native connection UI with the original hand logo, a dark palette, Linux PC IPv4 wording and collapsed advanced settings.
- Added adaptive and fallback launcher icons using the original branding asset. Existing combat/mouse design, TOCP, Go receiver and cryptography remain unchanged.
- Codex reported 42/42 Android tests for both public and private builds, valid APK signatures and lint with 0 errors and 10 warnings. The maintainer subsequently approved the appearance and reported normal operation on Galaxy A34.
- Published the implementation in `692b7fc` and three original device captures in `2b8e9a1`. No APK distributed. Final instrumented lifecycle and gameplay regression remains outstanding.

### Repository organization

- Retained public GPL-3.0 source and technical documentation as a personal project.
- Removed community participation documents, public reporting invitations and issue/pull request templates. Consolidated technical security and accessibility requirements into pairing and mobile design documentation.

### Phase 3.3 Inventory and World Interaction

- Added explicit FIGHT/MOUSE switching, relative touchpad and independent left/right mouse clicks and holds. BAG remains a separate command; the phone does not read game state.
- Added opt-in uinput mouse and 64-byte authenticated TOC3 snapshots with cumulative motion, bounded acknowledged button transitions and neutralization. Earlier PIN and legacy formats remain explicit.
- Corrected Android startup ordering after a real-device WindowInsetsController crash and added a startup smoke test. The subsequent Galaxy A34 trial showed both interfaces and the maintainer reported a usable initial experience. Right-side alignment, detailed inventory actions and sustained combat remain open.
- Reported checks: 42 Android tests, 21 Go tests, race/checkptr, vet, signed public/private builds and lint (0 errors, 10 warnings). The startup fix was separately tested on the A34. No stable release claim.
- Consolidated the mobile development history, documented the public contribution backlog and added case-insensitive confirmation to the isolated session helper. Replaced the reconstructed previews with the maintainer's actual Galaxy A34 screenshots from `68bbf0b`. Screenshots show the optional local theme; no APK or extracted theme resources were published.

### Phase 3.2 revised mobile candidate

- Reworked the hotbar into descending two-column rows (10/9 through 2/1), added local selection feedback, revised stick geometry and experimental chevron-start flight. The maintainer approved the visual direction. Full combat and exact device positioning remain open.

### Phase 3.2 initial candidate

- Added a [two-column hotbar and expanded controls](docs/design/README.md#phase-32-preview), Aim Only and independent item use. Numbered slots show local touch feedback.
- Added an opt-in restricted uinput keyboard alongside the gamepad. Mobile PIN uses the `-mobile` receiver flag and one extra authenticated byte. The classic and legacy paths keep their original formats.
- Verified simulated output and release, including partial failures. [Real-device mixed input testing](docs/validation.md#phase-32-binding-checks) is pending.

### Phase 3.1 Mobile Experience

- Made the mobile layout the Android default. Added original pixel-style controls, touch feedback, safe-area positioning and a classic layout option at connection time.
- Kept MOVE, AIM + USE, JUMP and BAG, their bindings, pairing, transport and input release behavior unchanged.
- The maintainer approved the appearance, control placement, initial ergonomics and operation of all four controls on the Galaxy A34. See the [Android screenshot](docs/design/previews/terramobile.png) and [test record](docs/validation.md#phase-31-mobile-experience-2026-12-16).
- Documented [future improvements](docs/design/README.md#future-improvements) for customization, inventory, chest interaction and contextual controls.

## Unreleased — 2026-12-15

### End-of-day checkpoint

The Android controller now has a working experimental PIN-pairing candidate. The maintainer confirmed correct PIN pairing, normal Terraria controls, disconnection on Android Home and return to setup after receiver shutdown on a real Galaxy A34/Fedora system. Mobile Experience is the next product work package.

**Publication status:** the maintainer committed and pushed the tested PIN candidate as `eeed01a` (10 files changed, 538 insertions, 73 deletions). Pull request [#1](https://github.com/kayo-willian/touch-of-cthulhu/pull/1) merged it into main at `a93bd0c`. Shared documentation was reconciled with main before merge, preserving the skills and changelog. The Kotlin and Go input/pairing sources, pairing tests and both PIN test vectors were checked against the tested commit by Git blob SHA and matched. Personal OpenCode configuration was not committed. No new phone tests were performed after integration.

### Added: controller foundation and experiments

- Established the independent Android touchscreen peripheral for vanilla Terraria on GNU/Linux, without game streaming, mandatory mods or Android root.
- Go/uinput virtual Xbox-compatible gamepad recognized by Steam; movement tested in Terraria. Python/Termux UDP and independent Rust receiver experiments provided preliminary transport evidence.
- Native Kotlin landscape controller with two analog sticks, movement, combined AIM + USE, JUMP and BAG. Corrected jump from A to LT; sustained wing flight was observed in earlier gameplay. Right-stick RT activation uses 20% engagement and 15% release hysteresis.
- Named the experimental application-layer transport Touch of Cthulhu Protocol (TOCP); documented historical 23-byte and 30-byte formats separately. Kotlin/Go remain the production direction; Rust diagnostics are planned, Python remains auxiliary.
- Earlier UDP RTT observations: Go/Python 8.67 ms median and Rust 8.68 ms median. Matching ACK counts were 1,334/1,335 and 1,353/1,354 respectively. The final ACK may not have been drained; this does not establish packet loss, one-way latency, end-to-end latency or a language performance advantage.

### Changed: Phase 1 and Phase 2 reliability

- Completed combined AIM + USE validation at `be012ef`. Preserved separate movement/aim axes and existing LT/RT/Y mapping.
- Implemented a bounded FIFO of 32 button-mask transitions, latest continuous axis state, 100 ms queued-age limit, 32 ms UI heartbeat and 150 ms UI-staleness neutralization. Reset cancels old touch ownership; shutdown attempts three neutral datagrams.
- Grouped related Linux input changes into one SYN_REPORT; improved partial-write failure handling and typed ioctl pointer conversion. Retained the 150 ms receiver watchdog and least-privilege uinput access.
- Phase 2 Go and Kotlin implementation committed as `4b87054` and `685937b`, with documentation through `4f7dbfb`, pushed by the maintainer.
- Reported five Go and thirteen Kotlin tests passing; race/checkptr, vet, formatting and Android build checks passed; lint had zero errors and nine warnings. Hardware: 24 Y, 46 LT and five RT complete press/release pairs, 3,798 evdev reports including 3,311 multi-change reports, zero SYN_DROPPED and a neutral final state. All attempted BAG taps and basic controls reported working. Simultaneous LT/RT was not observed; deliberate UI stall was not tested.
- Corrected the local game UI scale and researched the different gameplay and inventory bindings. Full inventory navigation remains incomplete.

### Added: experimental PIN pairing

- Replaced manual entry of a 32-character token in the new mode with a random six-digit, single-use PIN valid for 120 seconds and five accepted TCP attempts. Explicit legacy mode remains available; no automatic downgrade.
- Selected pinned TLS 1.3 over TCP 45678 using a previously trusted SHA-256 receiver certificate fingerprint. Delivered a random 32-byte session key inside TLS. This is not PIN-only first trust or PAKE. The certificate identity persists outside the repository; the PIN is temporary.
- Added 54-byte authenticated UDP input (`TOC1`, uint64 sequence, four int16 axes, uint16 mask, HMAC-SHA256) and 44-byte authenticated ACK (`TOCA`, uint64 sequence, HMAC-SHA256). Bound session to authenticated IP and first neutral UDP source port, reject non-increasing sequences, invalid MACs and unsupported mask bits. UDP is authenticated, not encrypted.
- Added authenticated initial connection confirmation: retransmit neutral states with an 8 ms wait until first valid ACK; control becomes visible only after confirmation. Five-second initial timeout on both sides; 150 ms input watchdog and two-second active-session/ACK inactivity limits.
- Rejected repeated and zero ACK sequence values; corrected pairing expiry ordering and error mapping; added API 29+ TLS capability gate; added certificate rotation preference based on latest provisioning/validation timestamps without accepting unknown certificates automatically.
- Stopped the sender on background/exit without UI-thread joins; worker attempts final neutral states before closing the UDP socket. Watchdog remains fallback. Preserved Phase 2 layout and input safety.
- Added focused session, timeout, authentication and cross-language vector tests (including `pin-ack.hex`). No new production dependency reported.
- ChatGPT initially implemented the candidate on the feature branch. OpenCode performed read-only review, implementation, focused independent review and follow-up corrections. Savant verified reported builds; DeepSeek implemented, Iceman reviewed critical paths. ChatGPT coordinated the final four corrections: first ACK gate, bounded startup, nonblocking shutdown with neutralization, and fingerprint precedence.
- Earlier ChatGPT isolated test assertions lack verified execution records and are withdrawn as validation evidence. Current local automated results are attributed to the OpenCode reports, not an independent ChatGPT rerun.

### Verified: final PIN candidate

- OpenCode reported 12 passing Go tests, race detector, vet, gofmt and receiver build successful; 19 passing Kotlin/JVM tests (13 input-buffer, six pairing), Android lint zero errors / 10 warnings, signed debug APK built. Gradle offline final run: 49 tasks, 43 seconds.
- Exported `toc-pin-report.md` and `toc-pin-review.patch` to the maintainer's Downloads directory. Latest supplied copies have SHA-256 prefixes `d4de09ef` and `c630a585` respectively. The patch includes ten diffs; local configuration and build artifacts excluded. These artifact identifiers are reported by OpenCode; independent hash verification is not established.
- Savant installed the APK and provisioned the certificate via wireless ADB; reported unprivileged uinput access. OpenCode was interrupted during the hardware session because of excessive delay. The maintainer and ChatGPT completed the manual positive tests without further multi-agent delegation.
- Maintainer rebuilt and started the receiver, saw successful PIN and authenticated UDP connection logs, played Terraria normally, tested Home/background disconnection, then re-paired and stopped the receiver with Ctrl+C; the app returned to setup.
- Temporary firewall counters: 23,543 allowed peer matches, 1,930,678 bytes, zero drops. Maintainer ran temporary-table removal and disconnected ADB. These are firewall counters only; verify post-cleanup state before the next test.
- See [validation](docs/validation.md#experiment-04-pin-pairing-2026-12-15) for evidence boundaries and remaining coverage.

### Added: branding and Mobile Experience design

- Selected Touch of Cthulhu name and an original pixel-art eldritch hand/eye logo with a touchscreen motif, teal/beige/brown palette. Created original pixel-style wordmark, inline logo/title layout and themed README badges.
- Refined README: project in development, supported technologies, experimental TOCP, scope, validation and contributor tools; added AI workflow link and six development badges.
- Codex produced a detailed mobile controls research report (reported 7,253 words, 39 references); design reviewed and concept selected by maintainer. See [mobile research](docs/mobile-controls-research.md) and [design](docs/design/README.md). The concept is not an implemented screenshot.
- Proposed 800 x 360 reference geometry, safe insets, height scaling and edge anchoring, original pixel-style circular controls around two thumbsticks, upper-outer jump, unobstructed black center, and left-thumb swipe/hold flight while aiming/using with the right thumb. Keep current working preset as fallback.
- Proposed Aim Only / Aim + Use, hotbar belt, heal/mana/buff, hook, mount, lock-on, smart cursor/select, map and inventory navigation. Buttons beyond supported bindings remain conceptual; do not represent live game state or ship extracted Terraria artwork. No mobile layout or icon implementation in the PIN candidate.

### Added: development workflow and skills

- Coordinated work through AGENTS.md (standing rules), CODEX.md (current handoff), and docs/ai-workflow.md (Mermaid collaboration diagram). Adopted Ponytail: smallest complete change, reuse existing code, no speculative features, no unnecessary agents, never cut safety or tests.
- Configured OpenCode locally with SubQ Savant 1.4 Free as orchestrator, DeepSeek V4.1 Flash Free as developer and Iceman Free as read-only reviewer; OpenRouter is optional, these initial models were offered by OpenCode. Codex and OpenCode CLI run locally with remote inference.
- Added five project-scoped skills: toc-plan, toc-implement, toc-debug, toc-review and toc-handoff. Added three OpenCode execution levels: simple (Savant), standard (Savant + DeepSeek), critical (plus Iceman), documented through main commit `1b30951`. Skills are not runtime dependencies; native discovery and branch synchronization should be checked when safe.
- End-of-day decision: ChatGPT is the default coordinator and may implement directly; Codex is preferred for substantial local implementation and tests; OpenCode is available only when needed, not a mandatory fallback or review stage. One active implementation owner, one scoped task, current documentation before every transfer. Multi-agent coordination proved time-consuming in this session.

### Added: community standards

- Added project-specific code of conduct, contribution guidelines, security policy, accessibility statement, bug and feature issue templates, and a pull request template. These are documentation-only additions. Private vulnerability reporting availability and GitHub's community-profile recognition remain to be checked.

### Next session

1. Sync the local main branch with origin/main using a fast-forward update, preserving the untracked personal configuration. PIN integration is complete; the tested source revision is `eeed01a`, merged at `a93bd0c`.
2. Finish outstanding targeted negative/security and regression tests as justified; do not repeat complete audits. Known limitations: trusted provisioning, plaintext authenticated UDP, delayed unseen higher-sequence packets, timestamp-based certificate rotation, Android TLS support and no certified internet deployment.
3. Begin Mobile Experience: create original icons and improve buttons/joysticks, layout and touch targets first. Test upper-outer jump, configurable left-thumb jump/flight gesture and independent right-stick Aim Only / Aim + Use with both thumbs. Keep functional baseline available; test on A34 with safe input release.
4. Extend bindings and protocol only when needed for inventory navigation/confirmation, hotbar, other actions, resynchronization, layout customization. No fabricated game state. Preserve the PIN transport and safety baseline.
5. Later: versioned TOCP specification, shared vectors, Wireshark dissector, measured network diagnostics in Rust, USB tethering, long-duration and boss/flight acceptance. QR pairing remains optional future work.

See [development context](CODEX.md), [agent guidelines](AGENTS.md) and [AI workflow](docs/ai-workflow.md).
