# Genre Playbooks: Detect, Pick a Loop, Add a Twist

Pick the closest genre, adopt its loop, add one twist, then open `genre-deep-templates.md` for that genre's full systems and acceptance tests. Covers roguelike, platformer, shooter, tower defense, RPG, puzzle, survival, racing, idle, card battler, runner, metroidvania, city builder, horror, farming/life sim, adventure, strategy and more.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Genre Playbooks

For each genre: **Must-have systems → Starter numbers → Pitfalls.**

### 1. Platformer
Systems: precise movement, checkpoints, hazards, collectibles, level select, moving platforms.
Numbers: 3 hits HP, 20–60 s per screen-challenge, introduce a mechanic → test it safely → twist it → combine.
Pitfall: floaty jump, unfair blind jumps, no coyote time.

### 2. Roguelike / Roguelite (top-down or side)
Systems: procedural rooms or waves, run-based upgrades (pick 1 of 3), permanent meta currency, seeded RNG, boss every N floors.
Numbers: 15–25 min runs (mobile: 8–12), 3 upgrade picks per level-up, 5 rarities with weights 60/25/10/4/1.
Pitfall: upgrades that don't change playstyle; no synergy.

### 3. Shooter (twin-stick / bullet-hell / FPS)
Systems: weapons with distinct roles, ammo/reload or heat, enemy waves with telegraphs, bosses with patterns, pickups.
Numbers: player TTK 4–6 hits, enemy TTK 0.5–2 s for fodder, projectile speed 400–900 px/s, bullets pooled.
Pitfall: bullet visibility, no telegraph, unreadable hitboxes (use small player hitbox).

### 4. Tower Defense
Systems: path or grid, 5+ towers (single, splash, slow, support, long-range), upgrade tiers, wave composer, sell/refund 70%.
Numbers: cost growth 1.15×/upgrade, enemy HP growth 1.12×/wave, 20–30 waves, boss every 10.
Pitfall: one dominant tower; waves that require no decisions.

### 5. RPG / Action RPG
Systems: stats (STR/DEX/INT/VIT), inventory, loot tables, XP curve, quests, dialogue, skill tree, equipment slots.
Numbers: XP to level n = 50 × n^1.6, damage = atk × (100 / (100 + def)), crit 5% × 1.5.
Pitfall: huge content before combat is fun; unreadable menus.

### 6. Puzzle (match-3, sokoban, physics)
Systems: rule set, undo, hints, 100+ levels from generator + hand-tuned set, stars (1–3), difficulty curve.
Numbers: new concept every 5 levels, 1 "breather" per 4 levels.
Pitfall: unsolvable generated levels → always run a solver in tests.

### 7. Survival / Crafting
Systems: needs (health, hunger, stamina), gather→craft→build loop, day/night, threats, tech tree, base storage.
Numbers: day 8 min, night 3 min; recipes cost 2–5 raw items; tool tiers 1→4.
Pitfall: tedious grind; unclear next goal. Always show a "next objective".

### 8. Racing
Systems: spline track, checkpoints, AI rubber-banding, drift/boost, lap timer, ghost, upgrades.
Numbers: 3 laps, AI 90–105% of player pace, boost 1.6× for 1.5 s.
Pitfall: floaty steering; use arcade physics, not sim.

### 9. Idle / Incremental
Systems: generators, multipliers, prestige, offline progress (cap 8–12 h), big-number formatting, achievements.
Numbers: cost = base × 1.07–1.15^owned; prestige at ~1e6 resets for +X% permanent.
Pitfall: no decisions; add choice via branching upgrades.

### 10. Card Battler / Deckbuilder
Systems: deck, hand 5, energy 3, intent-telegraphing enemies, relics, map nodes, rewards pick 1 of 3.
Numbers: starter deck 10 cards, enemy HP 40–60 early, block resets each turn.
Pitfall: infinite combos with no counterplay.

### 11. Endless Runner
Systems: lane or auto-run, obstacle chunks (hand-made patterns spawned randomly), coins, power-ups, speed ramp, missions.
Numbers: speed +3% / 10 s up to cap, 12–20 chunk patterns, revive via ad/coins.
Pitfall: unfair spawn combos → validate chunk joins.

### 12. Metroidvania
Systems: interconnected map, ability gates (double-jump, dash, wall-climb), map screen, save rooms, backtracking shortcuts.
Numbers: 4–6 abilities, 5 zones, each ability opens a new zone + 2 shortcuts.
Pitfall: sequence breaks that soft-lock. Track "ability flags" in save data and test every gate.

