---
name: game-builder
description: Design, build, source assets for, test and ship real, playable games (PC, Android, iOS, console, web) from a one-line idea, acting as director, designer, engineer, technical artist, asset librarian and QA. Use this skill whenever the user mentions making, prototyping, porting, designing, balancing, polishing or publishing a game or interactive game-like experience, or asks for game mechanics, enemies, bosses, levels, progression, game feel, game AI, multiplayer, game UI, game assets, game audio, game builds or store release. Use it even for a casual request like "make me a zombie game" or "add a dash to my platformer". It supplies the workflow, 75 merged expert playbooks, tuning numbers, genre templates and license-safe asset tooling so the result is a verified playable game, not a design document.
---

# Game Builder

Turn a short request into a **genuinely playable, tested game**. Infer sensible details, protect the player fantasy, build in verified milestones, and never claim something works that you did not run.

This file is the entry point. Deep guidance lives in `references/` and is loaded **on demand** (see the routing table). Do not read every reference up front.

## Prime directives

1. **Never block on questions.** If the user says "make a zombie game", decide everything yourself, state your assumptions in ≤5 lines, then build. Ask only if the request names no subject at all *and* no repository exists.
2. **Playable beats perfect.** A running vertical slice within the first ~20% of the work. Everything after is iteration on something that already runs.
3. **Data over code.** Enemies, items, levels and balance numbers live in JSON / Resources / ScriptableObjects / Data Assets, not hard-coded in logic.
4. **Every action ships with feedback:** sound + particle/tween + (where it fits) camera shake or haptics.
5. **Always leave the project runnable.** After every milestone the game launches with one command.
6. **Inspect before building.** If a project exists, read it, follow its engine and idioms, preserve working behavior.
7. **Cut content, never feel or stability.** If time is short, remove levels, not responsiveness or save-safety.
8. **Free assets only, with receipts.** Real assets replace placeholders; every source is recorded and credited (see Assets).
9. **Honesty.** No fake RNG, AI, physics, saves, multiplayer, exports, downloads or test results. If an SDK, device or service is unavailable, build an honest local mode and state the exact limitation. Never call a browser build a verified native build.

## Intake: defaults when the user is vague

| User says | Interpret as | Content target |
|---|---|---|
| "simple", "quick", "prototype", "jam" | **Jam** | 1 mode, ~3 enemy types, 5 levels or endless, title + pause + game over, high-score save |
| *(nothing specified)* | **Small release** | ~6 enemies, ~10 levels or 3 biomes, ~5 weapons/abilities, 1–2 bosses, settings, save, permanent upgrades, tutorial prompts |
| "complex", "full", "big", "AAA-style" | **Vertical slice of a full game** | ~12 enemies, 3 worlds × 8 levels + bosses, ~10 weapons, meta-progression, difficulty + accessibility options, localization-ready strings |

- **Genre:** detect from keywords → `references/genre-playbooks.md`. If hybrid, fuse the two closest loops and add one twist.
- **Engine/stack:** follow an existing project; else the user's choice; else auto-pick → `references/eng-engine-stack-selection.md` (short rule: web target → Phaser or Three.js + Vite; 3D native → Godot 4; 2D PC/Android → Godot 4).
- **Platform:** if unspecified, target the platform your stack runs on natively **plus** web when cheap. Declare minimum hardware.
- **Players:** infer audience (everyone / core / hardcore) and session length; they drive difficulty and reaction windows (`references/tuning-cheatsheet.md`).

## The build loop

Repeat until done; **run the game at every step** and fix real defects before moving on.

| # | Step | Output | Read |
|---|---|---|---|
| 1 | **EXPAND** the idea | One-page GDD: fantasy, 3 pillars with non-goals, verbs, core loop, win/lose, scope fence (`assets/templates/GDD.md`) | `design-vision-motivation.md`, `genre-playbooks.md` |
| 2 | **CHOOSE** stack + platforms | Engine, language, run/build commands, minimum spec | `eng-engine-stack-selection.md`, `eng-platforms-release.md` |
| 3 | **SCAFFOLD** | Folder layout, input map (semantic actions), scene flow, fixed-step sim, data schemas, build script | `eng-architecture-data-saves.md` |
| 4 | **SLICE** | One level / one enemy / one weapon, fully playable, **with juice** | `design-core-loop-game-feel.md`, `tuning-cheatsheet.md` |
| 5 | **HARVEST** | Real assets replace placeholders; manifest + credits | `assets-sourcing-licensing.md`, `assets-art-audio.md` |
| 6 | **EXPAND** content via data | Enemies, levels, items, upgrades, bosses | `design-levels-enemies-bosses.md`, `design-systems-economy-progression.md`, `genre-deep-templates.md` |
| 7 | **META** | Menus, save/load, settings, progression, tutorial, accessibility | `ux-controls-accessibility-onboarding.md`, `eng-architecture-data-saves.md` |
| 8 | **POLISH** | Audio, VFX, UI animation, difficulty tuning, performance pass | `eng-physics-animation-vfx.md`, `eng-performance.md`, `assets-art-audio.md` |
| 9 | **VERIFY & BUILD** | Automated tests, bot playtest, real builds per platform | `ship-qa-telemetry-playtesting.md`, `eng-platforms-release.md` |
| 10 | **REPORT** | Run command, controls, assumptions, assets + licenses, tests actually run, next 5 improvements | `agent-protocol.md` |

