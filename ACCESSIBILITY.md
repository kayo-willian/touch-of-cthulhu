# Accessibility

Touch of Cthulhu aims to make PC Terraria playable through a comfortable Android touchscreen controller. Accessibility and ergonomics are product requirements, but the project is experimental and does not claim formal accessibility conformance.

## Current environment and limitations

The prototype has been exercised on a Galaxy A34 with Fedora and vanilla Terraria. Its landscape Canvas controls use touch and multitouch. Screen-reader support, alternative input devices, large-text behavior, color-vision accessibility and use by players with motor impairments have not been systematically evaluated. Full inventory navigation and two-thumb flight/combat remain incomplete.

## Design priorities

- Provide readable, high-contrast, independently drawn icons with clear labels or accessible descriptions where feasible.
- Use sufficiently large touch targets, safe screen insets and consistent feedback that does not rely on color alone.
- Reduce unnecessary simultaneous touches; make jump/flight gestures and control layouts configurable as development progresses.
- Preserve predictable release, cancellation and neutralization when input or connection is lost.

These are development goals, not claims that the current build implements them.

## Reporting barriers

Use the [issue tracker](https://github.com/kayo-willian/touch-of-cthulhu/issues/new/choose) to report an accessibility or usability problem. Include the relevant device, screen orientation, affected control, expected behavior and a description of the barrier. Share only non-sensitive screenshots or logs. No medical or disability disclosure is required.
