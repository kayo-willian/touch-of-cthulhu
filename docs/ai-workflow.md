# AI-assisted development

Touch of Cthulhu uses a maintainer-led development workflow. AI tools assist development and review; they are not runtime dependencies.

## Team

```mermaid
flowchart TD
    M["Maintainer<br/>Direction and gameplay validation"]
    C["ChatGPT<br/>Planning, coordination and review"]
    Q{"Codex available?"}
    X["Codex CLI<br/>Primary executor"]
    subgraph O["OpenCode · fallback executor"]
        S["SubQ Savant 1.4<br/>Orchestrator"]
        D["DeepSeek V4.1 Flash<br/>Developer"]
        I["Iceman<br/>Independent reviewer"]
        S --> D
        S -. When needed .-> I
    end
    R["Touch of Cthulhu<br/>Code and shared documentation"]
    M --> C --> Q
    Q -->|Yes| X
    Q -->|No| S
    X --> R
    D --> R
    I -. Findings .-> S
    S --> R
    R -. Handoff .-> C
```

All agents follow the [Ponytail](https://github.com/DietrichGebert/ponytail) principles in [AGENTS.md](../AGENTS.md). OpenRouter is an optional model provider; the initial OpenCode team uses models offered directly by OpenCode.

## Shared workflow

1. The maintainer and ChatGPT define one task and its acceptance criteria.
2. Codex is the primary local executor. When unavailable, OpenCode takes over the same task, not a duplicate. Savant coordinates DeepSeek and requests Iceman review only where warranted.
3. Read AGENTS.md, [CODEX.md](../CODEX.md) and the relevant source on the actual branch before editing. Inspect unfinished work and preserve local changes.
4. Implement the smallest complete change, run focused tests, and review critical changes independently.
5. Update CODEX.md before every handoff or interruption: branch/base, owner, work done, exact test results, outstanding risks and next action. Update affected technical documentation when behavior changes.

Switch executors only after reconciling the current work. Do not run overlapping implementations or repeat audits without a reason. Respect Git authorization and obtain approval for real-device tests. Never expose credentials or sensitive local data.
