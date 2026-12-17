**English** | [Português brasileiro](docs/pt-BR/AGENTS.md)

# Touch of Cthulhu | Agent guidelines

## Purpose and scope

Touch of Cthulhu (ToC) is an independent Android touchscreen peripheral for vanilla Terraria on GNU/Linux. The experience should closely resemble Terraria Mobile controls while the PC renders the game. It is not a generic gamepad or streaming application.

- Preserve Android without root, local networking, vanilla gameplay, and no mandatory mods or external servers.
- Prioritize predictable input, low latency, safe release, and comfortable two-thumb combat. The Summoner use case (directional whips, movement and sustained wing flight together) is a central acceptance scenario.
- Treat the mobile layout, original pixel-style artwork, gestures and ergonomics as product requirements, not decorative polish. Evolve them alongside functional validation.
- The external controller does not know the internal game state. Do not imply live inventory, automatic targeting or confirmed game/UI state. Optional integrations require a separate decision.

## Collaboration and continuity

The repository is a personal open-source project, not a community development initiative. Do not solicit external contributions, testing, feedback or assistance, create public issues, or establish community workflows unless the maintainer explicitly requests it. Keep technical planning and validation in the existing project documents and local backlog. Preserve the GPL-3.0 license and historical attribution.

ChatGPT, Codex CLI and OpenCode are development collaborators. OpenCode's experimental team uses SubQ Savant as orchestrator, DeepSeek as developer and Iceman as reviewer; roles and models can change. All agents must follow this file, including delegated tasks. The maintainer owns product decisions and real gameplay validation.

- ChatGPT may research, design, review, document and implement changes through GitHub.
- Codex CLI is an active implementation and review partner, particularly for extensive tasks, local development, debugging, builds, automated tests, profiling, refactoring and environment inspection. It may also propose architecture and challenge prior decisions. It is not limited to audits.
- ChatGPT may implement directly when practical. Codex is the preferred local executor; OpenCode is optional when genuinely needed, including Codex quota exhaustion, not an automatic or mandatory stage. ChatGPT coordinates with the maintainer. Savant delegates implementation to DeepSeek and requests Iceman review when justified. One active implementation owner and one task at a time. Before switching executors, record unfinished work, branch/base, exact test results, blockers and next action in CODEX.md. Never assume another agent has the same session or local state.
- Before working, read this file and [CODEX.md](CODEX.md), inspect the relevant source and documentation, and verify the actual branch, working tree and remote state. Treat CODEX.md as a dated checkpoint, not proof of current state.
- Coordinate ownership of overlapping files before parallel changes. Reconcile actual diffs and test results; do not overwrite another agent's or the maintainer's work.
- Report changes, evidence, commands, blockers, pending validation and next steps concisely. Update CODEX.md when a milestone or technical decision changes; maintain public status in README.md. Long reports may be separate artifacts.
- Do not request a general audit again when existing evidence and a focused inspection suffice.

## OpenCode execution levels

Savant must select the lowest sufficient execution level before delegating. This is a routing decision, not a separate planning phase.

| Level | Team | When to use |
| --- | --- | --- |
| 1 - Simple | Savant alone | Small documentation changes, straightforward questions, focused inspection and trivial low-risk edits within its permissions. |
| 2 - Standard | Savant + DeepSeek | Scoped implementation, ordinary bug fixes, new tests or tasks that need a developer. Savant checks the diff and evidence without commissioning a duplicate audit. |
| 3 - Critical | Savant + DeepSeek + Iceman | Security, authentication, TOCP wire/session changes, concurrency, input neutralization, risky architectural changes or other high-impact work. Iceman performs a focused independent read-only review before completion. |

