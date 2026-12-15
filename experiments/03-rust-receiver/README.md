# Experiment 03: Rust receiver

Status: source added; compilation and hardware validation pending.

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
