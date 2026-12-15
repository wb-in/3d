# Tuning Cheatsheet: Starting Numbers, Enemy Archetypes & Boss Templates

Concrete defaults so an agent never has to invent numbers from nothing. **These are starting values, not laws:** expose every one as data, playtest, then adjust. Where the project has declared budgets, those win.

## 1. Input & feel defaults

| Parameter | Default | Notes |
|---|---|---|
| Input buffer | 120 ms | Buffer the next action during recovery |
| Action anticipation | 80–180 ms | Wind-up before the active window |
| Action recovery | 180–320 ms | Readable commitment cost |
| Coyote time (platformers) | 100 ms | Jump still allowed after leaving a ledge |
| Jump buffer (platformers) | 120 ms | Early jump press is remembered |
| Corner correction | ≤ 6 px | Nudges the player around ledge corners |
| Puzzle step presentation | 150–250 ms | Allow instant-resolve for experts |
| Puzzle undo depth | ≥ 200 states | Restart stays a separate action |
| Racing steering response | 140 ms | Fixed-step vehicle dynamics |
| Draft window (racing) | 1.5–4 car lengths | Builds boost |
| Off-track grip (racing) | 65% | Rough surfaces slow but don't stop |
| Collision slowdown cap (racing) | ≤ 35% | Never hard-stop the player |
| Boost (racing) | 1.35× for 1.8 s | Charged by clean drifts, near misses, slipstream |
| Stealth hearing radius | sprint 12 m · walk 4 m | Horror/stealth perception stimuli |
| Mark duration (shooter) | 3 s | Information-advantage mechanic |

## 2. Universal mechanics (layer under any genre)

### Commit & Recover
- **Rule:** Primary actions have a short anticipation, an active window and a readable recovery. Dodge or cancel rules are explicit rather than accidental.
- **Tuning:** Buffer inputs for 120 ms; 80–180 ms anticipation; 180–320 ms recovery.
- **Implementation:** Drive a data-authored action state machine; presentation listens to authoritative phase events.

### Resource Circuit
- **Rule:** Skilled play creates resource. Spending it now improves safety, while banking it unlocks stronger options after the encounter.
- **Tuning:** Cap at 100; common action grants 8–12; tactical spend costs 30; no passive loss while paused.
- **Implementation:** Route gains and spends through one transaction service with stable reasons and clamped values.

### Readable Escalation
- **Rule:** Encounter pressure rises through enemy composition and overlapping intents. Spawn safety and simultaneous attack caps remain fixed.
- **Tuning:** Start at threat budget 4; add 2 per wave; maximum 3 concurrent attack commitments.
- **Implementation:** A wave director spends a seeded budget on role costs and reserves spawn points outside the safety radius.

### Build-Changing Upgrades
- **Rule:** After each milestone choose one of three sidegrades. Options alter behavior, targeting or resource flow instead of only adding damage.
- **Tuning:** Three choices; no duplicate offered twice consecutively; maximum five stacks per modifier.
- **Implementation:** Compose tagged modifiers over base stats and recalculate derived values in a deterministic order.

## 3. Encounter fairness rules

- **Telegraph before damage, always.** A threat's wind-up must be readable (audio + visual) before it can hurt.
- **Reaction windows by audience:** everyone ≈ 850 ms · core ≈ 700 ms · hardcore ≈ 550 ms minimum.
- **Safe gaps** in attack patterns stay at least one player-width wide.
- **Spawn safety:** reserve spawn points outside a safety radius; fixed cap on simultaneous attack commitments (default 3).
- **Threat budget:** start at 4, add 2 per wave; spend a seeded budget on role costs.
- **Upgrades:** offer 3 sidegrades, no duplicate offered twice consecutively, cap stacks at 5 per modifier. Upgrades should change behavior or resource flow, not only add damage.
- **Counterplay:** every enemy and boss attack has at least one readable answer. No unavoidable damage.

## 4. Enemy archetype library

### General action / shooter / RPG roster (reskin per theme)
- **Skitter** · *Pursuer / space denial*
  - Behavior: Moves at a measured pace toward the player's predicted position, then overshoots after a missed lunge. Cheap alone; dangerous beside ranged roles.
  - Telegraph: Crouches and flashes its core for 450 ms before lunging along a locked line.
  - Counterplay: Sidestep after the line locks, then punish the 700 ms recovery.
- **Needler** · *Ranged pressure*
  - Behavior: Maintains a middle-distance orbit and leads shots only while the player moves in a stable direction. Repositions after two volleys.
  - Telegraph: A thin aiming ray brightens for 650 ms and locks 120 ms before firing.
  - Counterplay: Break line of sight, change direction after lock, or close distance during relocation.
