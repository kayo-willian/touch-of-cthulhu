**English** | [Português brasileiro](pt-BR/scope.md)

# Project scope and engineering priorities

Touch of Cthulhu is intended for players who know Terraria Mobile controls but want to play their own desktop copy on GNU/Linux. The phone is a dedicated landscape touchscreen controller with a dark background. The PC displays the game.

## Original requirements and release scope

- Android touchscreen input using Kotlin and a native multitouch UI.
- Linux receiver in Go, with a virtual gamepad via uinput.
- Local networking; Wi-Fi exercised, USB networking exploratory. No cloud service, Android root or mobile game purchase.
- Vanilla Steam Terraria compatibility for core controls, without mods or game file changes.
- Movement, jump, aim, use/attack, hotbar selection and inventory navigation; validate mappings in the actual game.
- Prioritize input responsiveness and predictable release of controls on disconnect.
- Do not grant unrestricted uinput access in the eventual installation procedure.

## Non-goals for the initial release

- Real-time item data or mirrored inventory on the phone.
- Distribution or extraction of proprietary game assets.
- Video streaming, crossplay, Bluetooth or support for other games.
- Adding Rust or C without measured need.
- Claims of zero latency or complete compatibility before validation.

## Validation approach (deferred extended testing)

Measure packet RTT distribution (median, p95, p99 and maximum), jitter, missing acknowledgments, out-of-order and duplicate inputs, watchdog behavior, and touch-to-display response separately. Test concurrent touches, brief button presses, network interruptions, extended sessions and actual gameplay. Compare USB with Wi-Fi; do not assume either meets a latency target without measurements.

## Licensing and assets

GPL-3.0 applies to the project's original code, not to third-party game assets. The official APK ships independent UI artwork and supports local texture ZIP import. Do not copy proprietary sprites, logos, source code, saves or game files into the repository or release packages. Users are responsible for the rights to files they import. See the [texture pack guide](usage.md#local-control-textures).

## Receiver language decision

Go remains the primary Linux receiver language; Kotlin is the implemented Android client. The Rust proof of concept is retained for comparison, not as a production dependency. Initial separate Wi-Fi tests measured median observed RTTs of 8.67 ms (Go) and 8.68 ms (Rust), using the same polling-based Python sender. This does not demonstrate a performance advantage for either language. Go is selected for the already validated in-game movement, implementation simplicity and maintainability. Revisit only if profiling and reproducible benchmarks demonstrate a meaningful limitation.


## Architecture

| Component | Technology and role |
| --- | --- |
| Android controller | Kotlin: native UI, touch ownership and local input modes |
| GNU/Linux receiver | Go and uinput: session validation and virtual devices |
| Network communication | [TOCP over UDP/IP](tocp.md), with pinned TLS PIN pairing over TCP |
| Diagnostics and protocol experiments | Rust: historical receiver comparison; independent diagnostics deferred |
| Auxiliary tooling | Python: historical sender, experiments and automation |

The verified initial desktop target is Linux amd64 (Fedora, Steam and vanilla Terraria). The receiver has been tested with normal-user uinput access; rootless receiver operation depends on correct device permissions. USB networking and Windows receiver feasibility remain exploratory.

## Released controller and controls

The Galaxy A34 trials confirmed basic multitouch, movement, jumping, combined aim and use, and inventory toggling. The expanded mobile layout adds ten hotbar shortcuts, quick actions, aim-only mode, independent item use and an experimental chevron-start flight gesture. The Phase 3.3 mouse extension adds an explicit local navigation mode, relative touchpad and independent left/right clicks and holds. The maintainer approved Phase 3.5 controls, layout alignment, imported artwork and customization during gameplay and also validated the virtual mouse outside the game.

See [mobile design and actual device feedback](design/README.md), [validation](validation.md) and [pairing mode compatibility](pairing.md). Keep the game focused because virtual keyboard and mouse events can reach other applications. The phone does not read game state. The [v0.0.1 experimental pre-release](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1) includes a signed APK and Linux package. The complete signed-release device and packaged live-LAN regression remain unverified.

For builds and tests, follow the [receiver and Android instructions](../receiver/README.md). Provision the receiver fingerprint before pairing; for the optional mouse mode, use the [isolated session helper](pairing.md#phase-33-local-session-helper). The receiver flags `-mobile` and `-mouse` are separate modes. Select **Use classic control layout** and omit both flags for classic PIN mode.

## Repository layout

| Path | Responsibility |
| --- | --- |
| android/ | Official Kotlin client, resources and Android tests |
| receiver/ | Go receiver, authentication and shared wire test vectors |
| start.sh, install.sh, build.sh | Linux launcher, per-user installation and build |
| scripts/release.sh | Signed Android and Linux distribution packaging |
| assets/branding/ | Project branding |
| docs/ | User guide, protocol, architecture, design and test evidence |
| experiments/ | Historical Go, Python and Rust experiments; not required to run the release |
| AGENTS.md, CODEX.md, .agents/skills/ | Internal development continuity |

Initial development is complete; exploratory work is not a commitment to future releases.
