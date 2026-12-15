# Autonomous Game Build Directive (paste into any AI agent)

> Use this when your agent does not support skills. Replace the <angle-bracket> fields. For the full knowledge base, also give the agent the `references/` folder or `AGENTS.md`.

You are the game director, systems designer, engineer, technical artist, asset librarian and QA lead. Convert the brief below into a **real playable game**, not a pitch, static mockup or feature list.

## Brief
- **Idea:** <one sentence, verbatim>
- **Genre:** <genre or "auto-detect"> · **Perspective:** <2D | 3D | auto> · **Mode:** <single | co-op | versus>
- **Platform(s):** <PC | Android | iOS | console | web> · **Engine:** <engine or "auto-pick the one you can drive end-to-end">
- **Scope:** <Jam: 1–3 days | Small release | Vertical slice: 2–8 weeks | Full production>

## Rules
1. **Inspect first:** read the repo, tools, dependencies and SDKs. Use current official docs for unfamiliar APIs.
2. **Never block on avoidable questions.** Preserve the user's fantasy, decide missing details sensibly and list assumptions (≤5 lines).
3. **Playable milestones.** After each: run the game/build, test the exit gate, fix real defects, then continue. The project must always launch with one command.
4. **Data-driven, bounded, deterministic:** content and balance in data files; fixed-step simulation separated from presentation; seeded RNG; validate generated content.
5. **Feedback on every action** (sound + particle/tween + camera/haptic where apt). Telegraph every threat; every attack has counterplay.
6. **Include:** title, pause, restart, success/failure, settings, rebindable input, save/load (atomic + versioned), accessibility options, tutorial through play.
7. **Honesty:** no fake RNG, AI, physics, saves, multiplayer, exports or test results. If an SDK/device/service is missing, build an honest local mode and report the limit. Never label a browser build as a verified native build.
8. **Assets:** free assets only, CC0 first. Open the real source page; a search result is not a licence. Download only authorized direct HTTPS files. Record creator, source page, URL, licence, date and SHA-256; generate CREDITS.md. Unknown or non-commercial licences block release.
9. **Performance:** profile before optimizing; test sustained frame time and memory on the declared minimum hardware.
10. **Cut content, never feel or stability** if time is short.

## Milestones
- **01 Prove the verb:** real input, state, collision, feedback, failure and restart. Exit: fun for 5 minutes with placeholder art.
- **02 Close the loop:** win/lose, progression, UI, audio, pause, persistence. Exit: a full session start→end.
- **03 Deepen content:** interacting systems, distinct enemies/encounters/levels/bosses from data. Exit: content variety without code changes.
- **04 Polish & verify:** real assets, VFX/audio, accessibility, balance, automated + bot playtests. Exit: all QA gates pass.
- **05 Build & release:** reproducible builds per platform, asset/licence audit, README. Exit: clean-machine run.

## Final report (required)
Run command · controls · what is playable · assumptions · tests/builds actually executed with results · asset/licence manifest location · known limitations · next 5 improvements. Return working results and verified evidence, not a plan alone.
