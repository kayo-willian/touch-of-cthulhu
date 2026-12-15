# Touch of Cthulhu

![Status](https://img.shields.io/badge/status-proof%20of%20concept-orange)
![Go](https://img.shields.io/badge/Go-00ADD8?logo=go&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Linux](https://img.shields.io/badge/GNU%2FLinux-FCC624?logo=linux&logoColor=black)
![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/license-GPL--3.0-blue)

An experimental Android touchscreen controller for Terraria on GNU/Linux, designed for players familiar with the mobile controls. Play on your PC using your phone as the controller, without buying Terraria Mobile or streaming the game.

## Current status

Two proofs of concept have been validated on real hardware. An experimental Kotlin touchscreen controller and matching Go receiver have been added; compilation and manual gameplay validation are pending. There is no validated APK or production protocol yet.

| Experiment | Result |
| --- | --- |
| Local virtual gamepad (Go / uinput) | Steam recognized the controller; character moved in vanilla Terraria |
| Android to Linux (UDP / 5 GHz Wi-Fi) | Character movement confirmed |
| Observed median RTT | 8.67 ms |
| Matching acknowledgments | 1,334 / 1,335 (99.925%) |

RTT includes the experimental Python sender's polling interval and is not touch-to-display latency. One missing acknowledgment is not proof of lost input. Full control mapping, stability, USB and multitouch remain untested.

## Design

```text
Android touchscreen (Kotlin, experimental)
        | local UDP / Wi-Fi or USB networking
Linux receiver (Go)
        | uinput virtual gamepad
Steam / Terraria
```

Core goals: responsive multitouch controls, safe input release, vanilla compatibility and comfortable gameplay without keyboard or mouse. Inventory navigation is essential; mirroring inventory on the phone is optional research.

## Repository

- [Local gamepad experiment](experiments/01-virtual-gamepad/)
- [UDP control experiment](experiments/02-udp-control/)
- [Rust comparison](experiments/03-rust-receiver/)
- [Manual controller experiment](experiments/04-manual-controller/)
- [Android source](android/)
- [Validation results and reproduction](docs/validation.md)
- [Experimental protocol](docs/protocol-poc.md)
- [Scope and engineering priorities](docs/scope.md)

## Safety

Run experiments in a safe test world on a trusted local network. The prototypes require access to /dev/uinput and target Linux amd64. Restrict receiver access to the test device and shut it down after testing. The temporary token is plaintext, not production authentication. Never expose the experimental receiver to the internet.

## License and disclaimer

Original project code is licensed under the [GNU General Public License v3.0](LICENSE). This independent, unofficial project is not affiliated with, endorsed by or sponsored by Re-Logic, Valve or 505 Games. Terraria and its associated assets belong to their respective rights holders. No proprietary game assets are included.

