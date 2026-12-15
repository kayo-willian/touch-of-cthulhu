# Pairing requirements

Status: proposed, 2026-12-15. No implementation or compatibility guarantee.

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

Choose a maintained interoperable pairing/security implementation and obtain approval for any new dependency or substantial protocol change. If a safe PIN implementation is not yet available, retain the current token rather than ship misleading security. QR and persistence are later milestones.
