# UX: HUD, Controls, Camera, Accessibility, Onboarding & Mobile Touch

Readable interfaces, rebindable cross-platform input, accessible options, teaching through play, and touch-first design.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## UX, HUD & Accessibility
*Experience · Use when: Every game, from the first HUD through final settings, tutorials, menus, and localization.*

**Core instruction:** Build semantic, responsive UI with persistent settings and full input navigation. Never encode critical information by color alone; add captions, scalable type, reduced motion, remapping where appropriate, and safe-area support.

**Procedure**
1. Prioritize HUD information by decision urgency and remove elements that do not change player action.
2. Support keyboard, mouse, controller, and touch where targeted with complete focus and back navigation.
3. Provide remapping, subtitles, scalable text, contrast-safe cues, reduced motion, and independent volume controls.
4. Test small screens, ultrawide, safe areas, long localized strings, color blindness, and one-handed use where relevant.

**Deliverables**
- Information hierarchy
- Input-complete UI flows
- Accessibility settings matrix

**Quality gates**
- [ ] No color-only critical cue
- [ ] All flows work without a mouse
- [ ] Text survives 200% scale and expansion

---

## Input, Camera & Platform Controls
*Experience · Use when: Any real-time game, port, camera-heavy experience, or project supporting more than one input device.*

**Core instruction:** Route every device through semantic actions. Implement dead zones, remapping, buffering, safe focus loss, device switching, and camera comfort controls; test touch cancel and controller disconnect during live play.

**Procedure**
1. Create semantic actions independent of physical buttons and detect active device without UI flicker.
2. Handle buffering, coyote time, dead zones, sensitivity, inversion, rebinding, and simultaneous inputs.
3. Design camera framing, occlusion, recentering, shake limits, and motion-comfort settings for the main verb.
4. Test device disconnects, focus loss, touch cancellation, multiple gamepads, and conflicting bindings.

**Deliverables**
- Action and binding map
- Camera specification
- Device lifecycle tests

**Quality gates**
- [ ] Input prompts match active device
- [ ] No motion is mandatory
- [ ] Disconnect and focus loss recover safely

---

## Onboarding & Adaptive Difficulty
*Experience · Use when: New players drop off, tutorials become text walls, or one difficulty curve must serve varied skill levels.*

**Core instruction:** Teach mechanics in playable steps with immediate safe practice. Add independent assist settings and explicit difficulty descriptions; never silently manipulate outcomes or block experienced players from skipping instruction.

**Procedure**
1. Identify the minimum knowledge needed for the first meaningful choice and teach it in a safe playable context.
2. Introduce one concept, require its use, combine it with a known concept, then test mastery.
3. Offer assist levers such as timing windows, damage, navigation, and game speed independently.
4. Use repeated failure to offer help, never silently change rules or shame the player.

**Deliverables**
- Concept teaching sequence
- Difficulty and assist matrix
- First-session test script

**Quality gates**
- [ ] Learning happens through action
- [ ] Instructions are replayable
- [ ] Assists are transparent and reversible

---

## Mobile, Touch & Lifecycle
*Technology · Use when: Android, iOS, handheld-browser, or any touch-first port.*

**Core instruction:** Implement real touch gestures and mobile lifecycle handling, not just smaller desktop UI. Respect safe areas, target 44–48 dp controls, save on suspension, restore interruptions, and profile sustained performance and thermals on representative devices.

**Procedure**
1. Lay out primary controls inside comfortable thumb zones with at least 44–48 dp targets and safe-area padding.
2. Handle multi-touch, drag cancellation, gesture conflicts, orientation, and accidental system gestures.
3. Pause and persist on backgrounding; restore after calls, audio interruption, process death, and focus changes.
4. Profile thermal throttling, battery, memory, network changes, download size, and low-end GPU behavior.

**Deliverables**
- Touch ergonomics map
- Lifecycle state handler
- Device and thermal test matrix

**Quality gates**
- [ ] No hover-dependent action
- [ ] Backgrounding cannot lose progress
- [ ] Sustained play meets thermal budget

