# Project scope and engineering priorities

Touch of Cthulhu is intended for players who know Terraria Mobile controls but want to play their own desktop copy on GNU/Linux. The phone is a dedicated landscape touchscreen controller with a dark background. The PC displays the game.

## Initial requirements

- Android touchscreen input using Kotlin and a native multitouch UI.
- Linux receiver in Go, with a virtual gamepad via uinput.
- Local Wi-Fi and USB networking; no cloud service, Android root or mobile game purchase.
- Vanilla Steam Terraria compatibility for core controls, without mods or game file changes.
- Movement, jump, aim, use/attack, hotbar selection and inventory navigation; validate mappings in the actual game.
- Prioritize input responsiveness and predictable release of controls on disconnect.
- Do not grant unrestricted uinput access in the eventual installation procedure.

## Non-goals for the first playable prototype

- Real-time item data or mirrored inventory on the phone.
- Distribution or extraction of proprietary game assets.
- Video streaming, crossplay, Bluetooth or support for other games.
- Adding Rust or C without measured need.
- Claims of zero latency or complete compatibility before validation.

## Testing

Measure packet RTT distribution (median, p95, p99 and maximum), jitter, missing acknowledgments, out-of-order and duplicate inputs, watchdog behavior, and touch-to-display response separately. Test concurrent touches, brief button presses, network interruptions, extended sessions and actual gameplay. Compare USB with Wi-Fi; do not assume either meets a latency target without measurements.

## Licensing and assets

GPL-3.0 applies to the project's original code, not to third-party game assets. Use original UI artwork initially. Do not copy proprietary sprites, logos, source code, saves or game files into the repository or release packages. Investigate permissions and applicable terms before any optional local asset import.

## Receiver language decision

Go remains the primary Linux receiver language; Kotlin remains the planned Android implementation. The Rust proof of concept is retained for comparison, not as a production dependency. Initial separate Wi-Fi tests measured median observed RTTs of 8.67 ms (Go) and 8.68 ms (Rust), using the same polling-based Python sender. This does not demonstrate a performance advantage for either language. Go is selected for the already validated in-game movement, implementation simplicity and maintainability. Revisit only if profiling and reproducible benchmarks demonstrate a meaningful limitation.
