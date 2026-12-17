---
name: toc-implement
description: "Implement an approved Touch of Cthulhu task with minimal changes, focused tests, and evidence-based completion checks."
---

**English** | [Português brasileiro](../../../docs/pt-BR/.agents/skills/toc-implement/SKILL.md)

# Implement and verify

1. Read AGENTS.md and CODEX.md; inspect existing changes and the affected source and callers. Confirm task scope, owner and base before modifying anything.
2. Follow the existing architecture and Ponytail rules. For new behavior, prefer a focused failing test or reproducible check first where practical, then the smallest correct change. Keep unrelated refactors separate.
3. Preserve input neutralization, bounded transitions, session validation and least privilege. Check both ends and shared synthetic vectors when changing TOCP serialization or session behavior. No live gamepad injection, system settings or device tests without authorization.
4. Run relevant formatting, static checks, unit tests and builds available in the environment. Read actual output and report exact commands, exit status and meaningful failures. Re-run relevant checks after fixes. A mocked result, build, device installation and gameplay validation are distinct evidence.
5. Update affected technical documentation, then use toc-handoff for material checkpoints. Request toc-review for critical changes; do not merge or push without the applicable authorization. Never claim success beyond observed evidence.

References: [Superpowers test-driven development and verification](https://github.com/obra/superpowers), [Ponytail](https://github.com/DietrichGebert/ponytail).
