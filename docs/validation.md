# Initial validation (2026-12-14, local time)

## Environment

- Fedora 45, Linux 7.3.8-300.fc45.x86_64, Wayland.
- Go 1.27.5 (reported by the test machine).
- Terraria installed through Steam; Steam Linux Runtime 1.0 selected.
- Android / Termux on a local 5 GHz Wi-Fi connection.
- /dev/uinput available; experiments executed with elevated permissions.

## Experiment 01: local virtual gamepad

From experiments/01-virtual-gamepad:

```sh
go build -o terraria-gamepad-test terraria-gamepad-test.go
sudo ./terraria-gamepad-test
```

Focus Terraria within 15 seconds, in a safe test world. The program sends three sequences of horizontal movement and gamepad button A. Steam displayed an Xbox 360 Controller connection notification. The tester confirmed movement in two runs. Individual button mapping and all analog axes were not independently validated.

## Experiment 02: UDP input

From experiments/02-udp-control:

```sh
go build -o terraria-udp-test terraria-udp-test.go
sudo ./terraria-udp-test -listen <LINUX_LAN_IP>
```

Replace the placeholder with the actual LAN IPv4 address. Allow UDP port 45678 temporarily only from the trusted Android IP if required by the local firewall. Copy terraria-android-test.py to Termux using SCP or another local transfer method. Run python terraria-android-test.py, enter the PC LAN IP and the receiver's temporary token, and focus the game. The sender performs one automatic movement sequence. Stop the receiver with Ctrl+C after testing. Never publish session tokens or raw private network logs.

Observed results reported by the tester:

| Metric | Result |
| --- | ---: |
| Sent datagrams | 1335 |
| Received matching acknowledgments | 1334 |
| Acknowledgment ratio | 99.925% |
| Median observed RTT | 8.67 ms |

The tester confirmed normal character movement. One missing acknowledgment does not establish whether an input datagram itself was lost. RTT includes the Python receive polling interval and is neither a one-way latency measurement nor touch-to-display latency. No percentile, jitter, extended stability or USB benchmark is available yet. The tests do not validate the full mobile layout, simultaneous control inputs or synchronized inventory.

## Next milestones

1. Verify essential gamepad mappings and neutral-state behavior under interruption.
2. Define a versioned input protocol and measure latency distribution under load.
3. Build a minimal Kotlin multitouch controller and test real manual gameplay.
4. Compare Wi-Fi and USB networking; add customizable controls and inventory navigation.
5. Investigate optional inventory visualization independently of gameplay input.
