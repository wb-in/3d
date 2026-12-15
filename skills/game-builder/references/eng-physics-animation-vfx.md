# Engineering: Physics, Animation & VFX

Stable fixed-step physics, responsive animation state machines and performant, readable effects.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Physics, Animation & VFX
*Technology · Use when: Physics interactions, character motion, vehicles, ragdolls, particles, trails, or combat impacts.*

**Core instruction:** Use fixed timesteps and explicit collision layers; interpolate visuals without making gameplay frame-dependent. Keep cosmetic physics non-authoritative, pool effects, cap simultaneous particles, and provide reduced-motion and reduced-effects modes.

**Procedure**
1. Define fixed-step simulation, units, collision layers, interpolation, and gameplay versus cosmetic physics.
2. Build animation states with transitions, root-motion policy, interruption rules, and synchronized gameplay events.
3. Pool particles and decals, cap overdraw, and provide reduced-effects settings.
4. Test extreme frame rates, high speeds, spawning inside geometry, and repeated impacts for instability.

**Deliverables**
- Physics layer matrix
- Animation state graph
- VFX budgets and pooling rules

**Quality gates**
- [ ] Simulation is frame-rate independent
- [ ] Cosmetics cannot change authoritative outcomes
- [ ] Effects never hide critical tells

---

## Physics & Simulation
*Engineering · Make motion stable, deterministic where needed and fun first.*

Controls timestep, collision layers, forces and constraints for predictable gameplay across hardware.

**Procedure**
1. Run gameplay physics on a fixed timestep and interpolate visuals; cap accumulated time after long frames.
2. Define collision layers and triggers explicitly, including projectiles, debris, sensors and moving platforms.
3. Use gameplay-authored impulses and caps rather than relying on default material values.
4. Test sleeping bodies, tunneling, extreme velocities, low frame rates and destruction of referenced bodies.

**Outputs**
- Physics layer matrix
- Timestep policy
- Collision handling
- Stability tests

**Checks**
- [ ] No NaN transforms or unbounded velocities survive a simulation step.
- [ ] Gameplay outcome is acceptably stable across target frame rates.
- [ ] Collision callbacks are safe when entities are destroyed during contact.

**Useful tools / techniques:** Fixed-step solver, Physics debug draw, Determinism replay

---

## Animation & VFX
*Experience · Communicate state first, spectacle second.*

Coordinates animation state, timing, effects and camera feedback without sacrificing clarity or frame rate.

**Procedure**
1. Define animation transitions by gameplay state and interruption priority rather than chaining arbitrary clips.
2. Drive effects from authoritative gameplay events with unique event IDs to prevent duplicates.
3. Budget particles, overdraw, lights and decal lifetime per platform; pool frequently spawned effects.
4. Create reduced-flash and reduced-motion variants while preserving timing information through shape and sound.

**Outputs**
- Animation state graph
- VFX event contract
- Effect budgets
- Reduced-motion variants

**Checks**
- [ ] No visual effect hides a hostile telegraph.
- [ ] Animation completion is not the sole source of critical gameplay truth.
- [ ] Effects clean themselves up after scene changes and entity destruction.

**Useful tools / techniques:** Blend trees, Shader graph, Particle profiler