### Genre blending
Pick one primary genre for controls and one secondary for meta (e.g. shooter + roguelite upgrades + idle base-building).

---

## Quick-pick genre table (verbs → loop → typical session)

| Genre | Core verbs | Loop | Session |
|---|---|---|---|
| Roguelike / Roguelite | move, attack, dodge/dash | clear room -> pick 1 of 3 upgrades -> tougher room -> boss | 8-15 min |
| Platformer | run, jump, interact/attack | traverse hazards -> collect -> reach exit -> new mechanic | 5-10 min |
| Shooter (twin-stick / bullet-hell / FPS) | move, aim/shoot, special ability | survive wave -> collect XP/loot -> level up -> bigger wave | 5-12 min |
| Tower Defense | place, upgrade, target/ability | build between waves -> watch/assist -> earn gold -> upgrade -> boss wave | 10-20 min |
| RPG / Action RPG | move, attack, use skill, talk | explore -> fight -> loot -> level up -> quest turn-in | 15-30 min |
| Puzzle | select, swap/move, undo | read board -> plan -> act -> solve -> new rule | 3-8 min |
| Survival / Crafting | gather, craft, build/defend | gather -> craft -> survive night -> expand base -> tech up | 15-30 min |
| Racing | steer, accelerate/brake, boost/drift | race -> win credits -> upgrade car -> harder league | 3-6 min |
| Idle / Incremental | tap, buy, prestige | earn -> buy generators -> multiply -> prestige reset | 1-3 (many per day) min |
| Card Battler / Deckbuilder | play card, end turn, choose reward | fight -> choose card/relic -> map node -> boss | 15-30 min |
| Endless Runner | switch lane/jump, slide, use power-up | run -> collect coins -> die -> upgrade -> beat high score | 1-4 min |
| Metroidvania | run/jump, attack, use ability | explore -> hit gate -> find ability -> backtrack -> new area | 20-40 min |
| Other / Hybrid (auto-detect) | move, act, special | act -> feedback -> reward -> escalation | 5-10 min |

---

## Genre detail: twists, enemy rosters, upgrades, asset search terms

### Roguelike / Roguelite
- **Detect by keywords:** roguelike, roguelite, dungeon, procedural
- **Core verbs:** move, attack, dodge/dash
- **Loop:** clear room -> pick 1 of 3 upgrades -> tougher room -> boss
- **Distinctive twist options:** synergy-based upgrade tags (fire+chain); risk/reward curse rooms; daily seed with leaderboard
- **Enemy / obstacle roster:** Swarmer, Archer, Charger, Shield bearer, Summoner, Elite variants, Floor boss
- **Upgrade set:** Damage, Attack speed, Projectile count, Dash charges, Lifesteal, Chain lightning, Orbiting blades
- **Asset search terms:** dungeon tileset; hero sprite; monster sprite pack; dungeon music loop
- **Also load skills:** level-design-progression, economy-balancing, ai-pathfinding-behavior
- **Target session:** 8-15 minutes

### Platformer
- **Detect by keywords:** platformer, platform, jump, mario, metroid, side-scroller, sidescroller
- **Core verbs:** run, jump, interact/attack
- **Loop:** traverse hazards -> collect -> reach exit -> new mechanic
- **Distinctive twist options:** gravity flip; grapple hook; time rewind on death
- **Enemy / obstacle roster:** Patroller, Jumper, Flyer, Spike trap, Turret, Boss
- **Upgrade set:** Double jump, Dash, Wall climb, Extra heart, Magnet
- **Asset search terms:** platformer tileset; platformer character sprite; parallax background; platformer music
- **Also load skills:** level-design-progression
- **Target session:** 5-10 minutes

### Shooter (twin-stick / bullet-hell / FPS)
- **Detect by keywords:** shooter, shoot, space, bullet, fps, gun, zombie, survivor, survivors, arena
- **Core verbs:** move, aim/shoot, special ability
- **Loop:** survive wave -> collect XP/loot -> level up -> bigger wave
- **Distinctive twist options:** weapon fusion; overheat instead of ammo; enemy bullets can be reflected
- **Enemy / obstacle roster:** Grunt, Runner, Spitter (ranged), Tank, Exploder, Mini-boss, Boss
- **Upgrade set:** Fire rate, Spread shot, Piercing, Explosive rounds, Shield, Pickup magnet
- **Asset search terms:** top down shooter sprites; bullet projectile sprites; explosion spritesheet; shooter sfx
- **Also load skills:** ai-pathfinding-behavior, economy-balancing, level-design-progression
- **Target session:** 5-12 minutes

