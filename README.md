<h1 align="center">
  <img src="assets/branding/toc-logo.png" alt="ToC logo" width="104" align="middle" />
  &nbsp;
  <img src="assets/branding/toc-wordmark.svg" alt="Touch of Cthulhu" width="490" align="middle" />
</h1>

<p align="center">
  <a href="android/"><img src="https://img.shields.io/badge/Kotlin-28685e?style=flat-square&amp;labelColor=44362e&amp;logo=kotlin&amp;logoColor=e6d5ad" alt="Kotlin" /></a>
  <a href="experiments/04-manual-controller/"><img src="https://img.shields.io/badge/Go-28685e?style=flat-square&amp;labelColor=44362e&amp;logo=go&amp;logoColor=e6d5ad" alt="Go" /></a>
  <a href="experiments/03-rust-receiver/"><img src="https://img.shields.io/badge/Rust-Experiment-795638?style=flat-square&amp;labelColor=44362e&amp;logo=rust&amp;logoColor=e6d5ad" alt="Rust (experimental)" /></a>
  <a href="experiments/02-udp-control/"><img src="https://img.shields.io/badge/Python-795638?style=flat-square&amp;labelColor=44362e&amp;logo=python&amp;logoColor=e6d5ad" alt="Python" /></a>
  <a href="android/"><img src="https://img.shields.io/badge/Android-28685e?style=flat-square&amp;labelColor=44362e&amp;logo=android&amp;logoColor=e6d5ad" alt="Android" /></a>
  <a href="docs/scope.md"><img src="https://img.shields.io/badge/GNU%2FLinux-28685e?style=flat-square&amp;labelColor=44362e&amp;logo=linux&amp;logoColor=e6d5ad" alt="GNU/Linux" /></a>
</p>

<p align="center">
  <a href="#touch-of-cthulhu-protocol-tocp"><img src="https://img.shields.io/badge/TOCP-Experimental-28685e?style=flat-square&amp;labelColor=44362e" alt="TOCP experimental" /></a>
  <a href="docs/protocol-poc.md"><img src="https://img.shields.io/badge/UDP-28685e?style=flat-square&amp;labelColor=44362e" alt="UDP" /></a>
  <a href="docs/validation.md"><img src="https://img.shields.io/badge/Wi--Fi-Tested-28685e?style=flat-square&amp;labelColor=44362e" alt="Wi-Fi tested" /></a>
  <a href="experiments/04-manual-controller/"><img src="https://img.shields.io/badge/uinput-795638?style=flat-square&amp;labelColor=44362e" alt="uinput" /></a>
  <a href="docs/validation.md"><img src="https://img.shields.io/badge/Steam-795638?style=flat-square&amp;labelColor=44362e&amp;logo=steam&amp;logoColor=e6d5ad" alt="Steam" /></a>
  <a href="docs/scope.md"><img src="https://img.shields.io/badge/Linux-amd64-795638?style=flat-square&amp;labelColor=44362e" alt="Linux amd64" /></a>
</p>

<p align="center">
  <a href="#current-status"><img src="https://img.shields.io/badge/Status-Experimental-795638?style=flat-square&amp;labelColor=44362e" alt="Status experimental" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-28685e?style=flat-square&amp;labelColor=44362e" alt="GPL-3.0" /></a>
  <a href="docs/scope.md"><img src="https://img.shields.io/badge/Terraria-Vanilla-28685e?style=flat-square&amp;labelColor=44362e" alt="Terraria vanilla" /></a>
  <a href="docs/scope.md"><img src="https://img.shields.io/badge/Android-No%20Root-28685e?style=flat-square&amp;labelColor=44362e" alt="Android no root" /></a>
  <a href="docs/validation.md"><img src="https://img.shields.io/badge/Hardware-Tested-28685e?style=flat-square&amp;labelColor=44362e" alt="Hardware tested" /></a>
  <a href="docs/validation.md"><img src="https://img.shields.io/badge/Receiver-No%20sudo-28685e?style=flat-square&amp;labelColor=44362e" alt="Receiver unprivileged" /></a>
</p>

An experimental Android touchscreen controller for Terraria on GNU/Linux, inspired by the original mobile controls. Play the PC game using your phone as the controller, without buying Terraria Mobile or streaming the game.

The goal is comfortable, responsive two-thumb gameplay with mobile-inspired visuals, gestures and customizable controls, while keeping Terraria vanilla and Android unrooted.

## Current status