- **Bulwark** · *Defender / formation anchor*
  - Behavior: Faces its shield toward the nearest threat and protects nearby allies. Turns slowly and charges when isolated.
  - Telegraph: Shield vents glow for 900 ms; a floor wedge shows the charge lane.
  - Counterplay: Flank the shield, bait the charge into a wall, or use piercing effects.
- **Weaver** · *Support / summoner*
  - Behavior: Seeks cover and periodically grows two fragile minions. Flees when pressured and never summons beyond the global population cap.
  - Telegraph: Three ground rings converge for 1.2 s at visible spawn points.
  - Counterplay: Interrupt the channel or destroy the rings before they converge.
- **Splitjaw** · *Disruptor / death burst*
  - Behavior: Alternates short rushes with a radial pulse. Splits into two smaller pursuers on defeat unless defeated by a charged attack.
  - Telegraph: Inhales with expanding cracks for 750 ms before its pulse; split bodies preview on low health.
  - Counterplay: Retreat beyond the ring or finish with a charged attack to prevent the split.

### Racing rivals
- **Sprinter** · *Pace rival / straight-line pressure*
  - Behavior: Builds speed on straights, brakes conservatively for hairpins and attempts clean passes only with a visible gap.
  - Telegraph: A passing chevron appears beside the rival 700 ms before it changes lane.
  - Counterplay: Defend one lane early, brake later, or use the rival's draft to slingshot on exit.
- **Drifter** · *Corner specialist*
  - Behavior: Sacrifices entry speed for a long controlled drift and strong corner exit, creating a moving but predictable obstacle.
  - Telegraph: Tire smoke and a projected arc show the drift direction before turn-in.
  - Counterplay: Take the inside line, avoid the smoke-obscured outer exit, or force an earlier drift on a short corner.
- **Blocker** · *Defensive rival / lane control*
  - Behavior: Mirrors the player's lane once per straight, never more than the allowed defensive move, and is vulnerable under braking.
  - Telegraph: Mirrors flash twice and the intended lane highlights for 600 ms.
  - Counterplay: Feint before the mirror locks, then switch back or outbrake the heavier vehicle.
- **Tactician** · *Boost strategist*
  - Behavior: Drafts behind the nearest rival and saves boost for overtaking zones rather than using it immediately.
  - Telegraph: A visible boost gauge fills and its exhaust brightens before activation.
  - Counterplay: Break its draft through a corner, defend the next passing zone, or bait boost where the straight is too short.
- **Wildcard** · *Risk taker / recovery test*
  - Behavior: Chooses rough shortcuts and recovers from mistakes quickly, gaining time on some surfaces and losing it on others.
  - Telegraph: Shortcut entrances and surface risk are signposted before the commitment point.
  - Counterplay: Stay consistent on the clean line or take the same shortcut with a more suitable tune.

### Puzzle hazards
- **Cursor** · *Grid pursuer / timing constraint*
  - Behavior: Advances exactly one tile after each player action along a displayed shortest path; it cannot act diagonally or off-turn.
  - Telegraph: Its next tile and full path are visible before the player commits.
  - Counterplay: Block the path with a crate, alter its target, or spend a turn making the displayed route longer.
- **Turret** · *Periodic beam / space partition*
  - Behavior: Rotates ninety degrees on a fixed turn cadence and activates every third turn, dividing safe and unsafe cells.
  - Telegraph: All future rotations and the firing countdown are printed on the turret base.
  - Counterplay: Rotate a mirror, interrupt its power circuit, or time movement around the deterministic cadence.
- **Bulwark** · *Pushable mass / traversal tool*
  - Behavior: Moves only when pushed, blocks beams and presses plates. Its mass determines which conveyors can move it.
  - Telegraph: Push arrows and destination cells appear on hover or focus, including invalid destinations.
  - Counterplay: Use it as a tool rather than a threat; undo freely when a push creates an unrecoverable arrangement.
- **Echo** · *Mimic / coupled simulation*
  - Behavior: Repeats the player's previous move on its own grid layer, with collisions resolved in a documented priority order.
  - Telegraph: A ghost preview shows both actors after the next input before commitment.
  - Counterplay: Use walls to desynchronize the echo, then deliberately resynchronize it on a plate or switch.
- **Prism** · *Beam splitter / state transformer*
  - Behavior: Splits one incoming beam into two colored outputs and rotates when struck by a pulse; colors follow one consistent mixing rule.
  - Telegraph: Input and output rays are drawn live, including the result after the next rotation.
  - Counterplay: Change incidence, recolor the source or combine outputs to satisfy multiple receivers at once.


## 5. Boss templates (three-phase structure)

