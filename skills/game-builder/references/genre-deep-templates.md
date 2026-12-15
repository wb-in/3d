# Genre Deep Templates & Signature Mechanics

Full per-genre templates (fantasy, loop, required systems with rules, implementation notes and acceptance tests, content, progression, controls, assets, risks) plus signature mechanics with starting tuning numbers. Jump to your genre with search; do not read the whole file.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Deep genre templates (fantasy, loop, systems with acceptance tests, content, progression, controls, assets, risk)

### Systemic city builder (city)
**Match words:** city, builder, building, colony, settlement, management, tycoon
**Fantasy:** Grow a fragile settlement into a living place where every planning decision changes the next crisis.

**Core loop**
1. Read the settlement's needs and forecast the next pressure
2. Claim space and place connected production or housing
3. Assign limited workers and resources to competing priorities
4. Watch the simulation produce growth, bottlenecks, or damage
5. Adapt the layout, unlock a new option, and prepare for a harder cycle

**Required systems**
- **Living settlement simulation**
  - Rule: Buildings consume inputs, require valid connections, employ capacity-limited workers, and produce outputs on a fixed simulation tick.
  - Implementation: Use stable building IDs, data-driven recipes, explicit construction states, bounded path/job searches, and a separate visual presentation layer.
  - Acceptance test: A disconnected producer stops cleanly; saved settlements reproduce the same next ten ticks.
- **Pressure and recovery cycle**
  - Rule: A forecast environmental or economic pressure changes buildable space, demand, or logistics, followed by a recovery window.
  - Implementation: Telegraph timing and affected zones, apply modifiers through one rules service, and provide both preventative and recovery actions.
  - Acceptance test: Every pressure has advance warning and at least two viable responses; no unrecoverable first-cycle failure.
- **Needs, land value, and growth**
  - Rule: Residents or districts evaluate access, services, and desirability rather than growing from currency alone.
  - Implementation: Calculate needs from cached local queries at staggered intervals and surface exact causes in the inspection UI.
  - Acceptance test: Players can explain why growth stalled from in-game information without opening debug tools.

**Content plan**
- A guided founding scenario with one forgiving pressure cycle
- Three districts or biomes that change spatial priorities
- A late-game crisis combining logistics, population needs, and limited land

**Progression**
- Unlock new production chains that create spatial tradeoffs
- Add district specializations and mutually exclusive policies
- Open scenario modifiers and seeded challenge maps after the core campaign lesson

**Controls**
- Pointer or left stick selects; drag pans; wheel or triggers zoom
- Placement shows footprint, connections, cost, and invalid reason before confirmation
- Inspection, speed, pause, and bulldoze are reachable without precision pointing

**Asset needs**
- Modular settlement kit (3D / 2D environment): Consistent grid footprint, clear construction states, shared scale and palette
- Resource and building icon family (UI): Readable at 24 px, silhouette-first, color-independent categories
- Simulation ambience and alerts (Audio): Layered settlement loops plus distinct non-startling warning cues

**Principal risk:** Simulation growth can create exponential pathfinding and UI complexity.
**Load skills:** systems, economy, ai-navigation, level-design

### Precision platformer (platformer)
**Match words:** platformer, platform, jump, runner, metroidvania
**Fantasy:** Turn a demanding movement set into flowing, expressive traversal where failure teaches instead of punishes.

**Core loop**
1. Read the next obstacle and choose a route
2. Chain run, jump, and the signature traversal verb
3. Collect an optional reward or preserve momentum
4. Recover instantly from a miss with a clear lesson
5. Reach a checkpoint and face a new combination

**Required systems**
- **Expressive character controller**
  - Rule: Movement uses acceleration, coyote time, jump buffering, variable jump height, predictable air control, and explicit collision recovery.
  - Implementation: Run kinematic motion on a fixed step, separate visual tilt from collision, and expose every timing and velocity as tuning data.
  - Acceptance test: Identical inputs produce equivalent jumps at 30, 60, and 120 render FPS; buffered inputs never stick.
- **Signature traversal interaction**
  - Rule: One context-sensitive verb recombines with moving geometry, hazards, and optional collectibles without changing its basic rule.
  - Implementation: Implement a small set of compatible surface states and clear activation previews instead of unique scripts per obstacle.
  - Acceptance test: Every use is telegraphed and all invalid activations fail safely with immediate feedback.
- **Checkpoint and challenge routing**
  - Rule: Critical routes teach safely while optional routes demand tighter execution for durable rewards.
  - Implementation: Store checkpoint state atomically, reset transient hazards deterministically, and keep restart under one second.
  - Acceptance test: Repeated deaths cannot duplicate collectibles or corrupt progress; spawn points are always safe.

