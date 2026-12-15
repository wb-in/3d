# Design: Core Loop & Game Feel (Juice)

Make the primary verb responsive, readable and satisfying before adding content volume.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Core Loop & Game Feel
*Gameplay · Use when: The first playable feels flat, controls lag, or the game lacks a repeatable decision loop.*

**Core instruction:** Implement the primary verb first with real input, state, collision, feedback, and recovery. Expose tuning values, avoid unresponsive animation locks, and prove the loop before producing large amounts of content.

**Procedure**
1. Write the loop as observe → decide → act → feedback → new situation, with timings for each beat.
2. Prototype the primary verb with final-like input buffering, acceleration, cooldowns, and failure recovery.
3. Layer anticipation, impact, and recovery through motion, sound, camera, UI, and controller or haptic feedback.
4. Tune with side-by-side presets and keep only effects that improve comprehension or satisfaction.

**Deliverables**
- Timed core-loop diagram
- Tunable movement/action parameters
- Feedback matrix

**Quality gates**
- [ ] Input response is immediate
- [ ] Every action has readable feedback
- [ ] The loop is engaging with placeholder visuals

---

## Core Loop & Systems Design
*Design · Build a repeatable loop with real decisions and feedback.*

Specifies inputs, actions, resources, consequences and rewards as an implementable state machine.

**Procedure**
1. Write the smallest 30–90 second loop as verbs with explicit entry and exit conditions.
2. Track every resource source, sink, cap and failure state; eliminate resources with no decision attached.
3. Define at least two viable choices per loop and explain when each is preferable.
4. Specify visual, audio and haptic feedback for action accepted, rejected, successful and interrupted.

**Outputs**
- Core and meta loops
- Resource flow diagram
- System state rules
- Feedback specification

**Checks**
- [ ] The loop works before meta-progression is added.
- [ ] No resource has an infinite source without a meaningful sink.
- [ ] The player can predict the result of an action from available feedback.

**Useful tools / techniques:** State machines, Machinations-style diagrams, Event tables

---

## Combat & Game Feel
*Design · Make every input immediate, readable and satisfying.*

Tunes movement, attacks, collision, camera, hit reactions and timing as a coherent feel system.

**Procedure**
1. Implement input buffering, coyote time where relevant, acceleration curves and predictable cancellation windows.
2. Separate anticipation, active impact and recovery; expose timings as editable data rather than constants in logic.
3. Layer hit flash, sound, particles, recoil, shake and brief hit-stop with strict intensity caps and accessibility toggles.
4. Test at low and high frame rates and with worst-case legal input, including simultaneous opposite directions.

**Outputs**
- Input buffer rules
- Movement tuning sheet
- Hit-stop and camera rules
- Combat frame data

**Checks**
- [ ] Input-to-visible-response is ideally under 100 ms on target hardware.
- [ ] Damage source and direction are readable without camera shake.
- [ ] No effect obscures the next required player action.

**Useful tools / techniques:** Frame debugger, Input overlay, Animation events

---

## Game Feel & Juice

Every player action needs **input response < 50 ms**, and **3 channels of feedback**: visual, audio, motion.

### Universal juice checklist
| Moment | Do this |
|---|---|
| Button press / action | Squash & stretch 1.0→1.2→1.0 over 0.12 s, sound with ±5% pitch randomization |
| Hit enemy | White flash 2 frames, hit-stop 40–80 ms, knockback, damage number, hit spark particle |
| Enemy dies | Burst particles (8–20), small screen shake, coin/XP pop with magnet pull, death SFX |
| Player hurt | Red vignette flash, camera shake (strength 6, 0.2 s), brief i-frames with blink, low-health heartbeat |
| Pickup | Scale-pop 0→1.3→1 with ease-out-back, rising pitch for chains |
| UI | Buttons scale on hover/press, panels slide+fade 0.2 s, numbers count up |
| Jump | Dust on takeoff and land, squash on land, coyote time + jump buffer |
| Level start/end | Fade/iris transition, "READY / GO", result screen tallying score |

### Movement feel constants (starting values, 60 FPS, pixel units)
~~~
Platformer: gravity 1800, jump velocity -620, max run 260, accel 1800, decel 2400
            coyote 0.1 s, jump buffer 0.12 s, variable jump (cut velocity x0.5 on release)
Top-down:   max speed 220, accel 1600, friction 1400, dash 600 for 0.12 s, cooldown 0.8 s
Camera:     lerp 0.1, look-ahead 40px toward movement, shake trauma^2 decay 1.5/s
~~~

### Screen shake (trauma model)
~~~
trauma = min(1, trauma + amount)
shake  = trauma * trauma
offset = maxOffset * shake * noise(time)
trauma -= decay * dt
~~~

### Easing cheat-sheet
Pop-ins: easeOutBack · Slide-ins: easeOutCubic · Damped wobble: easeOutElastic · Never use linear for UI.

### Audio juice
- 3–5 variations per frequent SFX; randomize pitch 0.9–1.1
- Layer: impact (low) + click (high) + tail (reverb) for big hits
- Duck music −6 dB during big moments, stingers for win/lose
- Limit simultaneous voices (8 per SFX group) to avoid mush

### Particle recipes
- Hit spark: 6 particles, 0.15 s life, additive, white→yellow, speed 200
- Dust: 4 particles, 0.4 s, grey, alpha 0.6→0, slight upward drift
- Explosion: flash sprite + 16 sparks + smoke 8 puffs + shockwave ring + shake

### Rule
If a feature "doesn't feel good", add feedback before adding content.
