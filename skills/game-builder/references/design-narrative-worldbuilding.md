# Design: Narrative, Dialogue & Worldbuilding

Story that serves play: environmental storytelling, quests, dialogue and lore that never blocks the player.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Narrative & Environmental Story
*Experience · Use when: The concept depends on story, quests, dialogue, mysteries, factions, or a memorable world.*

**Core instruction:** Integrate narrative with mechanics and environment. Implement explicit quest state transitions, conditional dialogue, idempotent rewards, skip/recovery behavior, and save-safe scene interruption rather than linear text dumps.

**Procedure**
1. Define the protagonist's want, need, opposition, and the theme expressed by the central mechanic.
2. Convert exposition into observable places, choices, discoveries, and consequences wherever possible.
3. Track narrative flags in one source of truth with re-entry, skipping, and interrupted-scene behavior.
4. Test that critical information survives different routes and that optional lore remains optional.

**Deliverables**
- Narrative beat map
- Quest state graph
- Dialogue and barks with conditions

**Quality gates**
- [ ] Story does not stall the core loop
- [ ] Quest states cannot dead-end
- [ ] Critical scenes are recoverable

---

## Narrative, Dialogue & Worldbuilding

### Principle: story serves gameplay
Deliver story **through play** (environment, enemy design, item text), not cutscene walls. Skippable always.

### Story in 5 beats (works for any genre)
1. Status quo + hook (30 s) · 2. Inciting incident (goal appears) · 3. Escalation (3 acts of levels/zones) · 4. Dark moment / twist · 5. Climax + resolution.
Map beats to boss fights and biome changes.

### World bible (half page)
Setting · Tone (3 adjectives) · Factions (2–4) · Player role · Antagonist motive · 5 place names · Naming style rules · Visual motifs.

### Characters
Each has: want, flaw, voice (3 speech tics), visual silhouette. NPC barks (short lines) bring worlds alive: 10 per type.

### Dialogue data (JSON; engine-agnostic)
~~~
{ "id":"blacksmith_intro", "nodes":{
  "start":{"speaker":"Brom","text":"Need steel?","choices":[
     {"text":"Show wares","next":"shop"},
     {"text":"Any work?","next":"quest","if":"!quest.rats.started"} ]},
  "quest":{"text":"Rats in my cellar.","effects":["start:rats"],"next":null} } }
~~~
Tools: Ink (inkle), Yarn Spinner, Dialogic (Godot), or the JSON above with conditions and effects.

### Quest system
Quest = id, title, objectives[] (kill N, collect N, reach place, talk to), rewards, state (locked/active/done), journal text. Event-bus-driven objective tracking. Always show next objective marker + journal.

### Procedural flavor
Name generators (syllable tables), item descriptions from templates, rumor/lore snippets on loading screens.

### Localization-ready
Keys not literals: "npc.brom.greeting". Avoid concatenating sentences.

### Length control
Text boxes ≤ 140 chars, ≤ 3 lines; typewriter effect with skip; voice not required.

---

## Narrative, Quests & Worldbuilding
*Design · Put story inside player action and consequence.*

Creates environmental storytelling, quest states and dialogue that respect pacing and player agency.

**Procedure**
1. Express the central conflict through a problem the player repeatedly acts on, not exposition alone.
2. Give each quest an objective, complication, meaningful choice and state-aware resolution.
3. Implement idempotent quest updates and define behavior for abandoned, completed and out-of-order objectives.
4. Keep interactive dialogue concise; move optional depth into reusable barks, artifacts and environments.

**Outputs**
- Story spine
- Quest state graph
- Dialogue rules
- Environmental story beats

**Checks**
- [ ] Objectives remain recoverable after save, death or unexpected event order.
- [ ] Characters react to major player choices.
- [ ] Skipping dialogue never skips required gameplay state updates.

**Useful tools / techniques:** Ink, Yarn Spinner, Quest graph validator
