# Ship: QA, Automated Playtesting, Telemetry & Ethical Tuning

Prove the game works: deterministic tests, bot playtests, balance simulation, performance gates and privacy-respecting telemetry.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Testing, Telemetry & Balance
*Production · Use when: Throughout development, before every milestone, and whenever balance or reliability changes.*

**Core instruction:** Run the actual game and build, never claim unrun tests pass. Test normal, boundary, interruption, and exploit paths; use deterministic seeds for reproduction, record evidence, and keep telemetry optional, minimal, disclosed, and honest.

**Procedure**
1. Write acceptance tests from player promises and include boundary, interruption, and abuse cases.
2. Automate deterministic simulation tests, smoke builds, save migrations, and generated-content validation.
3. Playtest comprehension and feel separately; capture reproducible seeds, steps, device, version, and state.
4. If telemetry is used, disclose it, minimize and anonymize data, provide consent where required, and support offline play honestly.

**Deliverables**
- Risk-based test matrix
- Automated smoke suite
- Balance evidence and issue triage

**Quality gates**
- [ ] Critical paths have repeatable tests
- [ ] No fabricated test results
- [ ] Analytics are not required for core play

---

## QA, Auto-Playtesting & Performance

An AI cannot "see" feel, so **instrument and automate** everything that can be measured.

### Test pyramid for games
1. **Unit** (pure logic): damage formulas, loot tables, save migration, wave budgets
2. **Integration**: spawn level, simulate N seconds headlessly, assert invariants (no NaN, player alive/dead as expected)
3. **Bot playthrough**: simple AI (random + heuristics) plays 1000 runs; log win rate, deaths location, soft-locks
4. **Smoke**: launch each scene, no errors; Playwright for web; adb monkey for Android
5. **Human playtest**: 3–5 people, watch silently, note where they get confused

### Invariants to assert each frame in debug
No NaN positions · entities within world bounds · pools not exhausted · every level has a reachable exit · health ≥ 0 · no negative currency · save loads what save wrote.

### Soft-lock hunting
Flood-fill reachability from spawn to goal with ability flags · timeouts: if no progress for 120 s in bot → report · always provide a "restart level" option.

### Performance profiling
| Symptom | Likely cause | Fix |
|---|---|---|
| Stutter every few seconds | GC / allocations | Pooling, avoid per-frame new objects/strings |
| FPS drops with many enemies | O(n²) collision / AI | Spatial hash, staggered updates |
| High draw calls | Unbatched sprites | Atlases, same material, instancing |
| Memory growth | Leaked nodes/listeners | Free on scene exit; profile heap |
| Slow load | Huge textures/audio | Compress, stream music, lazy-load levels |
Targets: 60 FPS PC, 60/30 FPS mobile; frame time < 16.6 ms; log p95 frame time in debug overlay.

### Cheat/balance QA tools
Debug console: give_item, set_level, spawn_enemy, god, time_scale 5 (fast-forward to test long runs).

### Release checklist
- [ ] Clean install test on each target; first-launch experience < 60 s to gameplay
- [ ] No debug UI/keys; version label; logs on
- [ ] Settings persist; volume at sane default (50–70%)
- [ ] Pause works everywhere; back/Esc consistent
- [ ] Crash handling & report (Sentry, Godot crash logs)
- [ ] CREDITS, LICENSES, privacy policy (if online/ads/analytics)
- [ ] Store page assets ready; screenshots from final build
- [ ] Tag release in git; archive build + symbols

### Post-launch
Collect crash and retention data; patch top 3 issues in week 1; communicate via changelog; add content updates around the loops that retain best.

---

## QA & Automated Playtesting
*Production · Turn bugs and balance guesses into reproducible evidence.*

Combines unit tests, soak tests, bots, input fuzzing and structured human playtests.

**Procedure**
1. Test core formulas and state transitions headlessly with boundary cases and seeded randomness.
2. Record inputs plus seed for reproducible gameplay replays; avoid relying on video alone.
3. Run bots or fuzz inputs through long sessions to detect stalls, leaks, invalid states and impossible content.
4. During human tests, observe behavior before asking opinions and log task, expected result, actual result and reproduction steps.

**Outputs**
- Risk-based test plan
- Deterministic replays
- Soak and fuzz tests
- Playtest script

**Checks**
- [ ] A reported procedural or physics bug includes a reproducible seed or replay.
- [ ] The game survives repeated scene reload, suspend and controller disconnect.
- [ ] Tests verify behavior, not implementation details that discourage refactoring.

**Useful tools / techniques:** PlayMode tests, Property testing, Input replays, Crash reporting

---

## Telemetry & Ethical Live Tuning
*Production · Measure decisions, not just clicks.*

Defines privacy-conscious gameplay events and funnels that answer specific design questions.

**Procedure**
1. Start with design questions, then emit the minimum events needed; avoid collecting raw personal or sensitive data.
2. Include anonymous session, content version, difficulty and outcome fields needed to interpret results.
3. Validate event ordering and deduplication offline and across reconnects before trusting funnels.
4. Set experiment sample and guardrail rules in advance; never optimize retention at the expense of disclosed player harm.

**Outputs**
- Event taxonomy
- Design question dashboard
- Consent and retention policy
- Experiment guardrails

**Checks**
- [ ] Analytics disabled does not affect gameplay or saves.
- [ ] Every collected field has a documented purpose and retention period.
- [ ] A metric change is not treated as causation without an appropriate comparison.

**Useful tools / techniques:** Privacy-first analytics, Funnels, Cohort analysis