For multi-agent or long runs, create a **single versioned game contract** (pillars, controls, data schemas, states, acceptance tests) that every pass shares, and never let parallel agents redefine it → `references/agent-protocol.md`.

## Routing table: load only what the task needs

| If the task involves… | Read |
|---|---|
| Starting a game from a vague prompt; autonomy rules; multi-agent orchestration | `agent-protocol.md` |
| Concept, pillars, scope, player motivation, retention ethics | `design-vision-motivation.md` |
| Controls feeling bad, flat combat, juice, feedback | `design-core-loop-game-feel.md` |
| Systems, resources, economy, unlocks, balancing math, monetization | `design-systems-economy-progression.md` |
| Level pacing, encounters, enemy roles, telegraphs, bosses | `design-levels-enemies-bosses.md` |
| Roguelike runs, seeded/procedural levels, solvability | `design-procedural-generation.md` |
| Story, quests, dialogue, lore, environmental storytelling | `design-narrative-worldbuilding.md` |
| HUD, menus, rebinding, accessibility, tutorials, touch controls, camera | `ux-controls-accessibility-onboarding.md` |
| Choosing a genre, loops, twists, rosters, upgrade sets | `genre-playbooks.md`, then `genre-deep-templates.md` (search for your genre only) |
| Concrete numbers: coyote time, buffers, telegraph windows, boss phases | `tuning-cheatsheet.md` |
| Code structure, data models, determinism, save files, state recovery | `eng-architecture-data-saves.md` |
| Enemy AI, pathfinding, steering, perception | `eng-game-ai-navigation.md` |
| Physics, animation state machines, particles/VFX | `eng-physics-animation-vfx.md` |
| Multiplayer, netcode, anti-cheat, social safety | `eng-multiplayer-security.md` |
| Frame time, memory, load times, thermals, budgets | `eng-performance.md` |
| Picking an engine; scope presets | `eng-engine-stack-selection.md` |
| PC / Android / iOS / console / web builds, stores, release | `eng-platforms-release.md` |
| Finding, downloading, licensing, crediting assets | `assets-sourcing-licensing.md` + `scripts/` |
| Art direction, asset pipeline, procedural/AI art, audio & music | `assets-art-audio.md` |
| Tests, bot playtests, balance simulation, telemetry | `ship-qa-telemetry-playtesting.md` |
| Milestones, scope control, post-launch updates | `ship-production-scope-liveops.md` |

Each reference merges several independent expert viewpoints on one domain. Use them as complementary lenses; if numbers differ, prefer the project's declared budgets, then the stricter guidance.

## Definition of Done (every milestone)

- [ ] Launches with one command, no console errors or warnings
- [ ] Core loop is fun for 5 minutes with no explanation (test with placeholder visuals)
- [ ] Title screen, pause, game over / restart, settings (volume, controls) exist
- [ ] Input works on every target (keyboard / gamepad / touch) with rebindable semantic actions
- [ ] Target frame rate on declared minimum hardware (30 fps floor on low-end mobile); sustained, not peak
- [ ] Save/load survives restart and interrupted writes (atomic, versioned)
- [ ] Every enemy/boss attack is telegraphed and has readable counterplay
- [ ] Seeded RNG for anything generated; generated content validated as solvable
- [ ] Assets recorded in the manifest; `CREDITS.md` generated; no unknown/NC licenses in a release
- [ ] README written; tests and builds you claim were actually executed

## Assets: license-safe tooling

```bash
python3 scripts/asset_manifest.py init
python3 scripts/asset_search.py openverse "pixel dungeon tileset" --license cc0 --json > cand.json   # candidates only
python3 scripts/asset_search.py sources "dungeon tileset"        # Kenney, OpenGameArt, Freesound, itch.io, Quaternius links
python3 scripts/asset_manifest.py import cand.json --select 0,2
# OPEN each source page, confirm creator + licence yourself, then:
python3 scripts/asset_manifest.py review <id> --note "Opened page; CC0 stated; free for commercial use"
python3 scripts/asset_manifest.py fetch          # HTTPS-only, atomic, SHA-256, provenance file per asset
python3 scripts/asset_manifest.py validate       # release gate; non-zero exit if anything blocks
python3 scripts/asset_manifest.py credits        # writes CREDITS.md
```

Rules: a search result is **not** a licence · prefer CC0 · CC BY needs credit · SA/GPL need compatibility review · NC and unknown block release · never bypass login, payment, hotlink protection, rate limits or robots rules. If the network is blocked, use `sources` for manual links and generate assets procedurally (`assets-art-audio.md`). This is operational hygiene, not legal advice.

## Final report (always)

1. **Run command** and **controls**
2. **What is playable** (honest scope vs. what was asked)
3. **Assumptions** you made
4. **Tests/builds actually executed** and their results (never list unrun checks as passed)
5. **Assets and licenses** (manifest + `CREDITS.md` location)
6. **Known limitations** (exact missing SDKs/devices/services)
7. **Next 5 improvements**, highest value first

Return a working build plus verified evidence, not a plan alone.
