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
  <a href="#current-status"><img src="https://img.shields.io/badge/Status-In%20Development-795638?style=flat-square&amp;labelColor=44362e" alt="In development" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-28685e?style=flat-square&amp;labelColor=44362e" alt="GPL-3.0" /></a>
  <a href="docs/scope.md"><img src="https://img.shields.io/badge/Terraria-Vanilla-28685e?style=flat-square&amp;labelColor=44362e" alt="Terraria vanilla" /></a>
  <a href="docs/scope.md"><img src="https://img.shields.io/badge/Android-No%20Root-28685e?style=flat-square&amp;labelColor=44362e" alt="Android no root" /></a>
  <a href="docs/validation.md"><img src="https://img.shields.io/badge/Hardware-Tested-28685e?style=flat-square&amp;labelColor=44362e" alt="Hardware tested" /></a>
  <a href="docs/validation.md"><img src="https://img.shields.io/badge/Receiver-No%20sudo-28685e?style=flat-square&amp;labelColor=44362e" alt="Receiver unprivileged" /></a>
</p>

**Touch of Cthulhu (ToC)** is an open-source Android touchscreen controller for Terraria on GNU/Linux, inspired by the original mobile controls.

I've always loved Terraria, but having played primarily on mobile, I never felt comfortable with keyboard and mouse controls. Touch of Cthulhu was born from that experience and the desire to make the PC version more accessible to players who are accustomed to touchscreen controls.

The goal is to recreate the familiar mobile control experience on an Android phone while the game runs on a GNU/Linux PC, without game streaming, mandatory mods or Android root access.

> **Work in progress.** The project is under active development. A functional prototype has been tested on real hardware, but the application is not ready for a stable release.

### Combat mode

![Phase 3.3 combat layout with ten hotbar slots and two thumbsticks](docs/design/previews/phase-3.3-combat.jpg)

### Mouse mode

![Phase 3.3 navigation layout with a relative touchpad and independent mouse buttons](docs/design/previews/phase-3.3-mouse.jpg)

