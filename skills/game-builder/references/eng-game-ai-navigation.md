# Engineering: Game AI, Pathfinding, Steering & Perception

Readable, fair, performant AI using perception, behavior trees/state machines and navigation.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Game AI, Navigation & Perception
*Technology · Use when: NPCs, companions, enemies, crowds, wildlife, workers, racing opponents, or tactical agents.*

**Core instruction:** Implement explicit perception, decision, action, and recovery states. AI must use information available to the agent, handle unreachable targets and stuck movement, stagger expensive updates, and expose visual debugging for every decision.

**Procedure**
1. Choose state machines, behavior trees, utility, planners, or learned methods only where their tradeoffs fit.
2. Model perception with range, line of sight, memory, alert propagation, and loss of target.
3. Handle path invalidation, local avoidance, stuck recovery, off-mesh traversal, and unreachable goals.
4. Budget sensing and decision frequency; add debug rendering for state, target, path, and perceived stimuli.

**Deliverables**
- Behavior model
- Perception and navigation specification
- AI debug overlay

**Quality gates**
- [ ] Agents recover from blocked paths
- [ ] AI never reads forbidden hidden state
- [ ] Worst-case CPU stays bounded

---

## Enemy AI, Pathfinding & Steering

### Choose by complexity
| Need | Technique |
|---|---|
| Simple enemies | Finite State Machine (Idle → Chase → Attack → Flee) |
| Many branching behaviors | Behavior Tree |
| Believable choices | Utility AI (score each action 0–1, pick best) |
| Planning (NPC goals) | GOAP |
| Hordes (100+) | Flow field + steering, simple state |

### Steering behaviors (combine as weighted sum)
Seek · Flee · Arrive · Pursue · Wander · **Separation** (avoid crowding, essential for hordes) · Obstacle avoidance · Cohesion/alignment (flocks).

### Pathfinding
- **A\*** on grid/navmesh with Manhattan/octile heuristic; recompute every 0.3–0.5 s, not every frame
- **Flow field** (Dijkstra from target): one computation serves all enemies
- Godot: NavigationServer2D/3D · Unity: NavMesh · Phaser: easystarjs

### Readable AI (fun > smart)
- **Telegraph** every attack: 0.3–1.0 s windup with distinct color/sound
- Attack tokens: max 2–3 enemies attack simultaneously
- Reaction delay 150–300 ms and aim error so enemies feel fair
- Give enemies a *role*: tank, flanker, ranged, support (heals/buffs), swarmer

### Boss design template
~~~
Phase 1 (100–66% HP): 2 simple attacks, learn the patterns
Phase 2 (66–33%):     adds new attack + minions, arena hazard
Phase 3 (33–0%):      faster, combos, enrage; always a 2 s vulnerability window after big attacks
Rules: telegraphs, checkpoints before fight, health bar with phase marks, victory reward + cutscene beat
~~~

### Bullet-hell patterns (parametric)
Radial burst(n, speed) · Spiral(angularStep) · Aimed spread(n, arc) · Sine wave · Homing delay · Rain from edge. Compose from a pattern table in JSON.

### Companion/ally AI
Follow at offset with leash distance; teleport if > 2 screens away; avoid blocking player; assist-targeting the player's target.

### Debugging
Draw: current state text above head, vision cones, path polyline, target line.
