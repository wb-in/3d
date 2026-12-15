---
name: game-architecture
description: Project structure, game loop, state machine, entity patterns, input, save data and performance rules for browser games. Use when starting or restructuring any game codebase.
---
# Game architecture (web)

**Stack default:** ES modules, no build step (importmap + CDN pinned) → works from any static host. Need npm libs/TypeScript/many files? Use Vite (`npm create vite@latest`). Pin versions; check `npm view <pkg> version`, use one ≥2 weeks old.
**Engine choice:** 3D → three.js (+cannon-es or Rapier for physics) · 2D → Phaser 3 · UI-heavy/idle → plain DOM/CSS · need editor/consoles → Godot (out of scope here).

## Folder (per game)
```
games/<name>/ index.html  main.js  ui.css  assets/  CREDITS.md  README.md
 (growing) src/ core/{loop,input,audio,save,events}.js  world/  entities/  ui/  data/*.json
```
Split into modules once main.js > ~400 lines. Data (stats, levels, loot, dialogue) in JSON, not code.

## Loop (fixed timestep, variable render)
`update(1/60)` accumulates (clamp dt ≤ 0.1), render once per frame, interpolate if needed. Pause = stop updating, keep rendering. Never use `setInterval` for gameplay.

## State machine
`BOOT → MENU → PLAYING ⇄ PAUSED → GAMEOVER/WIN → MENU`. One `setState()` that shows/hides screens, starts/stops music, resets run data. Escape toggles pause; blur/visibilitychange auto-pauses.

## Entities
Small objects with `update(dt)`; keep arrays per type; remove by swap-pop; pool bullets/particles/enemies (no `new` in hot loops). Simple composition > deep inheritance. Events bus (`on/emit`) decouples UI/audio from gameplay ("coin:collected" → HUD + sfx + particles).
```js
const bus = new EventTarget(); const emit=(t,d)=>bus.dispatchEvent(new CustomEvent(t,{detail:d})); const on=(t,f)=>bus.addEventListener(t,e=>f(e.detail));
```

## Input
Abstract actions (`move`, `jump`, `fire`, `pause`) over keyboard + pointer + touch + gamepad (`navigator.getGamepads()`). Rebindable if time. Prevent default on game keys; handle `keyup` after focus loss (clear keys on blur).

## Save/settings
`localStorage` try/catch, versioned key (`mygame:v1`), JSON; store: best score, settings (volume, quality, sensitivity), unlocks. In Claude artifacts localStorage may be unavailable → keep an in-memory fallback.

## Performance rules
Budget: ≤150 draw calls, ≤300k tris on screen, ≤8 MB initial download, 60 fps. Instancing, shared materials/geometries, texture ≤1024 (atlas), compress GLB (meshopt), shadow map 1024–2048 on one light, `renderer.setPixelRatio(min(dpr,2))`, dispose on level unload. Show a loading screen with progress (`LoadingManager`). Quality setting (low/med/high) toggles shadows, pixel ratio, particle count.

## Code quality
No globals soup; constants in `CFG`; tiny pure helpers (`clamp, lerp, damp, rand`); `damp(a,b,λ,dt)=lerp(a,b,1-exp(-λ·dt))` for frame-rate-independent smoothing. Fail soft: missing asset → placeholder + console.warn, never a blank screen.
