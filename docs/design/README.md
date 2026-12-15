# Mobile design

## Concept v1

The approved visual reference for the next Android controller prototype is `mobile-layout-v1.webp` (2048 × 945). The maintainer selected this AI-generated concept on 2026-12-15 following the mobile controls research. It is a design reference, not a screenshot of a working build.

The image should be committed unchanged at `docs/design/mobile-layout-v1.webp`.

### Direction

- Landscape, dark background, no game streaming or simulated game state.
- Two large analog sticks, circular pixel-inspired controls on surrounding arcs and an upper-outer jump button.
- Project hand symbol in the unobstructed center.
- Keep the current working preset as a fallback.
- Implement only controls supported by the existing receiver first; additional actions, direct hotbar selection and inventory navigation are not yet implemented or validated.
- Test left-thumb swipe-and-hold flight with independent right-thumb aiming and use before expanding TOCP.

The numbered belt and additional buttons are conceptual. They must not imply actual item contents or verified absolute slot selection. Use independent artwork rather than extracted Terraria assets. The concept does not establish copyright clearance for any future shipped art.

See [mobile controls research](../mobile-controls-research.md), [validation](../validation.md) and [development context](../../CODEX.md).
