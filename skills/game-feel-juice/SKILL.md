---
name: game-feel-juice
description: Game feel and visual polish — screen shake, hit-stop, easing/tweens, particles, camera work, trails, squash/stretch, feedback timing. Use to make any game feel professional.
---
# Game feel ("juice")

Every player action needs **layered feedback within 100 ms**: visual + audio + motion (+ haptics: `navigator.vibrate(15)` on mobile).

| Event | Recipe |
|---|---|
| Hit/damage | 50–80 ms hit-stop (freeze or `timeScale=.05`), white flash material, knockback, shake .2–.4, particles burst, hit sfx (pitch ±10%), floating damage number |
| Pickup | scale pop 1→1.3→1, sparkle burst, rising pitch sfx per chain, magnet to player, HUD counter bounce |
| Jump/land | squash & stretch (y .8/x 1.2 on land), dust puff, soft thud scaled by fall speed |
| Shoot | muzzle flash (1–2 frames), recoil kick, shell eject, camera micro-shake, tracer |
| Death | slow-mo 0.3× for .5 s, desaturate, zoom in, big burst, stinger |
| Win/level-up | confetti, banner slide-in, fanfare, score count-up |

## Tools
```js
const clamp=(x,a,b)=>Math.min(b,Math.max(a,x)), lerp=(a,b,t)=>a+(b-a)*t;
const damp=(a,b,l,dt)=>lerp(a,b,1-Math.exp(-l*dt));                  // smooth follow
const easeOutBack=t=>{const c=1.70158;return 1+(c+1)*Math.pow(t-1,3)+c*Math.pow(t-1,2)};
const easeOutCubic=t=>1-Math.pow(1-t,3);
// trauma-based shake: shake = trauma^2, trauma decays ~1.5/s
let trauma=0; const addTrauma=a=>trauma=Math.min(1,trauma+a);
function shake(cam,dt){trauma=Math.max(0,trauma-1.5*dt);const s=trauma*trauma;cam.position.x+=(Math.random()-.5)*s*.5;cam.position.y+=(Math.random()-.5)*s*.5;}
```
Tween library if needed: GSAP (`gsap@3.12.5`) or tiny custom tween list. Particles: pooled sprites with velocity, gravity, life, scale/alpha over life; additive blending for sparks/fire; 20–60 per burst max.

## 3D specifics
Emissive + bloom for pickups; soft contact shadows; fresnel/outline shader for interactables; animated water via scrolling normal map; wind sway on foliage via vertex shader/rotation sin; FOV kick on sprint; camera lag; depth-of-field only on menus; speed lines on dash.

## Rules
Juice must never reduce readability or cause motion sickness: shake/flash intensity setting (0–100%), cap simultaneous effects, keep the player silhouette clear. Tune by feel: change one number at a time (speed, accel, jump, gravity, cooldown) and playtest.
