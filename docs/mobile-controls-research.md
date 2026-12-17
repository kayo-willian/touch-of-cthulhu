**English** | [Português brasileiro](pt-BR/mobile-controls-research.md)

# Terraria-inspired touch controls: research and design

Research date: 2026-12-15. This is an independent behavioral specification based on public documentation, not a copy of Terraria source code or artwork. The 1.4.5 mobile launch documentation is the design baseline; exact installed PC version and active control profile remain to be verified.

## Historical and architectural findings

DR Studios' February 2026 statement explains that its 2019 mobile release used the PC game source as the foundation for a new touchscreen interface; the team subsequently used the shared game code for its console work. The 1.4.5 release rebuilt the touch editor and introduced customizable radial inputs, sliding multi-touch and primary/secondary action switching. This explains why native mobile controls can depend on game state. ToC is an external input peripheral and does not receive that state.

On Linux, the native PC port uses FNA/XNA-related technology (SteamDB detection); FNA documents SDL controller support. The exact library version and whether Steam Input is translating events on the test machine are not established. The existing uinput/Steam/evtest validation is stronger evidence of compatibility on that machine than generic assumptions about the runtime.

## Reference behavior and implementation plan

| Feature | Native mobile behavior | ToC approach / limitation |
| --- | --- | --- |
| Left stick | Movement and optional upward gestures for jump/flight | Preserve working analog movement; add opt-in swipe/single/double-up jump and independent jump button; test ropes and platforms |
| Right stick | Directional aim and item use; aim-only modes available | Current combined-stick experiment emits right axes and RT; validate actual targeting, add user-controlled aim-only toggle |
| Jump and flight | Hold or stick gestures, configurable | Existing LT hold validated, including wings |
| Secondary action | Action toggle in 1.4.5 changes item-use behavior | Explicit toggle and separately bound alternate action; no automatic item knowledge |
| Smart cursor | Context-sensitive targeting by the game | Map to native gamepad Smart Cursor binding; user controls mode |
| Lock-on | Select/cycle target using built-in game behavior | Bind native lock-on; do not implement target detection or automated combat |
| Heal/mana/buff | Quick actions | Verify gamepad bindings; assign through a dedicated user-configurable PC profile |
| Grapple/mount/interact | Dedicated controls | Map through PC profile; validate directional behavior |
| Hotbar | Touch selection of visible slots | First implement native previous/next or radial selection; direct slot selection investigate PC bindings or keyboard backend, without pretending to know actual selected slot |
| Inventory | Actual item grid, drag/drop and contextual actions | Explicit manual inventory/navigation mode: direction, confirm, cancel, alternate click. No live item icons or counts without game integration |
| Map/zoom | Map controls and gestures | Bind available PC actions; pinch mapping optional |
| Radials | Up to four directional actions on a button | Configurable four-way gesture with release/cancel semantics |
| Sliding multi-touch | Initial button can remain held as finger moves across other enabled controls | Track per-pointer held actions and release on up/cancel/focus loss; opt-in per control; test two-thumb flight and attack |
| Layout | Movable/resizable sticks, buttons, radials, multiple loadouts | Normalized coordinates, safe-area awareness, independently authored icons, profile import/export and layout editor |

## Proposed architecture

Keep Kotlin native input/rendering and Go/uinput. Separate the touch gesture layer, logical action state, versioned transport, PC binding profile and Linux event output. Keep a known-good controller profile and avoid hardcoding all Terraria bindings. Publish original artwork only; do not distribute game textures, sprites, sounds, fonts, code or extracted assets. GPL-3.0 applies to our own code, not Terraria's proprietary content. Permission for any original game assets has not been established.

Use black background, blue/slate circular controls, original pixel-style pictograms, a central unobstructed area and controls clustered near thumbs. A Summoner-oriented optional profile should prioritize directional use, movement, continuous jump/flight, quick heal, lock-on and fast weapon switching. Keep simplified and advanced variants editable. Visual fidelity must not imply live inventory or game-state synchronization.

## PC profile diagnostic

Inspect the selected profile in the tester's own `input profiles.json` (not a downloaded third-party profile). Compare gameplay and UI bindings and aim-related settings. The current capture proves ABS_RX/ABS_RY reach Linux and Steam's tester, but not that the game uses them correctly. `InvisibleCursorForGamepad` was true; visibility alone is not proof of an aiming fault. Test a visible cursor, ranged weapon and whip, Smart Cursor on/off, native gamepad vs Steam Input if necessary. Keep a backup before any configuration edits. Avoid enabling automatic attacks in inventory mode.

## Milestones and acceptance

1. Combat: directional whip attacks, flight and movement together, no stuck inputs, configurable aim/use behavior. Test all four directions and diagonals, opposite movement and aim, disconnect and focus loss.
2. Navigation: reliable confirm/cancel, inventory movement, hotbar switching; test no unintended item use while in navigation mode.
3. Advanced actions and layout: configurable positions/sizes, pixel-style original icons, radial controls, sliding multi-touch, profiles.
4. Transport hardening: authenticated versioned sessions, explicit short transitions, neutral watchdog, measured latency distributions and loss, Wi-Fi and USB. No unverified latency claims.
5. Optional research: game-state integration (separate, opt-in, would change the vanilla/no-mod constraint). Do not make this a prerequisite.

The current combined aim/use APK is still being tested. No code or game configuration was changed as part of this research.

## Sources

- DR Studios, February 2026 development history: https://forums.terraria.org/index.php?threads/terraria-state-of-the-game-february-2026.148264/
- Official 1.4.5 launch post, mobile and console features: https://forums.terraria.org/index.php?threads/terraria-1-4-5-bigger-boulder-available-now.145773/
- October 2025 editor preview: https://forums.terraria.org/index.php?threads/terraria-state-of-the-game-october-2025.145085/
- Official wiki game controls (mobile section contains older material): https://terraria.wiki.gg/wiki/Game_controls
- Mobile version history: https://terraria.wiki.gg/wiki/Mobile_version_history
- Settings: https://terraria.wiki.gg/wiki/Settings
- Lock-on: https://terraria.wiki.gg/wiki/Lock_on
- FNA controller documentation: https://github.com/FNA-XNA/docs/blob/main/docs/4%3A-FNA-and-Windows-API.md
- SteamDB technology detection (third-party): https://steamdb.info/app/105600/config/
