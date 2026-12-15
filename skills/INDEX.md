# Skills index — load only what the task needs

| If the task involves… | Read |
|---|---|
| **Any game request (start here): director workflow, genres, tuning numbers, systems, AI, netcode, QA, release, live-ops** | `game-builder/SKILL.md` → its `references/` on demand (22 files) |
| Turning a vague idea into a plan / choosing scope & genre | `game-brief` |
| Project structure, game loop, state machine, save data, engine choice | `game-architecture` |
| 3D game in the browser (three.js, GLB, animations, camera, physics) | `three-js-3d` |
| 2D game (Phaser, sprites, tilemaps, pixel art) | `phaser-2d` |
| Menus, HUD, fonts, icons, layout, mobile/touch, accessibility | `game-ui-ux` |
| Making it feel good: shake, hit-stop, particles, tweens, camera | `game-feel-juice` |
| Enemy AI, combat, progression, economy, level design, genre recipes | `gameplay-systems` |
| Sound effects, music, WebAudio, mixing | `audio-design` |
| Finding/using assets already in this repo | `asset-vault` |
| Downloading new assets/sounds/fonts from the web with terminal (links + APIs) | `asset-harvesting` |
| No internet / no suitable asset → generate in code | `procedural-assets` |
| Testing, performance budgets, deploy (GitHub Pages / itch.io) | `qa-ship` |

Typical "make me a ___ game" = `game-brief` → `asset-vault` → `game-architecture` → (`three-js-3d`|`phaser-2d`) → `game-ui-ux` → `game-feel-juice` → `audio-design` → `qa-ship`.

Notes: `game-builder` is the master skill; the rest are repo-specific recipes. Its scripts: `python3 skills/game-builder/scripts/asset_search.py|asset_manifest.py`. Assets: vault first (`asset-vault`).
