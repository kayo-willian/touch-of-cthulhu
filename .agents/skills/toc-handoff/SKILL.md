---
name: toc-handoff
description: "Preserve project continuity at a task checkpoint, interruption, agent switch or session end; update CODEX.md and relevant documentation without inventing evidence."
---

**English** | [Português brasileiro](../../../docs/pt-BR/.agents/skills/toc-handoff/SKILL.md)

# Transfer work

1. Inspect the actual branch, base/head, status and relevant diff with available tools. Explicitly label any remote-only view or inaccessible local state.
2. Update the existing CODEX.md checkpoint (do not create a competing memory file): current owner and task, branch/base, completed and unfinished work, affected files, decisions, constraints, exact executed tests and results, blockers and one concrete next action.
3. Update relevant technical documentation when behavior changes; update README.md only for verified public status. Keep historical evidence intact. Do not include secrets, private logs or personal captures.
4. When transferring to another agent, identify the required next skill and acceptance criteria. Reconcile current edits and hand over the same task rather than restarting it. If read-only, return the checkpoint to the owner for recording.
5. Never present planned work as implemented or imply a commit, build, hardware check or gameplay test occurred unless verified. Respect existing Git and device permissions.

Reference: [Matt Pocock handoff](https://github.com/mattpocock/skills/tree/main/skills/productivity/handoff).
