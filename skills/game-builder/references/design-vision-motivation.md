# Design: Vision, Idea Expansion & Player Motivation

Turn a one-line request into a testable creative north star, then design motivation and session shape that respects the player.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Idea Expander

Turns "make a space shooter" into a design that is specific, scoped and buildable.

### Step 1 — Extract the 4 knowns
Genre · Theme · Platform · Perspective (2D side / top-down / isometric / 3D first-person / 3D third-person). Anything missing → pick from the defaults table.

| Missing | Default |
|---|---|
| Platform | PC + Android (touch + keyboard + gamepad) |
| Perspective | 2D top-down for action, 2D side for platformers, 3D only if user asks |
| Art style | Pixel art 16–32px or flat vector (cheapest to harvest, easiest to keep consistent) |
| Session length | 3–10 minutes (mobile-friendly runs) |
| Progression | Run-based + permanent upgrades |
| Players | Single-player |

### Step 2 — Write the one-page GDD
~~~
TITLE:        (catchy, 1-3 words)
ELEVATOR:     "<Verb> as <player fantasy> to <goal> while <obstacle>."
PILLARS (3):  e.g. Fast, Readable, Always-one-more-run
CORE VERBS:   3 max (move, shoot, dash)
CORE LOOP:    (10-30 s)  act -> feedback -> reward -> harder act
SESSION LOOP: (3-10 min) start run -> escalate -> boss/climax -> result screen
META LOOP:    (days)     currency -> permanent upgrades/unlocks -> new builds
WIN / LOSE:   explicit
CONTROLS:     per platform
CONTENT:      N enemies, N levels/biomes, N weapons/abilities, N bosses
ART/AUDIO:    palette, resolution, music mood, SFX list
RISKS:        top 3 + mitigation
~~~

### Step 3 — Add the "hook" (what makes it not generic)
Apply ONE twist from this list to the base genre:
- **Constraint twist**: can't stop moving, one life per level, limited ammo
- **Mashup**: tower defense + roguelike deck, farming + dungeon crawler
- **Time twist**: rewind, time loop, day/night phases with different rules
- **Physics twist**: grapple, gravity flip, destructible terrain
- **Social twist**: ghost replays of other runs, daily seed leaderboard

### Step 4 — Expand each noun into content tables
Example for "zombie survival":
| Enemy | Role | HP | Speed | Behavior |
|---|---|---|---|---|
| Walker | Fodder | 20 | 40 | Chase straight |
| Runner | Pressure | 10 | 90 | Chase, erratic |
| Brute | Tank | 120 | 25 | Charges after 2s windup |
| Spitter | Ranged | 25 | 35 | Keeps 200px, lobs acid |
| Boss: Hive Mother | Boss | 1500 | 30 | 3 phases, spawns walkers |

Always produce tables for: enemies, weapons/abilities, upgrades, levels/biomes, items. Aim for **numbers that scale** (see *Economy & Balancing*).

### Step 5 — Name the milestones
M1 Slice · M2 Content · M3 Meta · M4 Polish · M5 Ship. Each ends with a runnable build.

### Anti-patterns
- Writing a 40-page GDD. Max: 1 page + data tables.
- Adding more than 3 core verbs.
- Starting with menus before the core loop is fun.
- "Open world / MMO / photoreal" for a solo AI build — down-scope to a tight, systemic slice.

---

## Vision & Experience Target
*Direction · Use when: Every new game, reboot, or major feature; especially when the prompt is only one sentence.*

**Core instruction:** Before coding, infer a precise player fantasy and three mutually distinct pillars. Preserve the user's intent, fill missing details with genre-appropriate choices, and record assumptions instead of blocking on questions.

**Procedure**
1. Extract the player fantasy, verb, setting, emotional arc, and intended session length from the request.
2. Write a one-sentence high concept and three experience pillars; each pillar must forbid a tempting opposite.
3. Define the smallest experience that proves the fantasy and explicitly list non-goals.
4. Create one observable success test: what a new player should understand, feel, and do in five minutes.

**Deliverables**
- High concept
- Three experience pillars
- Scope fence and five-minute experience test

**Quality gates**
- [ ] Every major feature supports a pillar
- [ ] Non-goals are explicit
- [ ] The fantasy is visible in play, not only lore

---

## Player Motivation & Session Shape
*Direction · Use when: The game needs progression, retention, replayability, or a satisfying short-session structure.*

**Core instruction:** Design nested goals for the next 30 seconds, 5 minutes, and full campaign. Favor mastery and discovery; never use dark patterns, fake scarcity, or reward schedules that exploit the player.

**Procedure**
1. Separate intrinsic motives (mastery, expression, discovery) from extrinsic rewards (currency, unlocks, ranks).
2. Map short, medium, and long goals onto a typical session with clear start and stopping points.
3. Give rewards new decisions or expressive options rather than only larger numbers.
4. Remove dead time, compulsory repetition, and rewards that punish a player for stopping.

**Deliverables**
- Motivation map
- Session timeline
- Goal and reward hierarchy

**Quality gates**
- [ ] A goal is always legible
- [ ] Rewards alter play
- [ ] Leaving and returning are low-friction

---

## Game Vision & Pillars
*Design · Turn a loose idea into decisions a team can use.*

Defines the player fantasy, audience, differentiator and three non-negotiable design pillars before production expands.

**Procedure**
1. Extract nouns, verbs, emotions and constraints from the user's idea; ask no blocking questions and state reasonable assumptions.
2. Write one player-centered fantasy using the form: the player becomes X, does Y, to feel Z.
3. Create three pillars that can reject features. For each, include an observable playtest behavior, not an abstract adjective.
4. List explicitly excluded features and define the smallest experience that proves the fantasy.

**Outputs**
- One-sentence fantasy
- Three design pillars
- Scope boundaries
- Experience success criteria

**Checks**
- [ ] Every major mechanic supports at least one pillar.
- [ ] A new player can describe the fantasy after ten minutes.
- [ ] The differentiator is visible in play, not only in lore.

**Useful tools / techniques:** Opportunity canvas, Pillar test, Competitive frame

---

## Player Psychology & Motivation
*Design · Design for autonomy, mastery and meaningful goals.*

Maps intrinsic motivation, session intent and emotional pacing without relying on coercive retention tricks.

**Procedure**
1. Identify the target player's desired competence, autonomy, social connection or expression.
2. Define goals for the first minute, first session and first week; ensure each is understandable in-world.
3. Plan alternating tension, release, discovery and celebration beats across a representative session.
4. Remove rewards that punish absence or obscure odds; prefer goals players choose and understand.

**Outputs**
- Audience motivations
- Session goals
- Emotional intensity curve
- Ethical retention rules

**Checks**
- [ ] Rewards change decisions or expression rather than only increasing numbers.
- [ ] Failure provides information and a plausible next attempt.
- [ ] The game remains satisfying without daily streak pressure.

**Useful tools / techniques:** SDT mapping, Session storyboard, Intensity curve
