---
name: toc-debug
description: "Investigate a Touch of Cthulhu failure or regression systematically before proposing a fix, especially input, UDP, TLS, Android lifecycle or Linux receiver issues."
---

**English** | [Português brasileiro](../../../docs/pt-BR/.agents/skills/toc-debug/SKILL.md)

# Debug with evidence

1. Read AGENTS.md, CODEX.md and the current implementation. Establish expected and observed behavior, exact environment, baseline and a safe reproduction. If reproduction is unavailable, state that.
2. Trace the failing boundary: touch event, logical state, buffer, serialization, transport, session validation, uinput, Steam Input or visible gameplay. Do not confuse acknowledgments or evdev output with game behavior.
3. Collect the minimum safe evidence and test one hypothesis at a time. Prefer synthetic vectors, fake output, isolated loopback and focused logs; do not publish real tokens or private captures. Do not alter the device, firewall or game configuration without permission.
4. Demonstrate the cause before broad fixes. Add a focused regression test when possible and make a minimal correction. If the cause remains unknown, report uncertainty rather than guessing.
5. Re-run the reproduction and relevant regression checks using toc-implement's verification procedure. Record remaining risks in the checkpoint.

Reference: [Superpowers systematic debugging](https://github.com/obra/superpowers/tree/main/skills/systematic-debugging).