*Actual Phase 3.3 screenshots captured on the Galaxy A34 by the maintainer, showing the optional local theme. The screenshots are unchanged; the public source build uses independent artwork. See [device feedback and the combat layout without mouse mode](docs/design/README.md#phase-33-device-feedback).*

## Features

- Native Android touchscreen controls with multitouch support.
- Character movement, combined aiming and item use, jumping and inventory opening.
- Local Wi-Fi communication with a virtual gamepad and optional restricted keyboard and mouse on GNU/Linux.
- Ten hotbar shortcuts, quick actions, local aim mode and experimental two-thumb flight.
- Opt-in relative touchpad, independent left/right mouse buttons, held clicks and dragging.
- Input release safeguards and experimental connection watchdog.
- Experimental six-digit PIN pairing over pinned TLS 1.3, authenticated UDP input and connection feedback.

The [Phase 3.2 preview](docs/design/README.md#phase-32-preview) adds ten numbered hotbar targets, quick actions, an aim-mode switch and independent item use. The [Galaxy A34 device trial](docs/validation.md#phase-32-galaxy-a34-trial) partially validated the earlier version. The maintainer approved the revised visual design. Functional and ergonomic checks remain open. See the [actual Android screenshot and pending revisions](docs/design/README.md#phase-32-device-feedback).

The experimental [Phase 3.3 touchpad](docs/validation.md#phase-33-local-navigation-trial) requires **Enable touchpad (-mouse)** and the [matching PIN receiver](docs/pairing.md#phase-33-mouse-extension) with `-mouse` alone. It adds a virtual mouse with independent left and right buttons. Simulated output tests passed. The maintainer exercised both modes on the Galaxy A34 and reported a usable initial experience. Individual item and chest interactions, alignment and long-duration reliability remain open.

For the new Android default, pair by PIN with the Go receiver's [`-mobile` option](docs/pairing.md#phase-32-compatibility). This enables a restricted virtual keyboard alongside the gamepad. Keep Terraria focused. For gamepad-only PIN testing, select **Use classic control layout** and omit `-mobile`.

[Future design work](docs/design/README.md#future-improvements) focuses on control alignment, mouse ergonomics, customization, directional grapple and comfortable two-thumb play.

## Architecture

| Component | Technology |
| --- | --- |
| Android controller | Kotlin |
| Linux receiver | Go and uinput |
| Network communication | TOCP over UDP/IP |
| Experimental receiver and future diagnostics | Rust |
| Auxiliary experiments | Python |

## Touch of Cthulhu Protocol (TOCP)

**TOCP** is a custom application-layer network protocol designed to transmit controller input between Android and GNU/Linux over UDP.

The current prototype supports analog axes, button states, sequence tracking and timeout-based input neutralization. The PIN mode uses pinned TLS 1.3 for pairing and per-session HMAC-SHA256 for UDP input and acknowledgments.

The opt-in TCP3/TOC3 extension adds cumulative relative mouse movement and acknowledged button transitions in a 64-byte authenticated UDP snapshot. TCP1/TOC1 and TCP2/TOC2 remain explicit compatibility modes. Gameplay guides further protocol development.

[Experimental protocol](docs/protocol-poc.md) · [Current wire format](experiments/04-manual-controller/README.md#wire-format)

## Current status

The prototype has been tested with a Galaxy A34, Fedora and vanilla Terraria. Basic multitouch, movement, jumping, combined aim and use, and inventory toggling have been validated through gameplay. Full two-thumb flight and combat, USB networking and long-duration reliability remain to be validated.

The experimental PIN mode has passed a functional hardware smoke test, including ordinary gameplay and disconnect handling. It requires a trusted certificate fingerprint provisioned out of band; UDP input is authenticated, not encrypted. Explicit legacy plaintext-token mode is also retained. Test only on a trusted local network with effective firewall restrictions for TCP and UDP 45678; do not expose the receiver to the internet.

## Try the experimental build

Build from source using the [Android and receiver instructions](experiments/04-manual-controller/README.md#build-and-test). Provision and verify the receiver identity as described in [pairing](docs/pairing.md). For mouse support, use the [isolated session helper](docs/pairing.md#phase-33-local-session-helper) and enable **Enable touchpad (-mouse)** before pairing. No APK is distributed with this checkpoint.

## Contributing

Independent testing on GNU/Linux and Android, Windows receiver feasibility, gameplay feedback, protocol tests and documentation are welcome. See the [open issues](https://github.com/kayo-willian/touch-of-cthulhu/issues?q=is%3Aissue+is%3Aopen+label%3A%22help+wanted%22). Comment before starting overlapping work and read [AGENTS.md](AGENTS.md). Windows and USB networking are exploratory, not supported targets.

## Documentation

- [Changelog](CHANGELOG.md)
- [Pairing, protocol and setup](docs/pairing.md)
- [Project scope](docs/scope.md)
- [Validation and test results](docs/validation.md)
- [Build and test instructions](experiments/04-manual-controller/README.md)
- [Mobile controls research](docs/mobile-controls-research.md)
- [Development guidelines](AGENTS.md) · [Development context](CODEX.md)

## Development

<p align="center">
  <a href="AGENTS.md"><img src="https://img.shields.io/badge/Development-ChatGPT-28685e?style=flat-square&amp;labelColor=44362e" alt="ChatGPT development collaborator" /></a>
  <a href="CODEX.md"><img src="https://img.shields.io/badge/Development-Codex%20CLI-28685e?style=flat-square&amp;labelColor=44362e" alt="Codex CLI development collaborator" /></a>
  <a href="https://opencode.ai/"><img src="https://img.shields.io/badge/Development-OpenCode-28685e?style=flat-square&amp;labelColor=44362e" alt="OpenCode" /></a>
  <a href="docs/ai-workflow.md"><img src="https://img.shields.io/badge/Development-SubQ%20Savant%201.4-28685e?style=flat-square&amp;labelColor=44362e" alt="SubQ Savant 1.4" /></a>
  <a href="docs/ai-workflow.md"><img src="https://img.shields.io/badge/Development-DeepSeek%20V4.1%20Flash-28685e?style=flat-square&amp;labelColor=44362e" alt="DeepSeek V4.1 Flash" /></a>
  <a href="docs/ai-workflow.md"><img src="https://img.shields.io/badge/Development-Iceman-28685e?style=flat-square&amp;labelColor=44362e" alt="Iceman" /></a>
</p>

Developed with ChatGPT, Codex CLI and OpenCode (SubQ Savant 1.4, DeepSeek V4.1 Flash and Iceman), with maintainer-led testing and technical review. See the [AI-assisted development workflow](docs/ai-workflow.md).

## License

Original project code is licensed under [GPL-3.0](LICENSE). Touch of Cthulhu is an independent, unofficial project and is not affiliated with Re-Logic, Valve or 505 Games. Terraria and its associated assets belong to their respective rights holders.