**Content plan**
- A movement garden introducing each verb without text dependency
- Three mechanical biomes with a new twist and optional expert route
- A final gauntlet that recombines mastered verbs rather than introducing a surprise rule

**Progression**
- Earn movement sidegrades or new verbs at authored mastery gates
- Open time trials and collectible tracking after completing a route
- Add assist presets and practice warps without blocking completion

**Controls**
- Move with arrows/WASD or stick; jump and signature action use separate rebindable actions
- Buffer jump and action slightly before landing; allow independent hold/toggle options
- Restart, pause, and assist settings remain available during every attempt

**Asset needs**
- Traversal tile and hazard kit (Environment): Grid-aligned collision, strong safe/hazard value contrast, modular edge pieces
- Character motion set (Animation): Anticipation, launch, apex, fall, land, recovery; collision remains authoritative
- Movement feedback pack (VFX / Audio): Subtle takeoff, landing, checkpoint, and failure cues with reduced-effects variants

**Principal risk:** Movement feel can collapse when frame rate, collision, or animation authority changes.
**Load skills:** core-loop, level-design, physics-animation, onboarding

### Systemic action shooter (shooter)
**Match words:** shooter, fps, gun, combat, arena, twin-stick
**Fantasy:** Read a dangerous combat space, make fast weapon and positioning choices, and turn enemy pressure into stylish mastery.

**Core loop**
1. Scan enemy roles, cover, and resource state
2. Choose position, target priority, and weapon or ability
3. Commit to an attack with readable recoil and impact
4. Reposition during the enemy response and collect a risky reward
5. Finish the encounter and choose a build-changing upgrade

**Required systems**
- **Weapon and damage model**
  - Rule: Weapons differ by cadence, range, spread, resource, and tactical role; all hits use explicit ownership and damage rules.
  - Implementation: Separate authoritative fire cadence and hit resolution from recoil, tracers, decals, and sound; pool cosmetic objects.
  - Acceptance test: Fire cannot exceed cadence after focus loss or low FPS; one hit cannot damage twice through duplicate callbacks.
- **Combat ecology**
  - Rule: Enemies pressure, flank, zone, support, or punish stationary play with distinct tells and shared attack-token limits.
  - Implementation: Use per-role state machines, perception memory, capped concurrent attackers, and an arena-aware encounter director.
  - Acceptance test: Every hit has a visible or audible source and groups never produce unavoidable overlapping attacks.
- **Encounter and upgrade drafting**
  - Rule: Arenas alter sightlines and route value while upgrade choices change weapon behavior and target priorities.
  - Implementation: Author spawn safety rules, navigation validation, upgrade tags, incompatibility groups, and deterministic draft seeds.
  - Acceptance test: No spawn occurs in unavoidable player view/contact range; every draft offers at least one legal useful choice.

**Content plan**
- A combat lab teaching each enemy and weapon in isolation
- Three arena families with different range, cover, and route incentives
- A staged boss that tests movement, target priority, and resource decisions

**Progression**
- Unlock sidegrade weapons with explicit tradeoffs
- Draft behavior-changing modifications during a run or mission
- Open mastery modifiers and score goals after the base encounter is understood

**Controls**
- Move, aim, fire, alt-fire, reload, ability, interact, and pause are semantic rebindable actions
- Adjustable sensitivity, inversion, aim assistance where appropriate, and reduced camera shake
- Touch layouts use aim/fire zones and avoid tiny weapon-selection buttons on mobile

**Asset needs**
- Weapon and impact set (Animation / VFX / Audio): Distinct cadence and silhouette, pooled impact effects, no telegraph-obscuring flash
- Tactical enemy roster (Characters): Role-readable silhouettes, anticipation and recovery animation, shared rig where practical
- Combat arena modules (Environment): Collision-simple cover, navigation metadata, sightline-tested scale

**Principal risk:** High projectile, enemy, and effect counts can destroy readability and frame time.
**Load skills:** core-loop, enemies, ai-navigation, physics-animation, economy

### Choice-driven action RPG (rpg)
**Match words:** rpg, roleplaying, role-playing, quest, dungeon, fantasy, loot
**Fantasy:** Become a distinctive character whose build, relationships, and decisions alter how the world responds.

**Core loop**
1. Choose a quest goal and prepare a build
2. Explore a location and uncover a tactical or narrative complication
3. Fight, negotiate, sneak, or solve using character capabilities
4. Gain loot, trust, knowledge, or consequences
5. Return to a hub, make a meaningful upgrade, and unlock a changed route

