**English** | [Português brasileiro](pt-BR/protocol-poc.md)

# Experimental UDP protocol

This describes experiment 02, not a production specification.

The receiver binds to an explicitly selected IPv4 address, UDP port 45678. Each input datagram is 23 bytes, in network byte order:

| Offset | Size | Field |
| ---: | ---: | --- |
| 0 | 16 | Temporary random token |
| 16 | 4 | Unsigned sequence number |
| 20 | 2 | Signed horizontal axis |
| 22 | 1 | Button A state (0 or 1) |

The receiver replies with a 4-byte sequence number acknowledgment. The test sender schedules periodic updates at 120 Hz. The receiver rejects non-matching tokens, invalid button states and stale sequence numbers, and binds a session to the first accepted source address and port. It attempts to neutralize active inputs after 150 ms without accepted packets and clears the peer after two seconds. Actual timeout behavior under load has not been measured.

Limitations: no version field, encryption, authenticated acknowledgments or replay-resistant session handshake. Only one axis and one button are transmitted. The token is sent in plaintext and is not production authentication. Do not use outside a trusted local test environment.

The next protocol version should carry complete controller state, sequence numbers, session authentication and explicit handling of short button transitions. Benchmark latency and loss before selecting transmission frequencies or timeout values.
