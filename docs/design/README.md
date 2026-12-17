**English** | [Português brasileiro](../pt-BR/design/README.md)

# Mobile design

For the released controller, follow the [user guide](../usage.md). Sections below preserve the design history; earlier captures are not screenshots of the final signed APK.

## Local control textures

Before pairing, open **Advanced settings → Import control textures (.zip)** and select a local ZIP containing exactly the 23 mapped control PNGs at its root. Use the names in [drawable-nodpi](../../android/app/src/main/res/drawable-nodpi), excluding the logo. The earlier local mapping uses 52 × 52 px except for `bag.png` (32 × 32), `flight.png` (28 × 28) and `slots.png` (520 × 52). The ZIP limit is 512 KiB and each PNG must fit in 64 KiB.

The app checks the complete set before replacing its local copy. **Use imported textures** switches between this copy and the bundled artwork. The choice persists across launches. Keep proprietary files out of repository commits and APKs.

## Phase 3.5 control settings

Tap the gear to release all inputs and open the controller menu. **Resume** returns to the same mode. **Disconnect** ends the session. The PC game keeps running.

- **Customize layout** edits the current panel. Tap a target or drag it, then use minus or plus to change its size (65% to 160%, subject to available space). The gear hides or reveals the toolbar. The highlight follows the touch area. Separate red targets before saving.
- **Save** keeps the changes locally. **Cancel** or Back discards the draft. **Reset layout** previews the current panel's defaults. Save to confirm.
- Positions are relative to the usable canvas. The app limits movement at its edges and keeps the gear reachable. If a window change causes targets to overlap, the affected panel uses defaults until the saved positions fit again or the player saves a new layout. Combat and mouse edits remain independent.
- The receiver continues to receive neutral state during configuration. Returning to play requires fresh touches. [Device measurements](../validation.md#phase-35-galaxy-a34-geometry-and-editor) supersede the Phase 3.3 offset investigation below.

## Phase 3.4 setup and app identity

The maintainer approved the new portrait setup, advanced settings and launcher icon on Galaxy A34, and reported normal operation. The controller rotates to landscape after successful pairing. The original hand is shared between branding, setup and launcher resources.

<p align="center">
  <img src="previews/phase-3.4-pairing.jpg" alt="Portrait connection screen" width="230" />
  <img src="previews/phase-3.4-advanced.jpg" alt="Advanced settings expanded" width="230" />
  <img src="previews/phase-3.4-app-icon.jpg" alt="Actual Android launcher icon" width="230" />
</p>

*Original maintainer-supplied Galaxy A34 captures from the Phase 3.4 trial. The appearance is approved; no further redesign is planned for this setup screen.*

See the [validation record](../validation.md#phase-34-setup-and-rotation-trial-pending) for reported results and remaining formal lifecycle checks.

## Phase 3.3 device feedback

The maintainer exercised both combat and navigation modes on Galaxy A34 on 2026-12-16. The approved visual direction is preserved. MOUSE/FIGHT is independent of BAG; the phone does not know the actual game state.

![Actual Phase 3.3 combat mode on Galaxy A34](previews/phase-3.3-combat.jpg)

![Actual Phase 3.3 mouse navigation mode on Galaxy A34](previews/phase-3.3-mouse.jpg)

![Actual Phase 3.3 combat layout without mouse mode enabled](previews/phase-3.3-classic.jpg)

*Three original 1170 × 540 Android screenshots supplied and published by the maintainer: combat with the MOUSE switch, mouse navigation, and the mobile combat layout without the mouse switch. These show an earlier local theme. The official build ships independent artwork and supports local import; the signed APK is distributed through Releases, without extracted game resources.*

The maintainer reported that the touchpad works well enough to play, although it requires some adaptation. Its rectangular surface and the mode switch can be refined later. The Phase 3.3 combat capture shows the historical inward offset (corrected in Phase 3.5): the jump center is near (1035, 375) rather than the mobile reference (1096, 361); the right stick is near (937, 442) rather than (990, 434). Phase 3.5 identified mandatory gesture insets as the cause and corrected the default geometry; see [measured results](../validation.md#phase-35-galaxy-a34-geometry-and-editor).

Slide on the touchpad with one finger and press LEFT/RIGHT with another. Hold LEFT while moving to drag. Use FIGHT to return to combat. Mouse sensitivity and individual inventory, chest and item actions still need focused tests.

## Phase 3.2 device feedback

**Partially validated on the Galaxy A34.** The maintainer approved the general design, direct selection of all ten slots, full map, minimap and inventory opening. The [session record](../validation.md#phase-32-galaxy-a34-trial) separates gameplay observations from virtual device events. Potion and buff effects still need in-game validation.

![Actual Galaxy A34 screenshot of the Phase 3.2 controller, with numbered hotbar, two sticks and additional action buttons](previews/phase-3.2-device.webp)

*Actual Android screenshot supplied by the maintainer during the December 16, 2026 device trial. This records the partially validated layout before the requested revisions, not a final approved interface.*

The following requests record that trial. The current candidate below supersedes the horizontal hotbar request.

- Arrange the hotbar in one horizontal row, numbered 1 through 10 from left to right. Keep the direct shortcuts.
- Reduce the visual size of the controls while keeping comfortable touch targets. Move smaller zoom buttons near the bottom, following the mobile references.
- Keep analog inventory navigation. Add a left-click equivalent to pick up and place items and a right-click equivalent to open presents, boss bags and other usable items. The current gameplay interaction button does not cover these inventory actions.
- Preserve press-to-grapple and add directional aiming by dragging the hook control in a later iteration.
- Add pause and settings controls.

## Phase 3.2 preview

![Two columns of hotbar buttons with action groups around both sticks](previews/phase-3.2.png)

*Earlier desktop rendering using the Android artwork and compiled Kotlin layout at 1170 × 540. This preview assumes zero system insets. The [Phase 3.1 capture](#phase-31-on-android) below is from a real phone.*

The default mobile layout needs PIN pairing with the [matching receiver mode](../pairing.md#phase-32-compatibility). The current candidate places the sticks near the lower corners and moves the zoom buttons inward from each thumb group. The left cutout counts toward the thumb margin. In narrow windows the layout scales down as a unit to keep the two groups apart.

| Position | Touch action |
| --- | --- |
| Upper left, beside BAG | Rows from top to bottom are 10/9, 8/7, 6/5, 4/3 and 2/1. Each sends its number-row key, with 0 for slot 10. The yellow outline remembers the last local slot press until reset. The key releases on lift. Lift before choosing another slot. |
| Outside MOVE, top to bottom | Interact / Secondary Action (hand), Smart Select (pick), Aim mode |
| Inside MOVE, top to bottom | Quick Heal, Quick Mana, Quick Buff |
| Inside AIM, top to bottom | Grapple, independent Use Item, Lock-on |
| Outside AIM, top to bottom | Jump, Mount, Smart Cursor |
| Upper right, left to right | Cycle minimap style, full map |
| Bottom, inside the thumb groups | Zoom out on the left, zoom in on the right |

Start a touch on the small chevrons above the MOVE center to hold Jump while steering. Keep that finger down and use AIM with the other thumb. Sliding through the chevrons after starting elsewhere does not engage Jump. Lifting the movement finger releases its jump request. The dedicated Jump button works independently.

The gold spark in the crosshair means **Aim + Use**. Tap it to switch to **Aim Only** (teal ring). This changes only how the phone interprets the right stick. In combined mode, USE engages at 20% travel and releases at 15%. The separate use button holds the same trigger in either mode. Releasing one source leaves the other active. A new session starts in combined mode.

The hand sends the profile's gamepad B binding. Terraria decides whether that means interaction, alternate use or grapple. The dedicated hook uses E. Check the [binding conflicts](../validation.md#phase-32-binding-checks) before testing. Feedback reflects local presses, the last requested slot and aim mode. It cannot display item contents, availability, cooldowns, active targets or the game's selected slot.

### Reference observations

The maintainer supplied ten private mobile screenshots. Four play views show a two-column, five-row belt, smaller buttons flanking the sticks and different aim faces, item choices, zoom levels and map visibility. An inventory view keeps controls below the grid. A layout view places player storage and chest storage side by side. The remaining four show preset selection, an editor overview and individual movement and aim settings. They expose analog, button and radial types, a size slider and a per-control multitouch option.

The two copies of the approved Phase 3.1 capture matched byte for byte. Its sticks occupy more of the screen than the mobile reference. The prototype keeps that reach and replaces the concept's horizontal belt with the vertical layout. The zoom pair sits beside the maps to keep the lower center clear. No game images, fonts or extracted artwork are part of this design.

## Phase 3.1 on Android

![Galaxy A34 screenshot showing the movement stick, aim and use stick, jump chevrons and bag](previews/terramobile.png)

*Actual Android screenshot from the Galaxy A34. The maintainer [approved Phase 3.1](../validation.md#phase-31-mobile-experience-2026-12-16) on 2026-12-16.*

The left stick moves the character. The right stick aims and uses the equipped item. The double chevron above and outside the right stick controls jump, and the satchel at the upper left toggles inventory. The hand in the center is the project symbol. The controls leave room for screen cutouts and system gestures.

A turquoise ring marks a held control. The right ring turns amber when the controller sends USE. These cues describe local input. The phone cannot see which item is equipped or whether the inventory is open.

Select **Use classic control layout** before connecting to use the previous layout for one session.

<a id="future-improvements"></a>

## Deferred design ideas

The following are historical proposals and remaining validation ideas, not scheduled development or launch requirements.

- **Movement and flight.** Evaluate the chevron start gesture against an upward swipe and hold. Check sustained flight, platforms, ropes and cancellation.
- **Multitouch and radials.** Let players enable sliding per control. Define which actions stay held as a finger crosses another target and release all its actions on lift or cancel. Support analog sticks, digital buttons and radial sectors with a neutral center, visible selection and cancel gesture.
- **Inventory and cursor.** Refine the implemented manual mouse mode, validate precision, pickup, placement, transfer and cancellation. Preserve explicit FIGHT/MOUSE switching and neutralization. The player must verify the actual item and destination on the PC.
- **Chests and crafting.** Validate opening and closing a chest, moving between storage and inventory, depositing, withdrawing, choosing a recipe and crafting. Require deliberate confirmation for bulk actions. Keep these separate from the current single interaction binding. Do not guess which panel is open.
- **Settings and layout editor.** Phase 3.5 implements individual positioning, sizing and reset. Earlier proposals for profiles, remapping, removal and undo are outside the initial release.
- **Personalization.** Offer independently drawn cosmic icons inspired by Terraria and the Moon Lord. Refine reach and contextual actions in device trials. Add buttons only after confirming the bindings and their behavior in the intended mode.

## Concept v1

The maintainer selected the [original AI-generated concept](mobile-layout-v1.png) on 2026-12-15 following the mobile controls research. It guided the dark landscape layout, circular controls and upper-outer jump position. The concept includes additional controls beyond the implemented set.

See [mobile controls research](../mobile-controls-research.md), [validation](../validation.md) and [development context](../../CODEX.md).

## Accessibility and ergonomics

Touch of Cthulhu aims to make PC Terraria playable through a comfortable Android touchscreen controller. Accessibility and ergonomics are product requirements, but the project is experimental and does not claim formal accessibility conformance.

### Current environment and limitations

The prototype has been exercised on a Galaxy A34 with Fedora and vanilla Terraria. Its landscape Canvas controls use touch and multitouch. Screen-reader support, alternative input devices, large-text behavior, color-vision accessibility and use by players with motor impairments have not been systematically evaluated. Full inventory navigation and sustained two-thumb flight/combat regression remain unverified.

### Design priorities

- Provide readable, high-contrast, independently drawn icons with clear labels or accessible descriptions where feasible.
- Use sufficiently large touch targets, safe screen insets and consistent feedback that does not rely on color alone.
- Reduce unnecessary simultaneous touches; make jump/flight gestures and control layouts configurable as development progresses.
- Preserve predictable release, cancellation and neutralization when input or connection is lost.

These are development goals, not claims that the current build implements them.