### Tower Defense
- **Detect by keywords:** tower defense, tower-defense, defend, defence, defense, wave defense
- **Core verbs:** place, upgrade, target/ability
- **Loop:** build between waves -> watch/assist -> earn gold -> upgrade -> boss wave
- **Distinctive twist options:** towers combine into hybrids; enemies can destroy towers; player hero fights alongside
- **Enemy / obstacle roster:** Runner, Armored, Flyer, Healer, Splitter, Boss
- **Upgrade set:** Arrow tower, Cannon (splash), Frost (slow), Tesla (chain), Support aura, Sniper
- **Asset search terms:** tower defense tileset; tower defense towers sprites; creep enemy sprites; tower defense ui
- **Also load skills:** level-design-progression, economy-balancing, ai-pathfinding-behavior
- **Target session:** 10-20 minutes

### RPG / Action RPG
- **Detect by keywords:** rpg, role playing, role-playing, quest, adventure, fantasy, zelda, diablo
- **Core verbs:** move, attack, use skill, talk
- **Loop:** explore -> fight -> loot -> level up -> quest turn-in
- **Distinctive twist options:** class-less skill tree; companion with own personality; world reacts to reputation
- **Enemy / obstacle roster:** Slime, Bandit, Skeleton archer, Golem, Mage, Dragon boss
- **Upgrade set:** Strength, Dexterity, Intelligence, Vitality, Gear tiers, Skill unlocks
- **Asset search terms:** rpg tileset; rpg character sprites; inventory icons; fantasy music loop
- **Also load skills:** narrative-worldbuilding, economy-balancing, ai-pathfinding-behavior, level-design-progression
- **Target session:** 15-30 minutes

### Puzzle
- **Detect by keywords:** puzzle, match, match-3, sokoban, brain, logic, word
- **Core verbs:** select, swap/move, undo
- **Loop:** read board -> plan -> act -> solve -> new rule
- **Distinctive twist options:** rewindable time; two worlds at once; rules change every 5 levels
- **Enemy / obstacle roster:** Blocker tile, Timer, Locked tile, Moving hazard
- **Upgrade set:** Hint, Undo, Shuffle, Hammer, Skip level
- **Asset search terms:** puzzle game ui; gem icons; casual game background; puzzle sfx
- **Also load skills:** level-design-progression, ui-ux-controls
- **Target session:** 3-8 minutes

### Survival / Crafting
- **Detect by keywords:** survival, craft, crafting, base building, sandbox, minecraft, island
- **Core verbs:** gather, craft, build/defend
- **Loop:** gather -> craft -> survive night -> expand base -> tech up
- **Distinctive twist options:** base needs power/food logistics; weather events; tameable creatures
- **Enemy / obstacle roster:** Wolf, Night creature, Raider, Boss beast
- **Upgrade set:** Tool tiers, Armor, Workbench, Furnace, Storage, Turrets
- **Asset search terms:** survival game icons; top down nature tileset; crafting ui; ambient forest loop
- **Also load skills:** game-architecture, economy-balancing, level-design-progression, ai-pathfinding-behavior
- **Target session:** 15-30 minutes

### Racing
- **Detect by keywords:** racing, race, car, drift, kart, driving
- **Core verbs:** steer, accelerate/brake, boost/drift
- **Loop:** race -> win credits -> upgrade car -> harder league
- **Distinctive twist options:** track changes each lap; weapons/pickups; ghost races
- **Enemy / obstacle roster:** AI racer (aggressive), AI racer (clean), Rival boss
- **Upgrade set:** Engine, Tires, Nitro, Handling, Paint
- **Asset search terms:** low poly car model; race track kit; racing sfx engine; racing music
- **Also load skills:** economy-balancing, ai-pathfinding-behavior
- **Target session:** 3-6 minutes

### Idle / Incremental
- **Detect by keywords:** idle, incremental, clicker, tycoon, cookie
- **Core verbs:** tap, buy, prestige
- **Loop:** earn -> buy generators -> multiply -> prestige reset
- **Distinctive twist options:** active mini-games boost idle rate; branching upgrade trees; world map unlocks
- **Enemy / obstacle roster:** Boss timer, Milestone gate
- **Upgrade set:** Generators, Multipliers, Automation, Prestige perks
- **Asset search terms:** idle game ui kit; coin icons; cartoon icons; casual ui sfx
- **Also load skills:** economy-balancing, ui-ux-controls
- **Target session:** 1-3 (many per day) minutes

