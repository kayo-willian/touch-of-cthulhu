**English** | [Português brasileiro](pt-BR/ai-workflow.md)

# AI-assisted development

Touch of Cthulhu uses a maintainer-led development workflow. AI tools assist development and review; they are not runtime dependencies.

## Team

```mermaid
flowchart TD
    M["Maintainer<br/>Direction and gameplay validation"]
    C["ChatGPT<br/>Planning, coordination and review"]
    Q{"Local executor needed?"}
    A{"Codex available?"}
    X["Codex CLI<br/>Primary executor"]
    subgraph O["OpenCode · fallback executor"]
        S["SubQ Savant 1.4<br/>Orchestrator"]
        D["DeepSeek V4.1 Flash<br/>Developer"]
        I["Iceman<br/>Independent reviewer"]
        S -->|Standard or critical work| D
        S -. Critical or requested review .-> I
    end
    R["Touch of Cthulhu<br/>Code and shared documentation"]
    M --> C --> Q
    Q -->|No, direct work| R
    Q -->|Yes| A
    A -->|Yes| X
    A -->|No, if justified| S
    X --> R
    D --> R
    I -. Findings .-> S
    S --> R
    R -. Handoff .-> C
```

All agents follow the [Ponytail](https://github.com/DietrichGebert/ponytail) principles in [AGENTS.md](../AGENTS.md). OpenRouter is an optional model provider; the initial OpenCode team uses models offered directly by OpenCode.

## Shared workflow

1. The maintainer and ChatGPT define one task and its acceptance criteria.
2. ChatGPT handles direct work when practical. Codex is preferred for local implementation and tests. OpenCode is optional when genuinely needed, including Codex unavailability; it takes over the same task, not a duplicate. Savant coordinates DeepSeek and requests Iceman review only where warranted.
3. Read AGENTS.md, [CODEX.md](../CODEX.md) and the relevant source on the actual branch before editing. Inspect unfinished work and preserve local changes.
4. Implement the smallest complete change, run focused tests, and review critical changes independently.
5. Update CODEX.md before every handoff or interruption: branch/base, owner, work done, exact test results, outstanding risks and next action. Update affected technical documentation when behavior changes.

Switch executors only after reconciling the current work. Do not run overlapping implementations or repeat audits without a reason. Respect Git authorization and obtain approval for real-device tests. Never expose credentials or sensitive local data.

## Execution levels

OpenCode selects the lowest sufficient level for each task according to [the routing policy in AGENTS.md](../AGENTS.md#opencode-execution-levels). Simple work stays with Savant, standard implementation uses DeepSeek, and critical implementation also receives Iceman's focused independent review. Existing permissions, ownership, safety checks and handoff rules remain unchanged.

## Shared skills

The five small project-scoped skills below are original, project-specific procedures informed by Superpowers, Matt Pocock Skills and Addy Osmani Agent Skills. They use the [Agent Skills standard](https://agentskills.io/specification) and live in [`.agents/skills/`](../.agents/skills/). Codex and OpenCode can discover this common directory. ChatGPT reads the same files from GitHub when coordinating. No external installer, hook, executable or extra framework is required.

| Skill | Use |
| --- | --- |
| [toc-plan](../.agents/skills/toc-plan/SKILL.md) | Define acceptance criteria and coordinate ownership/delegation |
| [toc-implement](../.agents/skills/toc-implement/SKILL.md) | Implement and verify scoped changes |
| [toc-debug](../.agents/skills/toc-debug/SKILL.md) | Trace failures and verify root-cause fixes |
| [toc-review](../.agents/skills/toc-review/SKILL.md) | Independently review evidence and risk |
| [toc-handoff](../.agents/skills/toc-handoff/SKILL.md) | Preserve work in CODEX.md at checkpoints and transfers |

| Collaborator | Default responsibilities and skills |
| --- | --- |
| ChatGPT | `toc-plan`, `toc-review`, `toc-handoff`; use implementation/debug skills when directly implementing |
| Codex CLI | `toc-plan`, `toc-implement`, `toc-debug`, `toc-review`, `toc-handoff` as needed |
| SubQ Savant | `toc-plan`, `toc-review`, `toc-handoff`; delegate implementation/debugging when beneficial |
| DeepSeek | `toc-implement`, `toc-debug`, `toc-handoff`; report evidence to Savant |
| Iceman | `toc-review`; report findings to Savant, remaining read-only |

The table assigns responsibilities, not new tool permissions. Agents follow AGENTS.md even when no skill is selected. Native loading is preferred; directly read the named SKILL.md if a skill tool is unavailable or denied. Do not bypass denied tools or permissions. There is no requirement to load every skill for every task. The maintainer keeps final authority and does not need to invoke skills manually.

### Local adoption

When the active executor has a clean or safely reconciled working tree, bring this documentation commit into the working branch using the existing Git workflow. Restart Codex/OpenCode sessions if necessary for discovery. Check that the five skill names are available (or readable directly), and perform a read-only planning/review exercise before relying on native invocation. Local OpenCode configuration remains untouched; existing permission rules still apply. No live tests or product changes are required.

### Upstream references

- [Superpowers](https://github.com/obra/superpowers): planning, scoped delegation, testing, debugging and verification.
- [Matt Pocock Skills](https://github.com/mattpocock/skills): durable handoff.
- [Addy Osmani Agent Skills](https://github.com/addyosmani/agent-skills): engineering review and quality.