**Required systems**
- **Character and combat capabilities**
  - Rule: Stats modify explicit actions while equipment and skills create tagged synergies and tradeoffs.
  - Implementation: Use stable content IDs, composable modifiers with defined stacking order, validated ability data, and transactional rewards.
  - Acceptance test: Modifier order is deterministic; removed equipment cannot leave phantom stats or invalid equipped skills.
- **Quest and consequence graph**
  - Rule: Quest states accept multiple approaches, record world consequences, and tolerate leaving or saving during scenes.
  - Implementation: Use explicit state transitions, idempotent objective grants, conditional dialogue, and versioned persistent flags.
  - Acceptance test: Every critical quest can recover after interruption and no route permanently loses its completion trigger.
- **Loot and build economy**
  - Rule: Loot expands options through affixes and sidegrades while duplicate or unwanted items feed bounded sinks.
  - Implementation: Generate seeded loot within budgeted power bands, validate affix compatibility, and make inventory operations atomic.
  - Acceptance test: Reloading or repeated interaction cannot duplicate items; no generated item has contradictory affixes.

**Content plan**
- A hub conflict with at least two mechanical solutions
- Three regions whose enemies and side quests express different factions
- A concluding dungeon where earlier choices alter allies, routes, or encounter conditions

**Progression**
- Unlock active abilities that change decisions, not only damage
- Develop faction or companion relationships through recorded actions
- Introduce higher loot complexity only after the base build language is learned

**Controls**
- Movement, targeting, abilities, interaction, inventory, quest log, and map share a consistent action scheme
- Controller focus and touch reach every inventory and dialogue action
- Pause or safe behavior during menus is explicit per single-player or network mode

**Asset needs**
- Modular character and gear set (Characters): Shared rigs, stable attachment points, role-readable silhouettes and controlled material variants
- World and dungeon kit (Environment): Consistent scale, collision, navigation, quest-marker anchors and environmental story props
- Portrait, quest and item UI (UI / Illustration): Text-safe layouts, rarity independent of color, expandable localization bounds

**Principal risk:** Content volume and quest-state combinations can outpace implementation and QA capacity.
**Load skills:** narrative, economy, enemies, level-design, systems

### Systemic puzzle game (puzzle)
**Match words:** puzzle, logic, sokoban, mystery, escape, brain
**Fantasy:** Discover an elegant ruleset, form hypotheses, and experience the satisfaction of seeing a difficult solution become obvious.

**Core loop**
1. Inspect the board and identify constraints
2. Form a hypothesis using known interactions
3. Make one reversible action or a committed sequence
4. Read immediate causal feedback and revise the model
5. Solve, receive a concise payoff, and meet a new rule combination

**Required systems**
- **Deterministic puzzle state**
  - Rule: Every action produces one reproducible state with explicit rule precedence and no dependence on animation completion.
  - Implementation: Model a compact serializable board, command-based actions, deterministic resolution, and separate animated presentation.
  - Acceptance test: The same initial state and commands always produce the same result; rapid input cannot skip resolution.
- **Undo, reset, and hint ladder**
  - Rule: Unlimited undo captures complete transitions while hints reveal a nudge, then a principle, then a concrete next action.
  - Implementation: Store commands or bounded snapshots, validate restored state, and derive hints from authored or solver-backed data.
  - Acceptance test: Undo restores every mechanic and cosmetic state correctly; hints never claim a false solution.
- **Solvability and level validation**
  - Rule: All authored or generated levels have a verified solution and cannot spawn in a completed or impossible state.
  - Implementation: Run a bounded solver or replay authored solutions at load/build time and reject invalid content with actionable diagnostics.
  - Acceptance test: Every shipped puzzle passes automated solution replay after rule changes.

**Content plan**
- A wordless rules garden with safe experimentation
- Chapters that each introduce one operator and then combine two old ones
- Optional expert puzzles that optimize moves or reveal a deeper interaction

**Progression**
- Unlock chapters through understanding rather than grind
- Record moves, time, or optional goals without punishing experimentation
- Offer a level browser, practice, and accessible hint controls

**Controls**
- Pointer, touch, keyboard, and controller can select and commit every action
- Undo and reset are always visible and have hold/confirmation policy for destructive reset
- Board zoom and pan never conflict with piece manipulation

**Asset needs**
- Puzzle piece and board family (2D / 3D): Distinct states by shape and motion as well as color, consistent pivots and grid units
- Causal feedback set (Animation / VFX): Shows cause before effect, never delays logical state for flourish
- Interaction and solution audio (Audio): Quiet reversible-action sounds, informative invalid cue, restrained solution phrase

**Principal risk:** Rule additions can invalidate existing solutions and make undo or hints incomplete.
**Load skills:** systems, level-design, onboarding, testing

