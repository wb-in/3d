# Engineering: Architecture, Data Models, Save Data & Recovery

Data-driven, deterministic, testable code structure; versioned atomic saves; reliable state.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Technical Architecture & Data
*Technology · Use when: Starting implementation, rescuing tangled code, adding content pipelines, or preparing a team project.*

**Core instruction:** Use the target engine's idiomatic lifecycle. Separate deterministic simulation from presentation, keep stable content IDs, validate data at boundaries, centralize ownership, and expose debug state without introducing a fragile universal event bus.

**Procedure**
1. Separate simulation, presentation, input, content data, persistence, and platform services.
2. Define lifecycle ownership and event contracts; avoid hidden globals and circular scene dependencies.
3. Validate external content at load time with useful errors, defaults, versioning, and stable IDs.
4. Add debug overlays and deterministic test entry points for simulation-heavy logic.

**Deliverables**
- Module and ownership map
- Data schemas
- Debug and validation tools

**Quality gates**
- [ ] Simulation can run without rendering
- [ ] Content errors are actionable
- [ ] No circular lifecycle ownership

---

## Save Data, Persistence & Recovery
*Technology · Use when: Any game with progress, settings, unlocks, inventories, runs, or user-generated content.*

**Core instruction:** Use versioned, minimal save data and atomic writes with a last-known-good backup. Save on lifecycle boundaries, make grants idempotent, migrate older schemas, handle denied/full storage, and never claim cloud sync without a real service.

**Procedure**
1. Define the minimal authoritative save schema with stable IDs, schema version, timestamps, and settings separation.
2. Write atomically using temporary files and backups; serialize only at safe transaction boundaries.
3. Implement migrations, default recovery, corruption handling, and storage-denied behavior.
4. Test forced termination during save, old-version loading, full storage, clock changes, and duplicate rewards.

**Deliverables**
- Versioned save schema
- Atomic save/load service
- Migration and recovery tests

**Quality gates**
- [ ] Interrupted writes preserve a valid save
- [ ] Old saves migrate
- [ ] Rewards cannot duplicate on reload

---

## Game Architecture Patterns

### Folder layout (engine-agnostic)
~~~
/game
  /assets        art, audio, fonts (organized by type, then feature)
  /data          json/csv/tres: enemies, items, levels, balance
  /src
    /core        game loop, input, audio, save, events, scene manager
    /entities    player, enemies, projectiles, pickups
    /systems     spawner, combat, loot, progression, ai
    /ui          hud, menus, popups
    /scenes      boot, title, game, result
  /tests
  CREDITS.md  README.md  balance.json
~~~

### Scene flow
Boot (load/preload, settings) → Title → (Select) → Game → Result → Title/Retry. Scenes are small; the **Game scene composes systems**.

### Patterns to use by default
| Pattern | Use for |
|---|---|
| **State machine** | Player (idle/run/jump/hurt/dead), enemy AI, game flow, boss phases |
| **Event bus / signals** | Decouple: "enemy_died" → score, loot, audio, VFX each subscribe |
| **Object pool** | Bullets, particles, damage numbers, enemies. Never allocate in hot loops |
| **Component/ECS** | Many entities with mixed traits (Health, Mover, Shooter, Loot) |
| **Data-driven defs** | Entity "prototype" JSON → factory builds instances |
| **Command/queue** | Undo, replays, input buffering, turn-based actions |
| **Service locator (light)** | Audio, Save, Input accessible without globals sprawl |
| **Fixed timestep** | Physics/sim at 60 Hz, render interpolated; deterministic with seeded RNG |

### State machine skeleton (pseudocode)
~~~
class State { enter(); update(dt); exit(); }
machine.change("jump")   // calls exit() on old, enter() on new
transitions are explicit; no boolean soup like isJumping && !isHurt
~~~

### Data-driven entity example
~~~
{ "id":"brute", "hp":120, "speed":25, "damage":18,
  "ai":"charge", "sprite":"brute.png", "loot":"tier2", "xp":12 }
~~~

### Save system
- JSON, versioned: { "version": 3, ... } with migration functions
- Save on: level end, settings change, app pause (mobile: onPause/visibilitychange)
- Write atomically (temp file → rename); keep 1 backup
- Locations: Godot user://, Unity persistentDataPath, Web localStorage/IndexedDB, Android app-private storage
- Cloud saves (optional): Steam Cloud, Google Play Games

### Performance defaults
- Pool anything spawned > 5×/s; cap entities (e.g. 300 enemies, 800 bullets)
- Spatial hash/grid for collision queries with many entities
- Batch draw calls with atlases; avoid per-frame string building and allocations
- Pathfinding: cache, stagger (N agents per frame), flow-fields for hordes

### Debug tools (build them early)
Debug overlay: FPS, entity count, god mode, spawn menu, skip level, time scale, seed display. Toggle with F1/F3 (and 3-finger tap on mobile).

### Testing seams
Keep logic (damage calc, loot, waves) in pure functions/classes with no engine dependencies, then unit-test them.

---

## Code Architecture & Data Models
*Engineering · Keep gameplay modular, inspectable and safe to change.*

Separates simulation, presentation and content data using explicit ownership and testable boundaries.

**Procedure**
1. Keep authoritative gameplay rules independent from rendering, audio and platform APIs.
2. Define ownership and lifetimes for entities, scenes and asynchronous work; unsubscribe and dispose on teardown.
3. Use typed, validated content data and stable IDs; reject invalid references at load time.
4. Emit domain events for milestones and effects, but avoid hidden event chains that make outcomes untraceable.

**Outputs**
- Module boundaries
- Entity and event contracts
- Data schemas
- Deterministic core API

**Checks**
- [ ] Core rules can be tested without opening a device or rendering a frame.
- [ ] No global mutable singleton silently owns unrelated gameplay state.
- [ ] Content validation identifies the exact broken asset or reference.

**Useful tools / techniques:** Typed schemas, Dependency injection, Headless tests

---

## Save Data & Reliable State
*Engineering · Never lose progress or reward an action twice.*

Designs versioned saves, atomic transactions, migrations, offline behavior and recovery.

**Procedure**
1. Persist stable IDs and semantic state, not transient object references or presentation-only values.
2. Write to a temporary location, flush, validate and atomically replace; retain one known-good backup.
3. Implement sequential migrations and default new fields without erasing unknown future-compatible data.
4. Make reward and purchase transactions idempotent with unique operation IDs.

**Outputs**
- Versioned save schema
- Atomic write policy
- Migration tests
- Recovery UX

**Checks**
- [ ] Force-quitting during a write preserves either the old or new valid save.
- [ ] Every supported old version migrates to the current schema.
- [ ] Retrying a reward, purchase or network callback cannot duplicate its effect.

**Useful tools / techniques:** Atomic file writes, Cloud save conflict rules, Schema migrations
