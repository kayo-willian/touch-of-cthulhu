# Touch of Cthulhu Protocol (TOCP)

TOCP is the project's experimental application-layer protocol for transmitting controller input from Android to GNU/Linux over UDP/IP. It separates touch interpretation on the phone from virtual input delivery on the PC. It is not a standardized or production-ready protocol.

## Transport and session

```mermaid
flowchart LR
    A[Android / Kotlin] <-->|TCP: pinned TLS 1.3 and PIN pairing| B[GNU/Linux / Go]
    A -->|UDP: authenticated input snapshots| B
    B -->|UDP: authenticated ACKs| A
    B --> C[uinput]
    C --> D[Terraria]
```

- The current PIN modes use a six-digit code, pre-provisioned receiver certificate fingerprint and per-session HMAC-SHA256 keys. The PIN is not itself the session key.
- UDP input and acknowledgments are authenticated, **not encrypted**. Sequence checks reject stale packets; bounded queues, session expiry and watchdogs limit stale or held input.
- The receiver binds to an explicitly selected IPv4 address. The experimental sessions use TCP and UDP port 45678. Restrict access to the intended phone on a trusted LAN; never expose the receiver to the internet.
- An ACK confirms receiver processing, not game behavior or touch-to-display latency.

## Implemented formats

| Pairing identifier | Input identifier | UDP input size | Receiver mode | Output |
| --- | --- | ---: | --- | --- |
| TCP1 | TOC1 | 54 bytes | Classic PIN | Gamepad |
| TCP2 | TOC2 | 55 bytes | `-mobile` | Gamepad + restricted keyboard |
| TCP3 | TOC3 | 64 bytes | `-mouse` | Gamepad + restricted keyboard + mouse |

All three PIN modes use 44-byte authenticated acknowledgments. Choose the same mode at both ends; no automatic downgrade. The 23-byte and 30-byte plaintext-token prototypes are historical experiments, not official protocol versions.

### TOC3: mouse extension

The newest implemented experimental snapshot carries analog axes, a digital action mask, a hotbar slot, cumulative signed relative X/Y motion and mouse buttons. Cumulative positions help recover intermediate loss without replaying movement; mouse-button transitions are repeated until covered by an authenticated acknowledgment, subject to bounded queue and age limits. Timeout and cancellation prioritize neutral input.

```text
Offset  0      4       12          20       22    23      27      31      32
        TOC3 | seq64 | LX LY RX RY | mask16 | slot | sumX32 | sumY32 | mouse8 | HMAC-SHA256
```

64 bytes, big endian. The HMAC covers the first 32 bytes. See the [exact TOC3 semantics](pairing.md#phase-33-mouse-extension) for state handling, bounds, acknowledgments, timing and recovery.

## Implementation and evidence

- [Kotlin Android client](../android/)
- [Go receiver and wire-format compatibility](../experiments/04-manual-controller/README.md#wire-format)
- [PIN pairing, trust, exact formats and setup](pairing.md)
- [Shared synthetic input vectors](../experiments/04-manual-controller/testdata/)
- [Historical UDP experiment (23-byte prototype)](protocol-poc.md)
- [Hardware validation and remaining tests](validation.md)

Future work includes a normative specification, independent Rust diagnostics, protocol conformance, reproducible latency/loss benchmarks and a Wireshark dissector. These are planned deliverables, not supported features. The format remains experimental and evolves with actual controller requirements.