### Arcade racing (racing)
**Match words:** racing, race, driving, car, kart, vehicle
**Fantasy:** Master a vehicle with personality, read the road at speed, and turn risky lines into exhilarating momentum.

**Core loop**
1. Read vehicle state, rivals, and upcoming road geometry
2. Choose entry speed, line, and drift or boost commitment
3. Correct traction and trade safety against momentum
4. Overtake, recover, or chain a risky stunt
5. Finish a lap, compare splits, and tune or choose the next event

**Required systems**
- **Vehicle dynamics**
  - Rule: Tires, steering, assists, surface grip, and boost create predictable handling with controlled arcade exaggeration.
  - Implementation: Simulate at fixed step, separate visual wheel/body motion, use speed-sensitive steering, and expose grip and assist tuning.
  - Acceptance test: Vehicle behavior is consistent across render frame rates and recovers safely from rare geometry contacts.
- **Track and race rules**
  - Rule: Ordered checkpoints, wrong-way detection, lap timing, respawns, and rankings use authoritative track progress.
  - Implementation: Validate checkpoint sequence, use interpolated progress along a centerline, and snapshot safe respawn transforms.
  - Acceptance test: Shortcuts cannot skip checkpoints; ties and respawns never produce invalid rankings.
- **Rival and event director**
  - Rule: Opponents follow racing lines with varied risk and mistakes while event modifiers change strategy rather than hidden rubber-banding.
  - Implementation: Use spline targets, local avoidance, explicit skill parameters, bounded recovery, and disclosed optional catch-up settings.
  - Acceptance test: AI obeys the same broad vehicle constraints and cannot teleport while visible or ignore collisions selectively.

**Content plan**
- A handling playground and short tutorial circuit
- Three track families emphasizing technical, high-speed, and risk-route skills
- Championship events with time trial, elimination, and rival-duel variations

**Progression**
- Unlock vehicles with distinct handling rather than strict upgrades
- Open tuning tradeoffs and cosmetic expression
- Add medals, ghosts, and challenge modifiers for mastery

**Controls**
- Steer, throttle, brake/reverse, drift, boost, look back, and reset are remappable
- Touch offers steering modes and generous throttle zones; controller uses calibrated triggers and dead zones
- Camera shake, motion blur, field of view, and steering assists are configurable

**Asset needs**
- Vehicle family (3D / Animation): Real-world scale, correct pivots and wheel axes, LODs and distinct handling silhouettes
- Modular circuit kit (Environment): Continuous collision, centerline/checkpoint metadata, readable corner markers
- Engine and surface audio (Audio): RPM/load layers, surface loops, collision intensity and voice-limited rivals

**Principal risk:** Stable high-speed physics and fair recovery require early target-device testing.
**Load skills:** core-loop, physics-animation, ai-navigation, level-design

### Atmospheric survival horror (horror)
**Match words:** horror, scary, haunted, survival, monster, ghost
**Fantasy:** Survive an incomprehensible place by observing, improvising, and deciding when safety is worth a limited resource.

**Core loop**
1. Enter an uncertain space and gather sensory information
2. Choose whether to spend light, healing, ammunition, or time to investigate
3. Evade, hide, distract, or confront a reactive threat
4. Find shelter and recontextualize what happened
5. Unlock a deeper area with a new rule or threat combination

**Required systems**
- **Threat perception and pursuit**
  - Rule: Threats respond to sight, sound, and evidence with bounded memory and investigation rather than omniscience.
  - Implementation: Model stimuli, last-known position, search states, navigation recovery, and fair spawn/despawn exclusion zones.
  - Acceptance test: Breaking line of sight and controlling noise genuinely affects pursuit; the threat cannot read hidden player state.
- **Scarcity and safety economy**
  - Rule: Resources create route and risk choices while guaranteed minimum recovery prevents unwinnable saves.
  - Implementation: Track sources and sinks, provide authored fallback resources, make containers deterministic per save, and validate critical-path supply.
  - Acceptance test: Every critical encounter has a no-resource escape or recovery path; item pickup is idempotent.
- **Tension and information direction**
  - Rule: Sound, light, environmental changes, and safe-room pacing foreshadow danger without constant random startles.
  - Implementation: Drive ambience and threat states through a pacing director with cooldowns and accessibility-safe intensity limits.
  - Acceptance test: Critical cues have visual/caption equivalents and no unavoidable scare requires intense flashing or extreme volume.

**Content plan**
- A safe hub that gradually becomes less certain
- Three locations with distinct navigation and threat-information rules
- A climax that tests learned evasion and resource planning instead of sudden combat mastery

**Progression**
- Gain knowledge and route access more often than raw weapon power
- Unlock tools with costs and novel threat interactions
- Use difficulty presets that adjust resources and threat perception independently

