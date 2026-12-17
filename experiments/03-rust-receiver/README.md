**English** | [Português brasileiro](../../docs/pt-BR/experiments/03-rust-receiver/README.md)

# Experiment 03: Rust receiver

Status: UDP communication validated on the Fedora/Android test setup; in-game movement confirmation pending.

This dependency-free Linux x86_64 experiment ports the UDP receiver to Rust using the same packet format, virtual gamepad identity, input mappings, watchdog threshold and Python sender as experiment 02. It is not a production receiver.

From the repository root:

```sh
mkdir -p build
rustc --edition=2024 --test experiments/03-rust-receiver/terraria-udp-rust.rs -o build/rust-receiver-tests
./build/rust-receiver-tests
rustc --edition=2024 -O experiments/03-rust-receiver/terraria-udp-rust.rs -o build/terraria-udp-rust
```

Stop the previous receiver. Restrict UDP port 45678 to the trusted test device using the local firewall. Then run:

```sh
sudo ./build/terraria-udp-rust -listen <LINUX_LAN_IP>
```

Use the existing experiment 02 Python sender in Termux with the new temporary token. Keep the game in a safe test world and stop the receiver after testing.

Record movement, acknowledgment counts and observed RTT. The old sender samples ACKs at its send interval; repeated tests with this sender can establish basic compatibility, not precise comparative latency. A fair performance benchmark requires immediate ACK reception, repeated runs under equivalent conditions and latency distribution measurements. No performance advantage has been established.

The prototype token is transmitted in plaintext. Do not use on untrusted networks or expose to the internet.

## Initial observed result (2026-12-15, local date)

| Metric | Go (previous run) | Rust |
| --- | ---: | ---: |
| Observed median RTT | 8.67 ms | 8.68 ms |
| Matching ACKs / sent datagrams | 1334 / 1335 | 1353 / 1354 |
| Missing ACKs | 1 | 1 |

The Android sender reported a successful Rust receiver session. In-game movement and unit-test output have not yet been reported for this run. These separate runs do not establish a performance difference; the sender polls ACKs at approximately 120 Hz and its polling interval contributes to the measurement. Missing ACKs do not necessarily mean lost input commands. Session credentials and private addresses are intentionally omitted.
