---
name: toc-review
description: "Independently review a Touch of Cthulhu change for correctness, security, input safety, maintainability and test evidence; use read-only review when assigned to Iceman."
---

**English** | [Português brasileiro](../../../docs/pt-BR/.agents/skills/toc-review/SKILL.md)

# Focused independent review

1. Read AGENTS.md, CODEX.md, the actual diff against its stated base, relevant callers and the acceptance criteria. Review only the assigned scope; do not repeat a whole-project audit without a reason.
2. Check behavior and edge cases, protocol compatibility and bounds, concurrency and Android lifecycle, input neutralization and partial failures, security and privilege boundaries, simplicity, and tests/documentation.
3. Examine exact evidence from the executor. If permitted, run focused independent checks; otherwise identify unverified claims explicitly. Iceman is read-only: do not edit or execute shell commands. Never infer gameplay from compilation or network output.
4. Report actionable findings first, ordered by severity, with file/line or code reference, impact, triggering condition and a proposed correction. Separate blockers from optional improvements and state the scope inspected.
5. Report whether the reviewed evidence supports the acceptance criteria, what remains unverified, and any required decision requiring my approval. Return findings to the implementation owner; never independently merge, deploy or change permissions.

References: [Addy Osmani code review and quality](https://github.com/addyosmani/agent-skills/tree/main/skills/code-review-and-quality), [Superpowers verification](https://github.com/obra/superpowers/tree/main/skills/verification-before-completion).
