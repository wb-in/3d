---
name: game-ui-ux
description: Professional game UI/UX — design tokens, typography, menus, HUD, settings, pause, game over, responsive/touch layouts, accessibility, animation. Use whenever a game has any interface.
---
# Game UI/UX (pro level)

Use `templates/web-3d-starter/ui.css` (tokens, buttons, panels, bars, screens). Build UI in **DOM/CSS over the canvas** (crisp text, easy a11y, responsive), not drawn in-canvas, unless pixel-art style demands it.

## Design system (decide once, reuse)
- **Palette:** 1 background, 1 surface (glass: `rgba` + `backdrop-filter:blur`), 1 accent (CTA), 1 secondary, danger/ok. Contrast ≥ 4.5:1 text. Match the game's art style (fantasy = warm gold/parchment; sci-fi = cyan/dark; cartoon = saturated + thick outlines).
- **Type:** display font (titles, numbers) + readable UI font; 2 fonts max; sizes via `clamp()`; tabular numbers (`font-variant-numeric:tabular-nums`) for score/timers. Good pairs: Rajdhani/Inter (sci-fi), Cinzel/Lora (fantasy), Fredoka/Nunito (casual), Press Start 2P (pixel, titles only), Orbitron/Exo 2. Source: Google Fonts / `@fontsource`.
- **Spacing/radius/shadow scale:** 4-pt grid; radius 10–16; layered shadows; 1 px inner border `rgba(255,255,255,.12)`.
- **Icons:** one set (Lucide/Phosphor/game-icons.net). Never mix styles or use emoji in final UI.
- **Motion:** 120–250 ms ease-out for hover/press, 300–500 ms for screen transitions, spring/overshoot for rewards; respect `prefers-reduced-motion`.

## Screens checklist (all of them, consistent)
1. **Loading** (logo, progress bar, tip) 2. **Title/Main menu** (Play, Continue, Settings, Credits; animated 3D/2D backdrop, music) 3. **Settings** (master/music/sfx volume, graphics quality, sensitivity, invert Y, controls help, fullscreen; persist) 4. **HUD** 5. **Pause** (Resume, Restart, Settings, Quit) 6. **Game over / Victory** (stats, best score, Retry focused by default, share) 7. **Tutorial hints** (contextual prompts, "Press E", fade after first success) 8. **Credits** (licenses from `CREDITS.md`).

## HUD rules
Minimal & readable at a glance; corners for persistent info (health bottom-left, ammo bottom-right, objective top-left/center, minimap top-right); center clear. Animate value changes (bar lag/ghost bar, number pop, red flash on damage). Damage vignette, low-health pulse, pickup toasts, objective banner, interaction prompt near target with key glyph. Crosshair reacts (spread/hit marker). Safe-area padding: `env(safe-area-inset-*)`.

## Interaction & input
Every button: hover, active (scale .97), focus-visible ring, disabled, sound. Keyboard/gamepad navigation in menus (arrow/Tab/Enter, `aria` roles). Click targets ≥ 44 px. Touch: left virtual joystick, right action buttons, 48–64 px, semi-transparent, thumb zones, no UI under thumbs, `touch-action:none` on canvas, `user-select:none`. Detect `matchMedia('(pointer:coarse)')`. Fullscreen + orientation hints on mobile. Never rely on hover.

## Accessibility
Colorblind-safe (shape + color), subtitles/captions for key audio, text scale option, reduced motion/screen-shake toggle, remappable keys if feasible, no flashing > 3 Hz.

## Polish checklist
Consistent alignment, same corner radius everywhere, no raw browser default buttons/scrollbars, no layout shift when numbers change, disabled text selection in game UI, favicon + title, 404-safe fonts (fallback stack), screenshots at 360×640, 1366×768, 1920×1080 all look intentional.