**Controls**
- Movement, interaction, light, inventory, evade, and quick-turn remain reliable under pressure
- Subtitles identify meaningful off-screen sounds without revealing unintended exact solutions
- Brightness calibration, reduced flashes, camera motion, and scare-intensity options are available

**Asset needs**
- Environment storytelling kit (Environment): Navigation-readable decay, controlled detail density, interactive prop states and baked lighting strategy
- Threat character and motion (Character / Animation): Readable critical tells despite darkness, state-specific locomotion and bounded audio propagation
- Reactive soundscape (Audio): Spatial ambiences, investigation cues, dynamic range limits and non-random critical information

**Principal risk:** Darkness and sound can hide required information or make scares substitute for functioning mechanics.
**Load skills:** level-design, enemies, ai-navigation, audio, narrative

### Run-based roguelike (roguelike)
**Match words:** roguelike, roguelite, procedural, random, deckbuilder, deck-building
**Fantasy:** Adapt an evolving build to a dangerous sequence of seeded choices where every run creates a new story.

**Core loop**
1. Read the next route, encounter, and current build needs
2. Choose a risk and enter a systemic challenge
3. Combine abilities and environmental rules under pressure
4. Draft one of several legal, meaningful rewards
5. Defeat a boss or end the run, then unlock new possibilities

**Required systems**
- **Seeded run generation**
  - Rule: Route topology, encounters, rewards, and bosses derive from serializable independent random streams and a generator version.
  - Implementation: Generate a validated graph with guaranteed critical resources, bounded retries, fallback layouts, and seed display/replay.
  - Acceptance test: A seed reproduces all meaningful run content and no generated route blocks mandatory progress.
- **Build synergy engine**
  - Rule: Abilities, relics, or cards compose through tagged triggers with explicit order, caps, and incompatibilities.
  - Implementation: Use an event pipeline with recursion guards, once-per-action limits, stable trigger priority, and inspectable modifier sources.
  - Acceptance test: Known infinite combinations are prevented or bounded and trigger order is stable across reloads.
- **Run and meta persistence**
  - Rule: A run saves at transaction boundaries while permanent unlocks expand variety without making early runs intentionally dull.
  - Implementation: Separate run and profile schemas, use idempotent rewards, migrate versions, and record death/victory atomically.
  - Acceptance test: Forced closure cannot duplicate a draft or erase a completed unlock; old run versions fail gracefully.

**Content plan**
- A starter pool where every offered choice has a useful build role
- Three biomes with unique encounter rules and route incentives
- Staged bosses that test different build dimensions plus a final synergy exam

**Progression**
- Expand the discovery pool through achieved milestones
- Unlock characters or starting kits with different decisions
- Add ascension/modifier levels that change rules transparently

**Controls**
- All draft, inspect, compare, and skip actions work with current device and clear focus
- Tooltips expose exact values, trigger order, keywords, and modified results
- Run save/quit and abandon are distinct, with confirmation for destructive actions

**Asset needs**
- Biome and encounter kits (Environment): Generator-compatible sockets, validated navigation, strong encounter readability
- Relic/card icon family (UI / Illustration): Keyword and synergy readability at small size, non-color rarity indicators
- Build-trigger feedback (VFX / Audio): Prioritized effects with recursion caps and readable trigger source highlights

**Principal risk:** Combinatorial builds create infinite loops, dead choices, and an enormous test surface.
**Load skills:** procedural, systems, economy, enemies, persistence

### Cozy life simulation (farming)
**Match words:** farm, farming, cozy, crafting, fishing, life sim, garden
**Fantasy:** Shape a welcoming daily life through tending, making, relationships, and personal expression at a humane pace.

**Core loop**
1. Choose a small set of intentions for the day
2. Tend, gather, craft, socialize, or explore with limited time or energy
3. See tangible changes in place and relationships
4. Ship, cook, gift, or invest what you produced
5. Rest, preview tomorrow, and unlock a new possibility

**Required systems**
- **Calendar and world growth**
  - Rule: Crops, requests, weather, and relationships advance on explicit day boundaries rather than device-clock exploitation.
  - Implementation: Store day indexes and deterministic world state, process transitions atomically, and never require real-time waiting by default.
  - Acceptance test: Saving before or after rollover cannot duplicate yields; offline clock changes cannot break schedules.
- **Production and crafting web**
  - Rule: Gathered resources support several desirable recipes with clear sources, substitutes, storage, and useful sinks.
  - Implementation: Use data-driven recipes, transactional crafting, stable item IDs, and discoverable source hints.
  - Acceptance test: Crafting validates and consumes inputs once; critical quests never require missable-only items without recovery.
