# AI-assisted development

Touch of Cthulhu uses a maintainer-led, multi-agent development workflow. AI tools assist with development and review; they are not runtime dependencies of the controller or receiver.

## Team

```mermaid
flowchart TD
    M["Maintainer<br/>Project direction and gameplay validation"]
    C["ChatGPT<br/>Architecture, development and coordination"]
    X["Codex CLI<br/>Implementation, testing and debugging"]
    subgraph O["OpenCode"]
        S["SubQ Savant 1.4<br/>Orchestrator"]
        D["DeepSeek V4.1 Flash<br/>Developer"]
        I["Iceman<br/>Independent reviewer"]
        S --> D
        S --> I
    end
    R["Touch of Cthulhu<br/>Repository and shared context"]
    P["Ponytail<br/>Shared engineering principles"]
    M --> C
    M --> X
    M --> S
    C --> R
    X --> R
    D --> R
    I -. Review findings .-> S
    S --> R
    P -.-> C
    P -.-> X
    P -.-> S
    P -.-> D
    P -.-> I
```

The OpenCode team is experimental. Its first read-only trial reported successful delegation to both subagents and consolidation of their findings. Model assignments may change based on demonstrated results. OpenRouter is available as an optional model provider; the initial team uses models offered directly by OpenCode.

## Shared workflow

1. The maintainer defines the task and acceptance criteria.
2. The assigned agent reads [AGENTS.md](../AGENTS.md), [CODEX.md](../CODEX.md) and the relevant source at the current revision.
3. Implement the smallest complete change. Delegate only when useful, avoiding overlapping edits.
4. Run relevant tests and independently review critical changes, especially authentication, networking and input safety.
5. Record results, limitations and handoff context. Respect task-specific Git permissions; the maintainer approves real-device validation.

All agents follow the [Ponytail](https://github.com/DietrichGebert/ponytail) principles defined in AGENTS.md: reuse before adding code, avoid speculative complexity, preserve security and test required behavior.

Never expose credentials, private captures or sensitive local data to model providers. AI assistance does not replace maintainer approval or evidence from actual tests.
