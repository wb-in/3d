# Design: Procedural Generation & Run Structure

Seeded, validated, fair generation for runs, levels and content.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Procedural Generation & Runs
*Gameplay · Use when: Designing roguelikes, random maps, loot, daily challenges, or generative worlds.*

**Core instruction:** Use a serializable seeded RNG, never frame-dependent randomness for generation. Validate connectivity and critical resources, log rejected seeds, provide bounded retries and a known-good fallback, and make seeds replayable.

**Procedure**
1. Separate topology, encounter, reward, and cosmetic generation into deterministic seeded stages.
2. Constrain generation with reachability, resource, difficulty, spacing, and solvability validators.
3. Curate meaningful choice sets and prevent dead builds, impossible starts, and reward droughts.
4. Expose seed, generator version, and failure diagnostics; retain fallback layouts.

**Deliverables**
- Generation pipeline
- Constraint validators
- Seed replay and fallback system

**Quality gates**
- [ ] Seeds reproduce exactly
- [ ] Generated goals are reachable
- [ ] Failure has a safe fallback

---

## Procedural Generation
*Design · Generate variety that remains solvable and intentional.*

Uses seeded generation, constraints and validation for levels, loot and encounters.

**Procedure**
1. Separate layout, population and dressing passes; log the seed and generator version for reproduction.
2. Generate from authored modular rules, then validate connectivity, reachable rewards, spawn safety and difficulty budget.
3. Use rejection sampling with a hard attempt limit and a known-good fallback layout.
4. Keep cosmetic randomness separate from gameplay randomness so visual changes do not alter outcomes.

**Outputs**
- Seed contract
- Generation pipeline
- Solvability validator
- Fallback content

**Checks**
- [ ] The same seed and version reproduce the same playable result.
- [ ] 10,000 automated seeds produce no unreachable critical objectives.
- [ ] Fallback generation cannot recurse or stall the main thread.

**Useful tools / techniques:** PCG graphs, Wave function collapse, Seed fuzzing