- **Relationship and request system**
  - Rule: Characters have schedules, preferences, remembered interactions, and requests with multiple valid solutions.
  - Implementation: Use schedule fallbacks, versioned dialogue conditions, bounded daily gains, and idempotent request completion.
  - Acceptance test: NPCs recover if blocked; repeated reloads or gifts cannot bypass intended limits or duplicate rewards.

**Content plan**
- A forgiving first week introducing tending, making, and one relationship
- Four seasonal or regional shifts that change available activities
- Community projects that visibly transform shared spaces through player contributions

**Progression**
- Unlock convenience and expression alongside new production options
- Develop relationships through scenes and changed daily behavior
- Open farm/layout customization and optional challenge settings

**Controls**
- Context actions preview their target and never destroy valuable items without clear policy
- Inventory, gifting, crafting, and controller focus require no pixel precision
- Day-end, pause, and save behavior are explicit and real-time waiting is avoidable

**Asset needs**
- Seasonal environment and crop kit (Environment): Tile/grid alignment, distinct growth stages, seasonal palette variants and collision policy
- Character and portrait family (Characters / UI): Consistent proportions, schedule-friendly animations, expressive readable portraits
- Daily soundscape (Audio): Low-fatigue loops, activity layers, seasonal transitions and independent ambience controls

**Principal risk:** Calendar, NPC schedules, and production recipes create many persistence and dead-end edge cases.
**Load skills:** economy, narrative, systems, motivation, persistence

### Tactical tower defense (tower)
**Match words:** tower defense, tower-defence, defence, defense, waves
**Fantasy:** Turn a readable battlefield into an evolving defense puzzle through foresight, placement, and timely adaptation.

**Core loop**
1. Inspect the next wave, routes, and available resources
2. Place or upgrade a defense with visible coverage and tradeoffs
3. Start the wave and use limited active interventions
4. Read leaks and damage efficiency without hidden rules
5. Rebuild the strategy and choose the next unlock or modifier

**Required systems**
- **Wave and route director**
  - Rule: Data-driven waves spawn bounded enemy groups with explicit route, reward, and pressure timings.
  - Implementation: Use deterministic schedules, pooled agents, validated paths, fast-forward safe simulation, and a clear wave-complete transaction.
  - Acceptance test: Fast-forward produces equivalent outcomes; leaks and kills cannot both reward the same enemy.
- **Defense targeting and upgrades**
  - Rule: Towers expose range, targeting rule, cadence, damage type, and mutually exclusive upgrade branches.
  - Implementation: Separate target queries from presentation, cache spatial candidates, define deterministic tie-breaking and refund rules.
  - Acceptance test: Target previews match live behavior and upgrades cannot leave stale range or projectile stats.
- **Enemy resistance ecology**
  - Rule: Enemies counter static strategies through roles and readable resistances, never hidden immunity.
  - Implementation: Use tagged mitigation, support auras, route-specific roles, telegraphed abilities, and exact inspection values.
  - Acceptance test: Every resistance has at least two available counters before its first appearance.

**Content plan**
- A single-route teaching map with controlled wave introductions
- Branching-route maps that make coverage and economy compete
- Endless and challenge modes with seeded modifiers and clear score rules

**Progression**
- Unlock towers that introduce targeting and spatial concepts
- Choose branch upgrades during play and broader sidegrades between maps
- Add difficulty modifiers with explicit score and rule changes

**Controls**
- Placement previews cost, path validity, range, and target assumptions
- Speed, pause, wave start, inspection, sell, and upgrade are reachable with every target input
- Fast-forward never disables pause or hides lethal warnings

**Asset needs**
- Tower and upgrade family (2D / 3D): Clear range orientation, branch silhouettes, team colors plus shape coding and optimized pivot points
- Enemy wave roster (Characters): Role and resistance silhouettes, efficient locomotion, status-effect attachment points
- Tactical map kit (Environment): Route metadata, placement grid, unobstructed range visualization and clear entry/exit markers

**Principal risk:** Large waves and target queries can spike CPU while opaque mitigation undermines strategy.
**Load skills:** systems, enemies, economy, ai-navigation, testing

### Exploration adventure (adventure)
**Match words:** 
**Fantasy:** Explore a strange place, master a versatile tool, and turn curiosity into discoveries that change how you move through the world.

**Core loop**
1. Notice a landmark, clue, or blocked possibility
2. Choose a route and explore using the current toolset
3. Overcome a traversal, combat, or environmental challenge
4. Discover a resource, story, shortcut, or new capability
5. Recontextualize an earlier space and pursue the next landmark

