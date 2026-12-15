# Pairing requirements

Status: experimental candidate implemented on a feature branch, 2026-12-15. Not merged or device-validated. Original requirements below, followed by the candidate design.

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

Branch: [feature/pin-pairing](https://github.com/kayo-willian/touch-of-cthulhu/tree/feature/pin-pairing). Main remains the Phase 2 baseline until full validation. This candidate uses the Go and Android standard TLS/cryptography APIs, with no additional production dependencies. It is **not** a PIN-only PAKE: the computer's certificate fingerprint must be authenticated out of band once, then remembered by the app. This was chosen to avoid an unreviewed cryptographic implementation or a new PAKE library integration. PIN-only initial trust, QR provisioning and automatic discovery remain future work.

### Protocol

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

From the repository root on the feature branch:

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

Copy that exact fingerprint to the app once, or provision it over an already-authorized ADB connection after installing the debug APK. The ADB method avoids typing the 64 characters on the phone:

```sh
adb shell run-as io.github.kayowillian.touchofcthulhu mkdir -p files
openssl x509 -in "$HOME/.config/touch-of-cthulhu/receiver.pem" -outform DER |
  sha256sum | cut -d' ' -f1 |
  adb shell -T "run-as io.github.kayowillian.touchofcthulhu sh -c 'cat > files/receiver.sha256'"
```

Start the receiver only after authorization and verification that both TCP and UDP 45678 are effectively restricted to the intended phone. Replace the example placeholder with the current local IPv4 address.

```sh
build/toc-manual -listen LOCAL_IPV4 \
  -cert "$HOME/.config/touch-of-cthulhu/receiver.pem" \
  -key "$HOME/.config/touch-of-cthulhu/receiver-key.pem"
```

Enter the IPv4 and six-digit PIN. The saved fingerprint is reused after successful TLS pairing; the PIN and session key are not persisted. The most recent valid identity is preferred: a fingerprint provisioned in `files/receiver.sha256` is compared with the saved fingerprint using the file modification time and the time the saved value was validated after pairing. This lets certificate rotation via ADB work without removing manual editing, and an older file cannot overwrite a later validated identity. The rule depends on file and system timestamps: a re-provisioned file that preserves an old modification time could still lose precedence. Android 10 (API 29) or newer is required for TLS 1.3; older versions and unavailable TLS 1.3 providers show a clear message. PIN rejection, an untrusted certificate/fingerprint and an unreachable receiver are shown as distinct errors without exposing the PIN or session key. Legacy regression mode must be selected explicitly on both ends: `-legacy-token` on the receiver and the legacy checkbox in Android.

### Verification on 2026-12-15

These results were **reported in the ChatGPT handoff and were not independently reproduced** by OpenCode; they are recorded as reported evidence, not verified execution. ChatGPT reported transferring pairing.go, pairing_test.go, PinPairing.kt and InputBuffer.kt snapshots to an isolated runtime with verified Git blob IDs, and reported passing Go 1.23.2 tests with a minimal state type (TLS loopback, incorrect PIN, attempt limits, expiry, cancellation and byte mutations), the same tests with the race detector, clean vet, Kotlin 1.9.0/JDK 21 standalone compilation with leading-zero/invalid PIN and shared HMAC vector checks, and a Go loopback that rejected a wrong fingerprint and PIN from Kotlin before accepting the correct PIN and decoding a Kotlin UDP packet. The current code has changed since that handoff, so these results do not describe the current branch.

Even if accurate, those are **isolated component checks**, not a full receiver build, Gradle/JUnit/Android build, APK installation, device test or gameplay validation. No uinput, device or firewall changes were reported. The checks actually executed by OpenCode on the current branch are recorded below.

### Local build verification (OpenCode, 2026-12-15)

Executed by OpenCode on `feature/pin-pairing` at `ee2ae67` plus uncommitted changes, with no commits or pushes: Go 1.27.5 passed gofmt, vet, 12 tests and the race detector; the receiver built. Gradle 9.3.1 offline ran `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug` successfully: 13 `InputBufferTest` and 6 `PinPairingTest` with no failures, lint with 10 warnings and 0 errors, and a signed debug APK (SHA-256 `aa3d39d8b387855fc5cb6871f7c7af6ce4f4bfb061502aa83f3c01076b49e0b0`). Pinned TLS, the per-session HMAC, neutralization, the existing layout and explicit legacy mode were preserved. Known limitations: a re-provisioned certificate file that preserves an old modification time could lose precedence; the ACK confirms receipt, not gameplay; and no device, firewall or hardware validation was performed.