### Card Battler / Deckbuilder
- **Detect by keywords:** card, deckbuilder, deck, tcg, slay the spire
- **Core verbs:** play card, end turn, choose reward
- **Loop:** fight -> choose card/relic -> map node -> boss
- **Distinctive twist options:** cards degrade/upgrade in battle; enemy intents are manipulable; shared deck co-op
- **Enemy / obstacle roster:** Cultist, Slime, Elite, Act boss
- **Upgrade set:** Attack cards, Block cards, Power cards, Relics, Potions
- **Asset search terms:** card game frame ui; card game icons; fantasy portrait pack; card sfx
- **Also load skills:** economy-balancing, ui-ux-controls, level-design-progression
- **Target session:** 15-30 minutes

### Endless Runner
- **Detect by keywords:** runner, endless, infinite, subway, dash
- **Core verbs:** switch lane/jump, slide, use power-up
- **Loop:** run -> collect coins -> die -> upgrade -> beat high score
- **Distinctive twist options:** run through shifting dimensions; chase-the-boss sections; co-op ghost
- **Enemy / obstacle roster:** Low barrier, High barrier, Moving hazard, Chaser
- **Upgrade set:** Magnet, Shield, Score multiplier, Head start, Jetpack
- **Asset search terms:** endless runner sprites; runner background parallax; coin sprite; casual music loop
- **Also load skills:** economy-balancing, ui-ux-controls
- **Target session:** 1-4 minutes

### Metroidvania
- **Detect by keywords:** metroidvania, castlevania, souls, interconnected
- **Core verbs:** run/jump, attack, use ability
- **Loop:** explore -> hit gate -> find ability -> backtrack -> new area
- **Distinctive twist options:** map is a living creature; abilities are swappable; time-of-day changes gates
- **Enemy / obstacle roster:** Zone enemies x5, Mini-bosses x4, Final boss
- **Upgrade set:** Double jump, Dash, Wall climb, Ranged attack, Max HP shards
- **Asset search terms:** metroidvania tileset; gothic sprite pack; dark ambient loop; pixel art boss sprite
- **Also load skills:** level-design-progression, narrative-worldbuilding, ai-pathfinding-behavior
- **Target session:** 20-40 minutes

> For an unrecognized or hybrid idea ("custom"): pick the closest two genres, fuse their verbs into one loop, and add one twist from either list.

---

## Additional genre frames (loop beats)

### Action roguelite (action)
- **Player verb:** Master
- **Loop:** Scout the arena and read threats → Commit to attacks, dodges and abilities → Collect resources and choose an upgrade → Push into a harder encounter or extract

### Adventure RPG (rpg)
- **Player verb:** Become
- **Loop:** Accept a goal with a personal stake → Explore, fight and solve a localized problem → Earn gear, allies and story revelations → Return stronger and unlock a new route

### Tactical strategy (strategy)
- **Player verb:** Outthink
- **Loop:** Read terrain, intelligence and enemy intent → Spend a limited action economy → Resolve simultaneous consequences → Adapt the plan and expand strategic options

### Precision platformer (platformer)
- **Player verb:** Flow
- **Loop:** Read a movement challenge → Chain jumps, dashes and environmental verbs → Recover from a fast, legible failure → Reach a checkpoint and add a movement twist

### Arcade racing (racing)
- **Player verb:** Outdrive
- **Loop:** Learn the next corner and rival pattern → Trade speed, grip and risk through the racing line → Earn boost from expressive driving → Finish, tune and retry for a better line

### Systemic puzzle (puzzle)
- **Player verb:** Discover
- **Loop:** Observe a compact rule-driven space → Form and test a hypothesis → Receive immediate causal feedback → Combine learned rules in a surprising new way

### Cozy simulation (simulation)
- **Player verb:** Nurture
- **Loop:** Choose a meaningful short-term project → Gather and transform resources → Improve a place or relationship → Express creativity and reveal the next possibility

### Survival horror (horror)
- **Player verb:** Endure
- **Loop:** Explore under incomplete information → Manage scarce safety resources → Avoid or confront a telegraphed threat → Reach temporary safety and recontextualize the danger

### Tactical shooter (shooter)
- **Player verb:** Outmaneuver
- **Loop:** Acquire target and positional information → Move, aim and coordinate a short engagement → Confirm the threat and recover resources → Reposition before the next escalation