**Required systems**
- **Signature exploration tool**
  - Rule: One versatile tool interacts consistently with traversal, objects, threats, and secrets through shared tags and states.
  - Implementation: Use data-driven interactables, explicit range/validity feedback, composable reactions, and safe interruption.
  - Acceptance test: The same rule works across authored contexts and failed interactions communicate why without consuming resources.
- **World gating and discovery**
  - Rule: Progress comes from capabilities and knowledge while shortcuts and landmarks keep backtracking concise.
  - Implementation: Track stable world flags, validate critical-item placement, provide recoverable routes, and update maps from actual discovery.
  - Acceptance test: No critical item can be lost or sequence-break the game into an unrecoverable state.
- **Dynamic challenge encounters**
  - Rule: Exploration spaces combine environmental rules and reactive obstacles with clear entry, exit, and reset conditions.
  - Implementation: Use reusable encounter states, bounded spawns, deterministic reset, and optional challenge routes.
  - Acceptance test: Leaving, dying, or saving during an encounter restores a valid state without duplicate rewards.

**Content plan**
- A compact opening region with a visible distant goal and one satisfying loop
- Three regions that each transform the use of the signature tool
- A final return journey where shortcuts and mastered interactions reveal how the world fits together

**Progression**
- Unlock tool capabilities that open new verbs and reinterpret old spaces
- Fill a discovery journal through observation rather than collectible checklists alone
- Offer optional mastery shrines, challenges, or traversal trials

**Controls**
- Move, camera, primary tool, secondary action, interact, map, and pause use consistent semantic inputs
- Context prompts appear only when actionable and never replace environmental readability
- Camera comfort, sensitivity, remapping, and navigation assists are configurable

**Asset needs**
- Modular exploration biome (Environment): Landmark silhouettes, traversal metrics, collision and interaction sockets, optimized LODs
- Signature tool and reaction set (Animation / VFX): Consistent anticipation, valid-target feedback, interaction reactions and reduced-effects option
- Discovery soundscape (Audio): Spatial landmark cues, reactive ambience, discovery motif and captioned critical sounds

**Principal risk:** A broad adventure can become content-heavy before the exploration verb proves itself.
**Load skills:** level-design, systems, narrative, onboarding

---

## Signature mechanics by genre (with tuning numbers)

Each genre gets one *signature mechanic* layered on four universal mechanics (see `tuning-cheatsheet.md`). Use these as starting values; playtest and adjust.

### Action roguelite
- **Commit & Recover**
  - Rule: Primary actions have a short anticipation, an active window and a readable recovery. Dodge or cancel rules are explicit rather than accidental.
  - Tuning: Buffer inputs for 120 ms; 80–180 ms anticipation; 180–320 ms recovery.
  - Implementation: Drive a data-authored action state machine; presentation listens to authoritative phase events.
- **Momentum Stance**
  - Rule: Consecutive successful dodges open a brief empowered stance, encouraging close reads instead of passive kiting.
  - Tuning: Empower for 2.5 s after three reads; taking damage resets the chain.
  - Implementation: Track signed combat events in a rolling window; reset on damage, timeout or encounter exit.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

### Adventure RPG
- **Commit & Recover**
  - Rule: Primary actions have a short anticipation, an active window and a readable recovery. Dodge or cancel rules are explicit rather than accidental.
  - Tuning: Buffer inputs for 120 ms; 80–180 ms anticipation; 180–320 ms recovery.
  - Implementation: Drive a data-authored action state machine; presentation listens to authoritative phase events.
- **Relationship Routes**
  - Rule: Allies unlock tactical assists and world routes when quests resolve according to their values.
  - Tuning: Three relationship tiers; one assist equipped at a time; no irreversible lockout from one choice.
  - Implementation: Store stable relationship facts and evaluate assist/route predicates at interaction time.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

### Tactical strategy
- **Orders, Intent & Counterplay**
  - Rule: Players issue a bounded set of orders against visible enemy intent. Resolution is deterministic after all modifiers and seeded rolls are locked for display.
  - Tuning: Preview exact hit ranges and resource costs; one undo before new information is revealed; enemy intent updates after every order.
  - Implementation: Use a command queue over authoritative state, then emit the same resolution facts to animation, UI and replay logs.
- **Intent & Initiative**
  - Rule: Enemies preview their next action. Players spend initiative to reorder one friendly action before resolution.
  - Tuning: Two initiative per round; preview updates immediately after every order.
  - Implementation: Resolve a sorted command queue and recompute all displayed intents from the same queue.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

