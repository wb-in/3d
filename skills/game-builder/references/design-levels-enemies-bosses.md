# Design: Levels, Encounters, Enemies & Bosses

Pacing, encounter composition, enemy roles with telegraphs and counterplay, and boss phase design.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Level, Encounter & Pacing
*Gameplay · Use when: Building stages, dungeons, open zones, puzzles, combat arenas, or mission content.*

**Core instruction:** Build levels around a teach–twist–test cadence. Use real traversal metrics and sightlines, stage encounters with distinct tactical roles, and include recovery beats plus meaningful optional routes.

**Procedure**
1. Give each level a teaching goal, twist, mastery test, landmark, and emotional pace.
2. Block out critical paths and optional routes at final movement scale before visual dressing.
3. Compose encounters from roles and terrain; provide telegraphs, safe reads, and recovery space.
4. Measure completion, deaths, confusion points, and route choices; revise the layout rather than adding instructions.

**Deliverables**
- Level beat sheet
- Metric-accurate blockout
- Encounter and pacing table

**Quality gates**
- [ ] Critical path is readable
- [ ] Challenge escalates fairly
- [ ] Optional exploration pays off

---

## Enemies, Bosses & Combat Ecology
*Gameplay · Use when: The game contains opponents, hazards, combat waves, tactical AI, or boss encounters.*

**Core instruction:** Implement enemies as genuinely different state machines or utility behaviors with perception, tells, cooldowns, and counterplay. Boss phases must add behavior, not merely health, and all damage must be avoidable through readable rules.

**Procedure**
1. Assign every enemy a tactical role, silhouette, movement pattern, attack tell, vulnerability, and counter.
2. Compose groups whose roles create decisions; cap simultaneous pressure and off-screen attacks.
3. Stage bosses as learn → combine → subvert → mastery, with checkpoints appropriate to the challenge.
4. Log damage sources and unsuccessful attempts to distinguish fair difficulty from unreadable chaos.

**Deliverables**
- Enemy role roster
- Attack telegraph timings
- Boss phase and counter matrix

**Quality gates**
- [ ] Threats are identifiable before impact
- [ ] Each enemy changes player decisions
- [ ] No unavoidable damage

---

## Level Design & Difficulty Curve

### The teach → test → twist → combine → boss pattern
1. **Teach** the mechanic in a safe space (no fail state)
2. **Test** with mild risk
3. **Twist** with a new context
4. **Combine** with previous mechanics
5. **Boss/Exam** uses all of them

### Pacing wave
Tension should rise and fall: *calm → rising → peak → release → bigger peak.* Never more than 3 minutes without a reward or a new thing.

### Wave composer (action games)
~~~
budget(wave) = 10 + wave * 6 + wave^1.4
spawn enemies from a pool until budget spent
cost: walker 1, runner 2, spitter 3, brute 8, elite 15
unlock enemy types by wave: walker 1, runner 3, spitter 5, brute 8
every 5th wave: mini-boss; every 10th: boss; wave pause 4 s with shop/upgrade
~~~

### Procedural generation recipes
| Need | Algorithm |
|---|---|
| Cave | Cellular automata (45% fill, 4–5 smoothing steps) |
| Dungeon rooms | BSP split or random room placement + corridors (MST) |
| Roguelike map | Graph of nodes with branching (StS-style): fight/elite/shop/rest/event |
| Platformer | Hand-authored chunks (20+) stitched with matching edge heights |
| Terrain | Simplex noise + thresholds for biomes |
| Puzzle | Generate from solved state by reverse moves, then verify with solver |

Always: **seeded RNG** (same seed → same level), **validate connectivity** (flood fill), place spawn far from exit, guarantee 1 reward per N rooms.

### Difficulty knobs (separate from content)
Enemy HP, damage, speed, spawn rate, telegraph time, player i-frames, checkpoint distance. Provide Easy/Normal/Hard as multipliers: 0.7 / 1.0 / 1.4.

### Adaptive difficulty (invisible)
~~~
if player died 3x in a row: reduce enemy damage 10%, add health drop
if cleared without damage twice: increase spawn budget 10%
clamp between 0.7x and 1.5x
~~~

### Tutorial rules
- Teach through play, not text walls. One prompt per new mechanic, shown at the moment of need, disappears when performed.
- Highlight interactables with outline/pulse.

### Level data format (example JSON)
~~~
{ "id": "forest-3", "seed": 1234, "biome": "forest",
  "waves": [{"t":0,"enemy":"walker","n":8}],
  "goal": {"type":"survive","seconds":90},
  "rewards": {"coins": 50, "unlock": "bow"} }
~~~

---

## Level & World Design
*Design · Teach through space, landmarks and controlled reveals.*

Creates navigable spaces that introduce mechanics safely, then combine and subvert them.

**Procedure**
1. Use introduce, practice, twist, combine and mastery beats for each major mechanic.
2. Place landmarks and composition cues so the critical path is readable without relying solely on arrows.
3. Add optional routes with previews of their risk and reward; reconnect branches to avoid dead-end friction.
4. Validate sightlines, traversal metrics, spawn safety and navigation on the smallest supported screen.

**Outputs**
- Level beat sheet
- Critical path and branches
- Landmark plan
- Encounter placement

**Checks**
- [ ] A first-time player can find the objective without external instruction.
- [ ] Safe teaching precedes high-pressure combination tests.
- [ ] Optional content adds a decision, not only extra walking.

**Useful tools / techniques:** Greybox, Heatmaps, Traversal metrics

---

## Enemy AI & Encounter Design
*Design · Create distinct opponents, not health-bar variations.*

Builds role-based enemy behaviors using perception, state machines, navigation and coordinated encounter composition.

**Procedure**
1. Give each enemy one tactical role, one exploitable weakness and one silhouette readable at gameplay distance.
2. Implement explicit idle, investigate, pursue, telegraph, attack, recover, stagger and disengage states with transition priorities.
3. Use perception memory and last-known-position instead of omniscience; prevent off-screen unfair attacks.
4. Compose encounters with a point budget and limit simultaneous high-pressure roles.

**Outputs**
- Enemy role roster
- AI state machines
- Perception rules
- Encounter budget

**Checks**
- [ ] Players can name how to counter each enemy after a few encounters.
- [ ] AI remains stable when blocked, crowded or losing its target.
- [ ] Encounter difficulty changes through composition, not only inflated stats.

**Useful tools / techniques:** Behavior trees, Finite state machines, Navigation debug views

---

## Boss Phases & Difficulty Direction
*Design · Stage fair, memorable tests of learned skills.*

Designs multi-phase encounters with escalating patterns, clear telegraphs and dynamic but bounded difficulty.

**Procedure**
1. Choose two existing player skills the boss tests and introduce one new twist, never an unrelated rule set.
2. Script three phases with changed geometry, timing or priorities; preserve consistent visual language for each attack.
3. Specify minimum reaction windows, safe zones, recovery punish windows and anti-repetition rules for every attack.
4. If adapting difficulty, change future encounter composition within declared bounds rather than secretly altering current hits.

**Outputs**
- Phase script
- Attack telegraph table
- Checkpoint policy
- Adaptive difficulty bounds

**Checks**
- [ ] Every damaging attack has a perceivable telegraph and at least one valid response.
- [ ] No phase becomes easier by waiting indefinitely.
- [ ] Repeated attempts shorten downtime and preserve learned progress.

**Useful tools / techniques:** Timeline editor, Attack sampler, Difficulty telemetry
