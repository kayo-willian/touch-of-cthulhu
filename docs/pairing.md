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

The receiver rejects wrong keys, altered data, invalid masks, wrong lengths, non-increasing sequences and traffic from a different IP; the first accepted datagram must be neutral and fixes the UDP source port. The original 150 ms nominal neutralization watchdog remains; two seconds without accepted traffic ends the PIN receiver session. The input buffer, uinput mapping and old control layout remain unchanged. Authenticated UDP is not encrypted. Sequence ordering does not establish freshness of a delayed but previously unreceived packet. UDP receipt/gameplay and ongoing link status are not independently acknowledged by the current app. Connection failures are shown generically; distinct expiry/disconnect UI and authenticated liveness feedback remain open. A malicious peer can exhaust the short pairing window, so effective peer isolation remains required. Do not expose the receiver to the internet.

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

Enter the IPv4 and six-digit PIN. The saved fingerprint is reused after successful TLS pairing; the PIN and session key are not persisted. On certificate rotation use Show / edit trusted certificate and provision the new fingerprint through the trusted channel. A TLS 1.3-capable Android provider is required; older Android compatibility is unverified. Legacy regression mode must be selected explicitly on both ends: `-legacy-token` on the receiver and the legacy checkbox in Android.

### Verification on 2026-12-15

ChatGPT transferred the exact pairing.go, pairing_test.go, PinPairing.kt and InputBuffer.kt source snapshots to an isolated runtime and verified their Git blob IDs before testing. Go 1.23.2: four new pairing tests passed with a minimal state type matching the receiver, including TLS loopback, incorrect PIN, attempt limits, expiry, cancellation and mutations to every packet byte. The same isolated tests passed with the race detector; go vet reported no issues. Kotlin 1.9.0 / JDK 21: compiled the actual PinPairing.kt and InputBuffer.kt with a standalone JVM harness; leading-zero and invalid PIN cases and the shared HMAC vector passed. A Go loopback server using the actual pairing code rejected a wrong certificate fingerprint and a wrong PIN from Kotlin, then accepted the correct PIN and decoded the authenticated Kotlin UDP packet with the expected axes and mask.

These are **isolated component checks**, not a full receiver build, Gradle/JUnit/Android build, APK installation, device test or gameplay validation. The receiver integration, Android activity, actual firewall behavior, replay/session boundary tests, UI cancellation, timing impact and hardware regression still require review and testing. No uinput, device or firewall changes were performed.
