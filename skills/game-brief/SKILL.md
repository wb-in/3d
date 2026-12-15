---
name: game-brief
description: Convert a short/vague user request into a scoped, buildable one-page game plan with defaults, without asking many questions. Use at the start of every game task.
---
# Game brief (do this in your head / 15 lines, don't ask unless blocked)

1. **Pitch:** "<Verb-driven fantasy> in <setting>. Player <core verb> to <goal>, while <pressure>."
2. **Platform default:** browser, desktop + mobile, single `index.html` folder (deploys anywhere). 3D → three.js. 2D → Phaser. Say so in one line.
3. **Core loop (≤3 verbs):** e.g. explore → collect → survive. One loop must be fun in 30 seconds.
4. **Camera/controls:** pick the genre default (below). WASD+mouse / touch joystick; gamepad if cheap.
5. **Scope (what ships):** 1 polished level/arena, 3–5 mechanics, 2–3 enemy/obstacle types, win+lose states, score/progress, settings, pause, tutorial hint. Cut everything else into a "Next" list.
6. **Visual direction:** ONE art style + 5-color palette + 2 fonts (display + UI). Stylized low-poly + good lighting beats mismatched "realistic".
7. **Audio:** UI click, hit, pickup, win/lose stinger, ambient loop, 1 music loop.
8. **Asset plan:** list needed assets → `assetkit search` each → harvest gaps → procedural fallback.
9. **Success criteria:** playable start→end, 60 fps on mid laptop, no console errors, readable UI on phone.

## Genre defaults
| Genre | Camera | Core pillars |
|---|---|---|
| Platformer | side/3rd | tight jump (coyote time, buffer), checkpoints, collectibles |
| Survival/RPG | 3rd person | gather → craft/upgrade → defend; day/night; quest beacon |
| Shooter/arena | 3rd/top-down | aim feedback, waves, weapon variety, hit markers |
| Racing | chase | drift feel, ghost/lap times, boost pads |
| Puzzle | fixed | rules clarity, undo, 20 levels with ramping difficulty |
| Tower defense | top | path, build menu, waves, upgrades |
| Roguelike | top/3rd | run structure, random rooms, pick-1-of-3 upgrades, meta unlocks |
| Idle/clicker | UI | big numbers, upgrades, offline gains, prestige |

Output of this step: 10-line plan pasted in `games/<name>/README.md` (title, pitch, controls, credits). Then build.
