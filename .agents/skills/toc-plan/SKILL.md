---
name: toc-plan
description: "Plan or coordinate a Touch of Cthulhu task, decide whether to delegate, and define acceptance criteria before non-trivial implementation."
---

**English** | [Português brasileiro](../../../docs/pt-BR/.agents/skills/toc-plan/SKILL.md)

# Plan and coordinate

1. Read the repository's AGENTS.md, CODEX.md, relevant docs and current code. Confirm branch, working tree and the current task owner; distinguish checkpoint from live evidence.
2. Establish the requested outcome, scope boundaries and observable acceptance criteria. Ask the maintainer only when an unresolved decision materially changes the task or requires authorization.
3. For substantial changes, identify affected Kotlin, Go, TOCP or diagnostic interfaces and propose the smallest complete sequence, including focused tests and rollback considerations. Do not introduce speculative abstractions.
4. Codex is the primary local implementation owner while available; Savant takes over when assigned. Select the lowest sufficient execution level defined in AGENTS.md before delegating. Savant handles simple work directly within its permissions, delegates standard implementation to DeepSeek, and requests Iceman's independent review for critical work. Give each the base, files, scope, safety requirements and expected evidence. Do not assign overlapping writes or duplicate the primary task.
5. Record meaningful decisions in the existing project documentation. Use toc-handoff at executor changes. Stop at an actual authorization boundary; a skill never grants permissions.

Reference: [Superpowers planning and delegation](https://github.com/obra/superpowers).