- For review-only tasks, use only the reviewer needed; do not summon a developer unless a fix is assigned. If Savant lacks permission to edit at level 1, delegate to DeepSeek at level 2 rather than bypassing permissions.
- Escalate when scope, uncertainty, failed verification or risk warrants it. Do not downgrade critical work to save time. If an essential reviewer or required check is unavailable, report the remaining validation as pending.
- Keep one implementation owner, one bounded brief per delegation, and load only relevant skills. Avoid redundant planning, repeated full reviews and agent-to-agent loops. After a fix, recheck the affected findings rather than restarting an audit.
- Report the selected level and a brief reason with the task result; no separate routing document. The maintainer may request additional review. Codex remains the primary executor and follows the same proportionality and independent-review requirements when applicable.

## Shared skills

Use the project-scoped [agent skills](docs/ai-workflow.md#shared-skills) in `.agents/skills/`. Their procedures apply to all collaborators, including delegated tasks. Load only what is relevant; for non-trivial planning or delegation use `toc-plan`, for implementation and evidence use `toc-implement`, for failures use `toc-debug`, for independent review use `toc-review`, and for material checkpoints or executor switches use `toc-handoff`. If native skill discovery is unavailable, read the corresponding SKILL.md directly. ChatGPT reads the same procedures from GitHub when coordinating project work. Skills do not change authorization, ownership, safety rules or existing agent permissions.

## Simplicity (Ponytail)

Apply the maintainer-approved [Ponytail](https://github.com/DietrichGebert/ponytail) approach to every task, including planning, implementation, reviews and documentation, regardless of agent or model.

- Read the affected code and callers first. Solve the entire requested problem, but do not expand its scope.
- Prefer, in order: no new code when unnecessary; existing project code; standard library or native platform features; installed dependencies; minimal readable new code. Justify any new dependency or abstraction by a current requirement.
- No speculative features, unused configuration, redundant wrappers, boilerplate, duplicate reports or unrelated refactors. Prefer deletion when it preserves required behavior. Clarity matters more than line count.
- Fix root causes rather than adding layers of workarounds. Preserve conventions, interfaces, behavior and error handling during simplification. Keep unrelated refactors separate.
- Never reduce security, trust-boundary validation, safe input release, accessibility, real-device calibration or required tests to save code or tokens. Test new non-trivial logic, especially parsing, concurrency and session security.
- Mark deliberate limited shortcuts with `shortcut: <limit>, <when to upgrade>`. Do not hide unfinished work.
- Delegate only when the task benefits from another agent; avoid repeated full audits or duplicate work. Report concrete changes, test results, what was not checked and remaining risks briefly.

## Architecture

| Component | Responsibility |
| --- | --- |
| Kotlin / Android | Native touch handling, multitouch, rendering, gestures, layouts, action state and network client |
| Go / Linux | Official receiver, TOCP sessions, validation, action mapping and uinput output |
| Rust | Independent diagnostics, protocol conformance, benchmarks and robustness testing; historical Rust receiver remains an experiment |
| Python | Historical sender, auxiliary tests and automation; not a required runtime dependency |
| TOCP | Touch of Cthulhu Protocol, a project-specific application-layer protocol over UDP/IP |

Keep gesture processing, logical input, serialization, session handling, game bindings and kernel output separable. Introduce modules incrementally as needed. Do not replace Kotlin/Go, add a second production receiver or introduce a framework merely for language statistics. Propose substantial architecture changes with evidence and obtain maintainer approval.

The initial Linux target is linux/amd64. Other platforms, Android versions and USB networking are not verified merely because they are plausible.

## Safety and protocol rules

- Use least privilege. Check actual uinput access before requesting elevation; never make the device world-writable.
- The explicit legacy UDP token is plaintext and is not production authentication. The default experimental PIN mode uses pinned TLS 1.3 and authenticated, unencrypted UDP; see [pairing](docs/pairing.md). Restrict experimental access effectively to a trusted test peer/network. A narrow allow rule does not override a broad existing allow rule. Do not expose the receiver to the internet.
- Do not alter firewall, udev, Steam, Terraria, system packages or device settings without authorization. Do not initiate real gamepad injection, ADB installation or device integration tests without permission for that task.
- Preserve neutralization on cancellation, disconnect, focus loss, receiver failure and shutdown. Distinguish transport liveness from UI responsiveness; a held input must not expire simply because the finger remains still.
- Preserve short digital transitions as well as fresh continuous state. Avoid stale actions, duplicate execution and unbounded queues. Publish related evdev changes in one logical SYN_REPORT. Test failure and partial-write handling.
- Treat the 23-byte and 30-byte formats as separate historical prototypes, not official TOCP versions. Document changes and compatibility before changing the wire format. Use shared synthetic test vectors across implementations.
- Evaluate established datagram security mechanisms before choosing a production design; do not invent cryptography. Use synthetic tokens in public examples. Never publish secrets, real session tokens, private network details, raw personal captures or game saves.

## TOCP and diagnostics

TOCP is a first-class networking deliverable for the maintainer's portfolio. Develop a dedicated README section and progressively establish a protocol/ directory with a normative versioned specification, byte diagrams, sessions, authentication, transport, reliability, compatibility, performance, test vectors, benchmarks and a Wireshark dissector. Keep historical formats distinguishable from the new specification. Derive requirements from experiments; do not prematurely freeze the wire format.

The planned Rust tool, tentatively toc-diagnostics, should be independently useful: offline parsing and conformance first, then sequence/interval analysis, evdev inspection, structured results and isolated robustness tests as justified. Use Cargo and a lockfile when it becomes a real executable. Rust is not a mandatory dependency of gameplay. Distinguish RTT, interarrival variation, one-way latency and touch-to-display latency; use valid timing methods and report uncertainty.

## Build and testing

Current source build commands, from repository root:

```sh
mkdir -p build
./build.sh
cd android
gradle --no-daemon :app:assembleDebug
```

Use the documented local Gradle installation if gradle is not on PATH (see CODEX.md). Verify tool versions and SDK configuration. Do not claim a Gradle Wrapper, Go module, Cargo project or CI exists until it does.

For each change, run relevant formatting, static checks, compilation and automated tests where feasible. Add focused tests for new behavior. Prefer pure tests and simulated output for protocol/session/input logic. Record exact commands and outcomes; do not report a test as passing if it was not executed. A build is not installation, evdev output is not in-game behavior, and an ACK is not proof of game input.

Gameplay tests require a safe test world and maintainer involvement. Validate eight-direction aim, opposite movement/aim, sustained flight, two-thumb combat, inventory confirmation/cancellation, short presses, focus loss and disconnect. Verify the active game profile and per-game Steam Input configuration before attributing faults to network transport. Change one diagnostic variable at a time.

## Repository and publication

- Preserve historical experiments and dated results. Corrections should be explicit rather than rewriting evidence. Do not reorganize the entire project without a clear need.
- Use English for code, commit messages and canonical documentation. Keep Brazilian Portuguese translations under docs/pt-BR/ and synchronize language links. Communicate with the maintainer in Brazilian Portuguese. Keep prose clear and concise; avoid emojis and decorative em dashes.
- Preserve GPL-3.0 and consistent GPL-3.0-only SPDX identifiers for original code, where applicable. Do not copy or distribute proprietary Terraria artwork, fonts, audio, code or extracted assets. Use independently authored visuals.
- Check status, remote head and diffs before committing. Never reset, clean, force-push, discard changes or expose secrets without explicit authorization. Keep commits coherent. Direct main commits by ChatGPT have been authorized for this project; Codex and OpenCode must follow the current task's Git authorization and must not assume permission to push. No simultaneous uncoordinated writes.
- Do not publish untested features as supported or turn roadmap proposals into factual claims. Record implementation, build, device installation and actual gameplay as distinct evidence levels.
- If a dependency, system change, license decision or architecture change exceeds the task scope, explain the tradeoff and obtain approval. Otherwise complete authorized work and give actionable next steps.

See [CODEX.md](CODEX.md) for the current handoff, [scope](docs/scope.md), [validation](docs/validation.md), [mobile research](docs/mobile-controls-research.md) and the [manual controller experiment](experiments/04-manual-controller/README.md).