### Precision platformer
- **Commit & Recover**
  - Rule: Primary actions have a short anticipation, an active window and a readable recovery. Dodge or cancel rules are explicit rather than accidental.
  - Tuning: Buffer inputs for 120 ms; 80–180 ms anticipation; 180–320 ms recovery.
  - Implementation: Drive a data-authored action state machine; presentation listens to authoritative phase events.
- **Forgiving Precision**
  - Rule: Jump buffering, coyote time and corner correction preserve intent without automating the challenge.
  - Tuning: 100 ms coyote time; 120 ms jump buffer; maximum 6 px corner correction.
  - Implementation: Track last-grounded and last-pressed timestamps in fixed-step movement code.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

### Arcade racing
- **Grip, Draft & Risk**
  - Rule: Speed is earned through a readable racing line. Drafting builds boost, drifting trades grip for rotation, and collisions cost momentum rather than arbitrarily stopping play.
  - Tuning: Steering response 140 ms; draft begins at 1.5–4 car lengths; off-track grip 65%; collision slowdown capped at 35%.
  - Implementation: Run fixed-step vehicle dynamics with separate lateral grip, forward drive and surface modifiers; AI uses the same legal vehicle limits.
- **Risk-Charged Boost**
  - Rule: Near misses, clean drifts and slipstreaming charge boost; collisions break the chain but never remove banked charge.
  - Tuning: Boost grants 1.35× speed for 1.8 s; charge decays only while driving neutrally.
  - Implementation: Emit scored driving events with cooldowns and feed a clamped boost meter.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

### Systemic puzzle
- **Deterministic Cause & Effect**
  - Rule: Every interactive element obeys a small set of inspectable rules. Identical state and input always produce identical results, with immediate visual causal links.
  - Tuning: Resolve one logical step at a time; 150–250 ms presentation between steps; allow instant resolution for experienced players.
  - Implementation: Keep a pure puzzle-state reducer separate from animation; queue presentation from emitted state-transition events.
- **Undo & Rewind**
  - Rule: Every puzzle action can be undone without penalty, making experimentation part of the core loop.
  - Tuning: Retain at least 200 states; restart remains available as a separate action.
  - Implementation: Store compact authoritative state snapshots or inverse commands; presentation never owns puzzle truth.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

### Cozy simulation
- **Projects, Care & Consequence**
  - Rule: Players choose meaningful projects with visible costs and world consequences. Tending is a strategic allocation of time and attention, not repeated progress-bar clicking.
  - Tuning: One major project plus two optional actions per phase; routine tasks can be automated after mastery; no punishment while away.
  - Implementation: Model projects as explicit queued state with prerequisites, reservations, completion events and cancellation refunds.
- **Living Schedule**
  - Rule: The cozy simulation world advances through readable daily phases. Players choose projects, not repetitive chores, and storms temporarily remix priorities.
  - Tuning: 20-minute target session; one major project and two optional tasks per phase.
  - Implementation: Use an explicit phase scheduler and pause simulation on backgrounding; never use wall-clock time for active hazards.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

### Survival horror
- **Commit & Recover**
  - Rule: Primary actions have a short anticipation, an active window and a readable recovery. Dodge or cancel rules are explicit rather than accidental.
  - Tuning: Buffer inputs for 120 ms; 80–180 ms anticipation; 180–320 ms recovery.
  - Implementation: Drive a data-authored action state machine; presentation listens to authoritative phase events.
- **Attention Is Safety**
  - Rule: Light and sound reveal information but increase enemy investigation. Safe rooms are reliable but limited in number.
  - Tuning: Threat hears sprinting at 12 m and walking at 4 m; safe rooms cannot be entered by enemies.
  - Implementation: Emit perception stimuli with position, strength and decay; AI investigates last-known positions.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

### Tactical shooter
- **Commit & Recover**
  - Rule: Primary actions have a short anticipation, an active window and a readable recovery. Dodge or cancel rules are explicit rather than accidental.
  - Tuning: Buffer inputs for 120 ms; 80–180 ms anticipation; 180–320 ms recovery.
  - Implementation: Drive a data-authored action state machine; presentation listens to authoritative phase events.
- **Information Advantage**
  - Rule: Marking, sound and positioning create accuracy opportunities. Reloading and ability use expose predictable vulnerability.
  - Tuning: Mark lasts 3 s; reload cancel preserves no partial ammo; off-screen attacks use directional warnings.
  - Implementation: Share target facts through a perception component, never direct access to hidden transforms.
- **Resource Circuit**
  - Rule: Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
  - Tuning: Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
  - Implementation: Route gains and spends through one transaction service with stable reasons and clamped values.
- **Readable Escalation**
  - Rule: Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
  - Tuning: Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
  - Implementation: A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.
- **Build-Changing Upgrades**
  - Rule: After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
  - Tuning: Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
  - Implementation: Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.