---

## UI/UX & Cross-Platform Controls

### Input abstraction (mandatory)
Never read raw keys in gameplay code. Define **actions** and map devices to them.
~~~
Actions: move_x, move_y, aim_x, aim_y, primary, secondary, dash, interact, pause, confirm, back
Keyboard/Mouse: WASD/arrows, mouse aim, LMB, RMB, Space, E, Esc
Gamepad:        left stick, right stick, RT, LT, A/X, X/Square, Start
Touch:          virtual joystick (left), buttons or auto-aim (right)
~~~
Support rebinding (PC) and auto-detect the last-used device to swap on-screen prompts.

### Touch controls
- Floating joystick: appears where thumb lands (left half of screen)
- Buttons ≥ 48 dp (≈ 9 mm), spaced ≥ 16 dp; place in thumb arcs
- **Auto-aim / auto-fire** options for shooters; one-thumb mode for casual games
- Honour **safe area** (notches), support landscape + portrait if possible
- Haptics on hit (short 20–40 ms pulses), toggle in settings

### Screens every game needs
Title · Mode/level select · HUD · Pause · Settings (music, SFX, vibration, language, controls, graphics) · Game Over/Result · Credits · (Shop/Upgrades if meta).

### HUD rules
- Max 5 persistent elements; health top-left, objective top-center, resources top-right, abilities bottom
- Use icons + color + shape (not color alone)
- Scale with resolution: design at 1920×1080 (PC) and 1080×1920 or 2400×1080 (mobile), use anchors/containers

### Menus
- Every screen: default focus for gamepad, Back always works, max 2 clicks to retry
- Instant restart (< 1 s) after death: the #1 retention feature of action games

### Accessibility
- Remappable controls, hold-to-toggle options, text size slider
- Colorblind palettes (avoid red/green only cues), screen-shake & flash intensity sliders
- Subtitles on, high contrast mode, pausable cutscenes

### Typography
One display font + one readable UI font (open-licensed: Google Fonts, Kenney Fonts). Min 18 px body on mobile at 1080p.

### Localization
All strings from a table (CSV/JSON); no string literals in UI code. Start with EN, structure for more.

---

## Mobile Controls & UX
*Experience · Design for thumbs, interruptions and real devices.*

Adapts interaction, layout, power use and lifecycle behavior to touch-first portable play.

**Procedure**
1. Place frequent actions within comfortable thumb zones and make touch targets at least 44–48 logical pixels.
2. Support drag slop, multi-touch, pointer cancellation and controls repositioning where action demands it.
3. Handle calls, backgrounding, audio focus, rotation and process death without losing committed progress.
4. Test low-end physical devices for thermals, memory, notches, gesture bars and varying aspect ratios.

**Outputs**
- Touch control map
- Safe-area layouts
- Lifecycle handling
- Device test matrix

**Checks**
- [ ] The full critical path is playable one-handed where promised.
- [ ] No required control conflicts with OS edge gestures.
- [ ] Background/resume never duplicates rewards or advances combat unfairly.

**Useful tools / techniques:** Adaptive UI, Device farm, Haptics, Thermal profiler

---

## UI/UX & Accessibility
*Experience · Make information and interaction work for more players.*

Builds scalable interface hierarchy, input parity and accessibility into the foundation.

**Procedure**
1. Prioritize information by urgency and frequency; remove persistent UI that does not support the current decision.
2. Support keyboard, pointer, touch and gamepad navigation with visible focus and no keyboard traps.
3. Offer remapping, subtitles, scalable text, contrast-safe cues, reduced motion and independent volume channels.
4. Teach one concept at a time through safe action, then let experienced players skip or accelerate instruction.

**Outputs**
- HUD information hierarchy
- Input parity map
- Accessibility settings
- Onboarding flow

**Checks**
- [ ] Color is never the only carrier of critical information.
- [ ] 200% text scaling does not hide required actions.
- [ ] All menus and gameplay-critical actions work with every promised input method.

**Useful tools / techniques:** WCAG contrast checks, UI focus graph, Screen reader audits
