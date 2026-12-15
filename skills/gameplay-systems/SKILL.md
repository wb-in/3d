---
name: gameplay-systems
description: Gameplay design and implementation recipes — enemy AI, combat, health/stamina, progression, economy, loot, quests, level/wave design, difficulty balancing, procedural generation and genre playbooks. Use when designing or coding game mechanics.
---
# Gameplay systems

## Design principles
Clear goal → readable rules → meaningful choices → fair feedback → escalating challenge. First 60 seconds teach by doing (no text walls). Difficulty curve: teach → test → twist → boss/climax; rest beats after peaks. Risk/reward everywhere. Always give the player a short-term goal (≤30 s), mid-term (≤5 min), long-term (run/campaign).

## Enemy AI (pick the simplest that works)
- **FSM:** `idle → patrol → chase → attack → flee/stunned`; transitions on distance/LOS/health; cooldowns; telegraph attacks (0.3–0.6 s wind-up) so deaths feel fair.
- **Steering:** seek, arrive, separation (avoid clumping), obstacle avoidance via raycasts; add reaction delay + aim error so AI is beatable.
- **Pathfinding:** grid A* (binary heap) on a coarse nav grid; recompute every 0.3–0.5 s, not every frame; navmesh libs (`three-pathfinding`, `recast-navigation-js`) for complex 3D.
- **Director/waves:** budget points per wave, spawn off-screen on a ring, ramp count then variety; guarantee breathers; elite/boss every N waves.
- Perception: vision cone + hearing radius; alert state spreads to neighbors.

## Combat
Hit detection: swept sphere/box or raycast; i-frames after damage (0.4–1 s); damage = base × crit × (1−armor) with caps; stagger/knockback by weight; combo windows 0.4 s; stamina for dodge/sprint; ranged: projectile speed, lead aim for AI, hitscan vs projectile; weapons differ by *role* (burst/sustained/precision/area), not just numbers. Data-drive stats in JSON.

## Progression & economy
XP curve `xp(level)=round(base·level^1.5)`; stat growth sublinear; pick-1-of-3 upgrades (synergies > flat bonuses); currencies: soft (earned), rare (milestones); sinks ≥ sources; shops with 3–5 offers; crafting = gather → recipe → bench; inventory limited (creates decisions); autosave at checkpoints. Meta-progression for roguelikes (unlock new options, not raw power).

## Level/world design
Blockout first (grey boxes), playtest, then art. Landmarks every ~30 s of travel, sightlines toward goals, gated shortcuts that loop back, secrets for explorers, light/color to guide, safe → tension → fight → reward rhythm. Open worlds: hub + 3–5 points of interest per region, quest beacon/arrow, fast travel unlocks. Procedural: seeded RNG (`mulberry32`), rooms-and-corridors / BSP / wave-function-collapse / noise terrain; validate connectivity (flood fill) and ensure goal reachability.

## Survival/RPG toolkit
Hunger/thirst/health with slow drains; day-night cycle (sun angle, spawn tables by time); resource nodes (respawn timers); build/craft menu; quest log (id, objectives[], rewards[], state); dialogue as JSON graph; save/load of world flags + inventory.

## Balance loop
Log metrics (time-to-death, kills/min, gold/min) → compare to target → adjust ONE variable → replay. Provide difficulty presets (Chill/Normal/Hard) via global multipliers (enemy hp/dmg, drops).

## Seeds & determinism
Central `rng(seed)`; show seed on game-over; "daily seed" mode is cheap retention.