Every boss teaches in phase I, tests in phase II, and combines prior patterns in phase III **without introducing a new attack language**. Always include a guaranteed punish/recovery window.

### Arena boss (action / shooter / RPG)
**Arena:** A circular multi-zone arena with four permanent landmarks, destructible cover only outside critical dodge routes, and a no-spawn safety ring at the entrance.

- **I · Read the rhythm**
  - Behavior: Alternates a three-lane sweep and a targeted slam. After each pair, the core opens for a guaranteed punish window.
  - Telegraph: Lane decals and a rising three-note cue; 700 ms minimum reaction window; safe gaps remain at least one player-width wide.
- **II · Break the pattern**
  - Behavior: At 65% health, rotates the safe zones, calls two pursuers and chains sweep into slam. Summons stop while the core is staggered.
  - Telegraph: Arena landmarks pulse in the rotation order for 1.1 s; summon circles appear before adds become active.
- **III · Master the storm**
  - Behavior: At 30% health, combines prior patterns faster but removes adds. Every third combo causes a long overheat and final damage opportunity.
  - Telegraph: A persistent overheat meter previews the combo count; no new attack language is introduced in this phase.

### Championship rival (racing)
**Arena:** A three-sector championship circuit with two viable racing lines, clearly signposted shortcut risk, and a practice mode using identical vehicle physics.

- **I · Learn the line**
  - Behavior: The rival runs a consistent reference pace and demonstrates the fastest route without blocking. The player can study its ghost after one attempt.
  - Telegraph: Braking markers, corner gears and racing-line highlights are visible before every technical sector.
- **II · Trade the lead**
  - Behavior: From the second lap, the rival drafts and attempts legal passes while weather reduces grip in one announced sector.
  - Telegraph: Passing chevrons, boost glow and a sector weather warning precede every major pace change.
- **III · Perfect the final sector**
  - Behavior: The rival spends its remaining boost according to visible reserve rules. Victory requires a clean exit and an intentional defense, not a rubber-band speed boost.
  - Telegraph: Boost reserve and intended passing zone remain visible; AI top speed never exceeds the published vehicle cap.

### Mastery chamber (puzzle)
**Arena:** A compact mastery chamber containing only previously introduced elements, with full undo, restart, step-through resolution and an optional hint ladder.

- **I · Reveal the invariant**
  - Behavior: The chamber asks the player to preserve one key resource while routing a beam and an echo to separate receivers.
  - Telegraph: Every move previews the complete next logical state before commitment.
- **II · Couple the systems**
  - Behavior: Solving the first receiver rotates the turret grid, coupling the beam puzzle to the pursuer cadence without introducing a new rule.
  - Telegraph: The rotation consequence is previewed on the receiver and can be undone like any other action.
- **III · Break the obvious solution**
  - Behavior: The final arrangement invalidates the most direct route but supports an elegant solution using the echo as a movable beam block.
  - Telegraph: A three-level hint ladder first restates the invariant, then highlights useful elements, and only finally shows one move.


## 6. Default controls scheme

**PC / Web**
- WASD / arrows / left stick: Move with normalized diagonal speed
- Pointer / right stick: Aim or inspect; auto-target fallback when no aim input exists
- Space / south face button: Dodge or context action; buffered for 120 ms
- Esc / Menu: Pause, settings and accessible controls

**Mobile touch**
- Left thumb drag: Floating movement stick with pointer-cancel handling
- Right thumb / auto aim: Primary action and nearest-threat targeting
- Large action button: Dodge or context action with cooldown ring
- System back / pause: Pause safely and preserve committed progress

**XR add-on**
- Left thumb drag: Floating movement stick with pointer-cancel handling
- Right thumb / auto aim: Primary action and nearest-threat targeting
- Large action button: Dodge or context action with cooldown ring
- System back / pause: Pause safely and preserve committed progress
- Tracked hands / controllers: Diegetic interaction; snap turn and seated/standing comfort options

## 7. Default technical stack checklist

- Data-authored gameplay definitions (JSON / Resources / ScriptableObjects / Data Assets)
- Fixed-step authoritative simulation, separated from presentation
- Versioned save schema with atomic writes
- Seeded RNG with replay logging
- Server-authoritative sessions with client prediction and idempotent commands (if multiplayer)
- Touch input abstraction, safe-area UI and application lifecycle adapter (if mobile)
- Engine-specific: Godot → typed GDScript + Resources + signal contracts · Unity → asmdefs + ScriptableObjects + Input System + Addressables · Unreal → C++ core + Blueprint presentation + Data Assets + Gameplay Tags · Web → TypeScript + Canvas/WebGL + Web Workers when measured