The [Phase 2 hardware regression](docs/validation.md#experiment-04-phase-2-2026-12-15) used a Galaxy A34 and an unprivileged Go receiver on Fedora. The maintainer reported working JUMP and AIM + USE, successful inventory toggles on every attempted BAG tap and no stuck commands. Linux recorded eight aim directions with RT active and movement opposite to aim. Simultaneous flight and attack remain unverified.

Phase 2 preserves queued button transitions within bounded limits and groups Linux input changes. The experimental 30-byte format and control layout are unchanged. The next priority is a mobile-style layout with original artwork, inventory navigation and two-thumb combat.

| Experiment | Recorded result |
| --- | --- |
| Local virtual gamepad (Go / uinput) | Steam recognized the controller; movement in vanilla Terraria confirmed |
| Android to Linux (Go / UDP / 5 GHz Wi-Fi) | 1,334 / 1,335 matching ACKs; observed median RTT 8.67 ms; movement confirmed |
| Rust receiver comparison | 1,353 / 1,354 matching ACKs; observed median RTT 8.68 ms; equivalent gameplay validation not established |
| Native Android manual controller | Combined AIM + USE reported working on Galaxy A34 and Fedora. Earlier tests confirmed jump and sustained flight with LT |

RTT includes the experimental Python sender's polling interval and is not touch-to-display latency. Missing acknowledgments are not proof of network packet loss or lost game input. The results do not establish a performance advantage for either language. USB networking, sustained reliability and full gameplay are not yet validated.

## Architecture

```text
Android touchscreen (Kotlin)
        | TOCP experimental datagrams / UDP
Linux receiver (Go)
        | uinput virtual gamepad
Steam / Terraria
```

Kotlin handles touch input, gestures, layout and the Android network client. Go is the official Linux receiver. Rust currently provides an independent historical receiver experiment and is planned for diagnostics, benchmarks and protocol conformance. Python is used for auxiliary experiments. Rust diagnostics are not yet implemented.

The reference is Terraria Mobile, not a generic controller. Inventory navigation is essential; live inventory mirroring is optional research and is not supported by the current external input architecture.

## Touch of Cthulhu Protocol (TOCP)

TOCP is the project's own application-layer protocol over UDP/IP, designed for interactive controller input. It is a first-class networking component of ToC, not a replacement for UDP.

The current manual-controller prototype uses 30-byte big-endian datagrams on UDP port 45678, with a temporary token, sequence number, four signed analog axes and a button mask. Earlier Go and Rust experiments use a separate 23-byte format. Neither format is an official versioned specification.

Planned protocol work includes a dedicated specification and documentation directory, versioning, sessions, established cryptographic protection, continuous-state and discrete-event delivery semantics, watchdog behavior, compatibility, test vectors, reproducible network benchmarks and a Wireshark dissector. These are roadmap items, not current capabilities.

- [Initial experimental protocol](docs/protocol-poc.md)
- [Manual controller wire format](experiments/04-manual-controller/README.md#wire-format)

## Repository

- [Local gamepad experiment](experiments/01-virtual-gamepad/)
- [UDP control experiment](experiments/02-udp-control/)
- [Rust comparison](experiments/03-rust-receiver/)
- [Manual controller experiment](experiments/04-manual-controller/)
- [Android source](android/)
- [Validation results and reproduction](docs/validation.md)
- [Run the Go and Android tests without a phone or virtual gamepad](experiments/04-manual-controller/README.md#phase-2-input-handling)
- [Scope and engineering priorities](docs/scope.md)
- [Mobile controls research](docs/mobile-controls-research.md)

## Development workflow

<p align="center">
  <a href="AGENTS.md"><img src="https://img.shields.io/badge/Development-ChatGPT-28685e?style=flat-square&amp;labelColor=44362e" alt="ChatGPT development collaborator" /></a>
  <a href="CODEX.md"><img src="https://img.shields.io/badge/Development-Codex%20CLI-28685e?style=flat-square&amp;labelColor=44362e" alt="Codex CLI development collaborator" /></a>
</p>

Development combines maintainer-led real gameplay testing with ChatGPT and Codex CLI as active engineering collaborators. Codex assists with substantial local implementation, builds, tests, debugging and review; ChatGPT also contributes research, architecture, implementation, documentation and review. Decisions and results must be verified rather than assumed.

- [AGENTS.md](AGENTS.md): standing development guidelines, architecture, safety, collaboration and testing rules.
- [CODEX.md](CODEX.md): dated development context, consolidated audit findings and next work.

This project is in experimental development. There is no production-ready APK or protocol release.

## Safety

Use a safe test world and trusted local network. The prototype targets Linux amd64 and requires access to /dev/uinput. Check whether the current user already has sufficient access before considering elevated privileges. Do not make uinput world-writable.

Verify effective firewall restrictions before starting the receiver. A narrow allow rule does not override broader permissions. Shut down the receiver after testing. The temporary token is plaintext, not production authentication. Never expose the experimental receiver to the internet.

## License and disclaimer

Original project code is licensed under the [GNU General Public License v3.0](LICENSE). This independent, unofficial project is not affiliated with, endorsed by or sponsored by Re-Logic, Valve or 505 Games. Terraria and its associated assets belong to their respective rights holders. No proprietary game assets are included.
