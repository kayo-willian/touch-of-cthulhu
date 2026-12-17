# Pairing requirements

Status: experimental PIN mode merged into main on 2026-12-15. The maintainer validated correct PIN, ordinary gameplay and disconnect behavior on Galaxy A34/Fedora. Negative hardware testing remains pending. Original requirements below, followed by the implemented design.

## User experience

The maintainer wants to stop manually typing a 32-character temporary hexadecimal token each time the controller connects. Prioritize a six-digit numeric PIN shown by the Linux receiver, including leading zeroes, entered on the Android connection screen. Keep explicit IPv4 selection initially. QR codes, discovery, remembered devices and automatic reconnection can follow; do not make them prerequisites for PIN pairing.

The app must distinguish connecting, paired, rejected, expired, and disconnected. Never display successful pairing until the peer has actually authenticated. On failure or disconnect, clear pending input and require fresh touches.

## Security and compatibility

A six-digit PIN has only one million possibilities. Do not pad it, hash it or otherwise use it directly as the current 16-byte gameplay token. Do not transmit it in plaintext or use a PIN-derived MAC alone as an authentication protocol; captured transcripts can enable offline guessing. Evaluate established password-authenticated key exchange (PAKE), such as [SPAKE2 (RFC 9382)](https://www.rfc-editor.org/rfc/rfc9382.html) and [SPAKE2+ (RFC 9383)](https://www.rfc-editor.org/rfc/rfc9383.html). These are candidates, not a selected or implemented dependency. Review maintained interoperable Go and Android libraries, licenses, test vectors and integration cost before choosing. Do not implement cryptographic primitives from scratch.

Generate PINs uniformly with a cryptographically secure random generator. Proposed initial policy: explicit pairing window of 120 seconds, at most five failed attempts globally per window, bounded handshake state, rate limiting, single-use successful code, explicit local reopening with a fresh code. Ensure malformed traffic and retries cannot bypass limits. Require key confirmation, strong independently derived session keys, authenticated gameplay packets and replay protection before calling the new transport secure. Do not send a newly derived secret in the legacy plaintext token field and claim this protects gameplay. Bind authentication to the session and peer; handle reconnect, restart and loss safely.

The current 30-byte UDP prototype on port 45678 uses a plaintext token and is not production authentication. Retain it as a distinct experimental baseline with effective peer isolation and explicit opt-in during migration. No automatic insecure fallback. Keep the validated gesture and evdev logic independent of pairing. Specify message framing, compatibility, negotiation and firewall requirements before changing the wire. QR codes must not expose reusable credentials in logs or public documents.

## Acceptance gates

- Valid PIN, leading zeroes, wrong PIN, expiry, attempt exhaustion and fresh code generation.
- Independent interoperable test vectors; reject malformed, duplicate, replayed, unauthenticated and mixed-version messages.
- No secrets in logs, captures, commits or public examples. No input before confirmed authentication.
- Preserve neutralization and responsiveness on cancel, disconnect, timeout and shutdown.
- Test using fake output and loopback before authorized hardware testing. Record actual results; distinguish pairing success from gameplay success.

## Next decision

Evaluate a maintained interoperable PAKE for PIN-only initial trust. The candidate below instead uses pre-provisioned trust with standard TLS and HMAC, with no new dependency. Retain the Phase 2 baseline until the candidate passes regression testing.

## Implemented experimental candidate: pinned TLS + PIN

Tested source: `eeed01a`, merged into main via [PR #1](https://github.com/kayo-willian/touch-of-cthulhu/pull/1) at `a93bd0c`. This candidate uses the Go and Android standard TLS/cryptography APIs, with no additional production dependencies. It is **not** a PIN-only PAKE: the computer's certificate fingerprint must be authenticated out of band once, then remembered by the app. This was chosen to avoid an unreviewed cryptographic implementation or a new PAKE library integration. PIN-only initial trust, QR provisioning and automatic discovery remain future work.

### Protocol

#### Phase 3.2 compatibility

Use the matching Phase 3.2 builds. For the default mobile layout, opt in to a second, restricted uinput keyboard with `-mobile` on the Go receiver. Keep Terraria focused and close chat before touching the pad. Keyboard events go to the focused application. For the classic layout, omit `-mobile`. The explicit plaintext legacy experiment cannot enable the keyboard and retains its original controls.

The extended TLS request starts with `TCP2` instead of `TCP1`. Both peers must choose the same mode. A mismatch rejects the request before key delivery. Older receivers reject the new prefix as an invalid PIN. There is no automatic retry with another format. The six digits, TLS authentication, single-use key, attempt limits, initial neutral, increasing sequence, authenticated ACK and watchdogs are unchanged.

Extended input uses `TOC2` and 55 bytes. The sequence and axes keep their offsets. The big-endian mask at offset 20 uses all 16 bits. One byte at offset 22 represents the held hotbar button (0 released, 1 through 10 pressed). Values above 10 are invalid. The final 32 bytes contain HMAC-SHA256 over bytes 0 through 22 inclusive. A slot change is a digital transition. Repeated snapshots of a held button do not generate new presses. A lost tap can still be missed. Never infer the game's selected slot from these samples.

| Bit | Action | Linux output for the tested profile |
| ---: | --- | --- |
| 0–2 | Jump, use, bag | LT, RT, Y |
| 3–5 | Mount, interact / secondary, lock-on | A, B, X |
| 6–7 | Smart Cursor, Smart Select | Left stick click, right stick click |
| 8–9 | Full map, minimap style | Start, Back |
| 10–13 | Grapple, quick heal, quick mana, quick buff | E, H, J, B keys |
| 14–15 | View zoom in, out | Equals, minus keys |

Aim Only is local to Android. Independent use and automatic stick use share bit 1. Only the listed keys and top-row digits are available. The client cannot supply arbitrary key codes. These are experimental packet tags, not official TOCP versions.

#### Phase 3.1 and classic PIN mode

- TCP 45678: TLS 1.3 with the exact SHA-256 fingerprint of the receiver's certificate checked before sending the PIN. The app checks the certificate validity dates and never accepts an untrusted certificate automatically. The PIN is random, six ASCII decimal digits, single use, valid for at most 120 seconds. Every accepted TCP connection consumes one of five total attempts, including failed TLS handshakes. One connection at a time, with a five-second I/O deadline capped by the window expiry. Successful pairing closes the TCP listener. Restart the receiver to open another window.
- Inside TLS: client sends four ASCII bytes `TCP1` followed by six ASCII PIN digits. Server replies with one byte (0 rejected, 1 accepted); success is followed by a fresh 32-byte random session key. No key or PIN is sent in the UDP payload. There is no automatic legacy fallback.
- UDP 45678: 54-byte authenticated input datagrams, network byte order. This is an experimental format, not a frozen TOCP specification.

| Offset | Bytes | Field |
| --- | ---: | --- |
| 0 | 4 | ASCII TOC1 |
| 4 | 8 | Nonzero increasing unsigned sequence (Android uses positive signed Long) |
| 12 | 8 | LX, LY, RX, RY, four signed 16-bit values |
| 20 | 2 | Button mask; existing bits 0, 1, 2 only |
| 22 | 32 | HMAC-SHA256 over bytes 0 through 21, using the random session key |

The receiver rejects wrong keys, altered data, invalid masks, wrong lengths, non-increasing sequences and traffic from a different IP; the first accepted datagram must be neutral and fixes the UDP source port. After accepting a datagram, the receiver replies to that fixed peer with a 44-byte authenticated ACK: ASCII `TOCA`, the confirmed uint64 sequence, and HMAC-SHA256 over those 12 bytes using the session key. Invalid packets receive no ACK. The Android sender validates the ACK on a reader thread, accepts only a strictly increasing nonzero sequence (repeated or older ACKs do not renew liveness) and returns to setup with a disconnect message after about two seconds without a valid ACK. The original 150 ms nominal neutralization watchdog remains. Five seconds without the first authenticated datagram, or first ACK on Android, end the initial session; once the session is authenticated, two seconds without accepted traffic end it. On stop, the worker keeps the UDP socket open long enough to attempt its final neutral states, and the receiver watchdog remains the fallback. Pausing the activity stops the sender and returns to setup. The input buffer, uinput mapping and old control layout remain unchanged. Authenticated UDP is not encrypted. Sequence ordering does not establish freshness of a delayed but previously unreceived packet. An ACK confirms UDP authentication and receipt, not gamepad output or gameplay behavior. A malicious peer can exhaust the short pairing window, so effective peer isolation remains required. Do not expose the receiver to the internet.

### Build and prepare (no device interaction required for compilation)

From the repository root:

```sh
mkdir -p build
(cd experiments/04-manual-controller && go test -count=1 receiver.go pairing.go receiver_test.go pairing_test.go)
(cd experiments/04-manual-controller && go vet receiver.go pairing.go receiver_test.go pairing_test.go)
go build -o build/toc-manual experiments/04-manual-controller/receiver.go experiments/04-manual-controller/pairing.go
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
```

One-time receiver identity creation, outside the repository. Do not overwrite an existing identity unless deliberately rotating it.

```sh
(
  umask 077
  identity="$HOME/.config/touch-of-cthulhu"
  mkdir -p "$identity"
  if [ ! -e "$identity/receiver.pem" ] && [ ! -e "$identity/receiver-key.pem" ]; then
    openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 \
      -nodes -days 365 -subj '/CN=Touch-of-Cthulhu' \
      -keyout "$identity/receiver-key.pem" -out "$identity/receiver.pem"
  else
    echo "Existing identity retained; verify both files exist."
  fi
)
```

Calculate the fingerprint locally (public certificate digest, not a reusable session secret):

```sh
openssl x509 -in "$HOME/.config/touch-of-cthulhu/receiver.pem" -outform DER | sha256sum | cut -d' ' -f1
```

Copy that exact fingerprint to **Advanced settings** in the app once, or provision it over an already-authorized ADB connection after installing the debug APK. The ADB method avoids typing the 64 characters on the phone:

```sh
adb shell run-as io.github.kayowillian.touchofcthulhu mkdir -p files
openssl x509 -in "$HOME/.config/touch-of-cthulhu/receiver.pem" -outform DER |
  sha256sum | cut -d' ' -f1 |
  adb shell -T "run-as io.github.kayowillian.touchofcthulhu sh -c 'cat > files/receiver.sha256'"
```

For the default Phase 3.2 layout, add `-mobile` to the command below. The command as shown selects the classic PIN format. Start the receiver only after authorization and verification that both TCP and UDP 45678 are effectively restricted to the intended phone. Replace the example placeholder with the current local IPv4 address.

```sh
build/toc-manual -listen LOCAL_IPV4 \
  -cert "$HOME/.config/touch-of-cthulhu/receiver.pem" \
  -key "$HOME/.config/touch-of-cthulhu/receiver-key.pem"
```

Keep setup in portrait. Choose **Enable touchpad (-mouse)** for the mouse receiver or **Advanced settings** → **Use classic control layout** for the unflagged PIN receiver. With both options off, use `-mobile`. Legacy token mode is also under **Advanced settings** and sends a plaintext token.

Enter the Linux PC IPv4 address and six-digit PIN. After the first authenticated UDP acknowledgement, the controls open in landscape. Back or disconnection returns to portrait. The saved fingerprint is reused after successful TLS pairing; the PIN and session key are not persisted. The most recent valid identity is preferred: a fingerprint provisioned in `files/receiver.sha256` is compared with the saved fingerprint using the file modification time and the time the saved value was validated after pairing. This lets certificate rotation via ADB work without removing manual editing, and an older file cannot overwrite a later validated identity. The rule depends on file and system timestamps: a re-provisioned file that preserves an old modification time could still lose precedence. Android 10 (API 29) or newer is required for TLS 1.3; older versions and unavailable TLS 1.3 providers show a clear message. PIN rejection, an untrusted certificate/fingerprint and an unreachable receiver are shown as distinct errors without exposing the PIN or session key. Legacy regression mode must be selected explicitly on both ends: `-legacy-token` on the receiver and the legacy checkbox in Android.

### Verification on 2026-12-15

Earlier isolated Go/Kotlin and TLS loopback test claims attributed to ChatGPT lack verified execution records and are withdrawn as validation evidence. The local OpenCode results below and the maintainer's hardware observations are the evidence for this candidate.

### Local build verification (OpenCode, 2026-12-15)

Executed by OpenCode on `feature/pin-pairing` at `ee2ae67` plus uncommitted changes, with no commits or pushes: Go 1.27.5 passed gofmt, vet, 12 tests and the race detector; the receiver built. Gradle 9.3.1 offline ran `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug` successfully: 13 `InputBufferTest` and 6 `PinPairingTest` with no failures, lint with 10 warnings and 0 errors, and a signed debug APK (SHA-256 `aa3d39d8b387855fc5cb6871f7c7af6ce4f4bfb061502aa83f3c01076b49e0b0`). Pinned TLS, the per-session HMAC, neutralization, the existing layout and explicit legacy mode were preserved. Known limitations: a re-provisioned certificate file that preserves an old modification time could lose precedence; the ACK confirms receipt, not gameplay; and this automated run did not include device or firewall validation.

### Hardware validation and integration

The maintainer subsequently tested the correct PIN, authenticated connection, ordinary Terraria controls, Android Home/background disconnection and receiver shutdown via Ctrl+C on the Galaxy A34. All were reported functional. See [hardware validation](validation.md#experiment-04-pin-pairing-2026-12-15). The tested source was committed as `eeed01a` and integrated at `a93bd0c`; no additional hardware tests were performed during integration. Negative authentication tests, precise neutralization measurement and longer gameplay remain pending.

## Phase 3.3 mouse extension

Explicit PIN mouse pairing uses TCP3 instead of TCP2 with the same pinned TLS exchange. Select `-mouse` on the receiver. Plain `-mobile` remains TCP2. Classic and legacy cannot enable mouse. No downgrade. The existing authenticated ACK is unchanged.

```text
offset   0      4       12         20       22    23     27     31       32
         TOC3 | seq64 | LX LY RX RY | mask16 | slot | sumX32 sumY32 | mouse8 | HMAC-SHA256
```

64 bytes, big endian. Authenticate all first 32 bytes. Sums start at zero and count signed relative motion modulo 2^32 for the session. Difference only successive accepted snapshots. This recovers intermediate losses without multiplying motion on repeated snapshots. Low bits 0 and 1 are left and right held. Other bits reserved zero. Do not combine held mouse buttons with combat fields. No wheel in this revision.

A session starts with a zero snapshot. The receiver binds the PIN peer and UDP source port, checks strictly increasing sequence numbers and rejects jumps above 4096 counts per axis. A combat snapshot advances the baseline without emitting movement. After 150 ms of silence all outputs release and TCP3 requires a neutral snapshot to rebase. Lift all controls before resuming. An established session expires after two seconds without accepted packets. Fresh pairing replaces the key and counters.

The Android sender preserves the cumulative position of the last transmitted snapshot on cancellation. Pending movement is discarded. Each mouse button change carries its own position. Repeat that snapshot with fresh sequence numbers until an authenticated ACK covers its first sequence. The receiver applies only the difference in position and button state, with movement before buttons in one mouse report. ACK indicates receiver processing only. The existing 32-transition limit, 100 ms queue age and 150 ms UI heartbeat deadline take priority over delivery. A missed deadline cancels pending inputs. Repeated loss can therefore cancel clicks. See the [shared synthetic vector](../experiments/04-manual-controller/testdata/mouse-state.hex) with the mobile vector key and sequence, zero combat fields, totals −17 and 42 and both buttons held.

## Phase 3.3 local session helper

After provisioning the pinned receiver identity and verifying normal-user uinput access, run from the repository root:

```sh
mkdir -p build
go build -o build/toc-mouse experiments/04-manual-controller/receiver.go experiments/04-manual-controller/pairing.go
bash experiments/04-manual-controller/session.sh
```

Enter the phone's private LAN IPv4 and inspect the selected interface and PC address. The helper accepts `yes`, `YES` or mixed-case yes; all other responses cancel. It installs a temporary IPv4 nftables input guard for TCP/UDP 45678 on the chosen receiver IP, permits the specified phone/interface, drops other matching traffic and attempts cleanup on exit. Existing firewall drops still apply. Verify the rules and connectivity on a trusted network. Never run the receiver as root or expose it to the internet. Stop with Ctrl+C and verify the temporary table is gone. A forced kill or cleanup failure may require removal of that specific table.

Enable **Enable touchpad (-mouse)** in the Android pairing screen and enter the new PIN. The phone's MOUSE/FIGHT switch changes its local input mode only. No game state is synchronized.

## Operational security and limitations

There is no stable release or guaranteed security-support period. Test only systems and devices owned or authorized for testing.

- The experimental PIN mode uses pinned TLS 1.3 and per-session HMAC-SHA256 authentication. Initial certificate trust must be established out of band.
- UDP input is authenticated, not encrypted. Sequence ordering does not guarantee the freshness of an unseen delayed datagram.
- Explicit legacy mode uses a plaintext token. There is no automatic downgrade.
- Restrict TCP and UDP 45678 effectively to the intended peer on a trusted local network. Never expose the receiver to the internet.
- Use least-privilege uinput access. Do not make device nodes world-writable.
- Hardware validation is limited; negative authentication and extended reliability tests are pending.
