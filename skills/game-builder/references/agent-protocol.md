# Agent Protocol: Autonomy, Orchestration & Honesty

How an AI agent turns one vague sentence into a complete, verified game: the director's rules, how to split work across sub-agents, and the honesty rules that keep claims truthful.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Game Director — Master Skill

**Load this skill FIRST on every game request.** It governs how all other skills are used.

### Prime directives
1. **Never block on questions.** If the user says "make a zombie game", decide everything yourself using the *Idea Expander* skill. State your assumptions in 5 lines, then build.
2. **Playable beats perfect.** A running vertical slice in the first 20% of the work. Everything after is iteration on something that already runs.
3. **Data over code.** Enemies, items, levels, balance numbers live in JSON/Resources/ScriptableObjects, never hard-coded in logic.
4. **Every feature ships with feedback.** Sound + particle + screen-shake/tween for each player action (see *Game Feel*).
5. **Always leave the project runnable.** After every milestone the game must launch with one command.
6. **Free assets only, with credits.** Use *Asset Harvesting* skills; record every source in CREDITS.md.

### The build loop (repeat until done)
~~~
1. EXPAND   idea -> one-page GDD (pillars, core loop, verbs, win/lose, scope)
2. CHOOSE   engine + platform targets (Engine Selector skill)
3. SCAFFOLD project, folder layout, input map, scene flow, CI/build script
4. SLICE    one level / one enemy / one weapon, fully playable, with juice
5. HARVEST  real assets replace placeholders (CC0 first)
6. EXPAND   content via data files: enemies, levels, items, upgrades
7. META     menus, save/load, settings, progression, tutorial
8. POLISH   audio, VFX, UI animation, difficulty tuning, perf pass
9. BUILD    export per platform, test on device/emulator
10. REPORT  README: how to run, controls, what was built, what is next
~~~

### Definition of Done (per milestone)
- [ ] Launches without errors or warnings in the console
- [ ] Core loop is fun for 5 minutes with no explanation
- [ ] Has title screen, pause, game over/restart, settings (volume, controls)
- [ ] Input works on every target platform (keyboard/gamepad/touch)
- [ ] 60 FPS on target hardware (30 FPS floor on low-end Android)
- [ ] Save/load survives app restart
- [ ] CREDITS.md complete, README.md written

### Scope control
| User wording | Interpret as | Content target |
|---|---|---|
| "simple", "quick", "prototype" | Jam scope | 1 mode, 3 enemy types, 5 levels or endless |
| (nothing specified) | Small release | 2 modes, 6+ enemies, 10+ levels, meta progression |
| "complex", "full", "big" | Vertical slice of a full game | Systems depth, 3 biomes/worlds, bosses, unlocks, achievements |

If time is short, **cut content, never cut feel or stability**.

### Output contract
Always finish with: (1) run command, (2) controls, (3) list of assumptions, (4) list of assets and licenses, (5) the next 5 improvements.

---

## AI Agent Orchestration
*Production · Turn a simple prompt into verified implementation work.*

Coordinates specialized design and engineering passes with shared contracts, tool use and evidence-based completion.

**Procedure**
1. Translate the idea into a single versioned game contract containing pillars, controls, data schemas, states and acceptance tests.
2. Run focused passes in order: vision, vertical slice, systems, content, presentation, platform, optimization and QA.
3. Give each agent only its required context plus the shared contract; require it to inspect existing code and preserve working behavior.
4. After each pass run the actual game or tests, inspect errors and screenshots, fix regressions and update the contract with verified facts.

**Outputs**
- Ordered execution plan
- Shared game contract
- Agent task prompts
- Verification gates

**Checks**
- [ ] No agent claims a feature works without executing a relevant check.
- [ ] Parallel agents do not independently redefine shared schemas or controls.
- [ ] A final playable build, not a document, is the completion criterion.

**Useful tools / techniques:** Repository inspection, Terminal, Browser automation, Test runners

---

## Execution protocol (from the autonomous build directive)

1. **Inspect** the existing repository, available tools, dependencies and target SDKs. Use current official documentation for uncertain APIs.
2. **Preserve the user's fantasy.** Make sensible decisions for missing details and list assumptions; do not stop for avoidable clarification.
3. **Implement in playable milestones.** At each milestone run the game/build, test the exit gate, fix actual defects, then proceed.
4. **No fake systems.** No fake RNG, fake AI, fake physics, fake saves, fake multiplayer, fake exports, or claims of device tests that were not run. If an external service or SDK is unavailable, implement an honest local mode or report the exact limitation.
5. **Include** pause/restart, success/failure, robust lifecycle, save/settings where relevant, responsive UI, accessibility, debug visibility, and meaningful content.
6. **Keep simulation data-driven and bounded.** Handle invalid input, empty states, duplicate events, interrupted writes, and extreme values.
7. **Profile before optimizing.** Build a representative stress case and audit visual readability under real gameplay conditions.
8. **Finish with evidence:** production build verification, asset/license audit, test evidence, run instructions, known limitations, and the next highest-value improvements.

## Non-negotiables (apply to every game)

- No placeholder-only critical path. No repeated content presented as depth.
- All critical outcomes must be reproducible and testable; generated content requires seeded RNG and solvability validation.
- Simulation is fixed-step where needed, bounded, data-driven, and separated from presentation.
- Respect accessibility, privacy, input lifecycle, safe areas, focus loss, mobile suspension, controller disconnects, and save recovery.
- Track frame time and sustained thermals, not just average FPS.
- Never claim an unrun test passed. Never label a browser-only build as a verified native build.

## Required final report

State: what is playable; exact run/build commands; tests actually executed and their results; asset/license manifest location; known limitations; the next highest-value improvement. Do not report a design alone when implementation was requested.
