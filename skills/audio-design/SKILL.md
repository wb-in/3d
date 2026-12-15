---
name: audio-design
description: Game audio — WebAudio/Howler setup, sound-effect sets, music loops, spatial audio, mixing/volume, autoplay unlock, and where to get sounds. Use for any game with sound.
---
# Audio design

**Minimum pro set (12 sounds):** ui_click, ui_hover, ui_back, pickup, hit, hurt, jump/land, footstep (3 variants), shoot/swing, enemy_death, win stinger, lose stinger + ambient loop + 1–2 music loops (menu, gameplay).
Sources & download recipes: `asset-harvesting`. No internet: ZzFX / jsfxr in `procedural-assets`. Search vault first: `assetkit search audio --type audio`.

## Setup (Howler, simplest)
```html
<script src="https://cdn.jsdelivr.net/npm/howler@2.2.4/dist/howler.min.js"></script>
```
```js
const sfx={coin:new Howl({src:['assets/sfx_coin.ogg','assets/sfx_coin.mp3'],volume:.6}) /*…*/};
const music=new Howl({src:['assets/music_loop.ogg'],loop:true,volume:.35});
const play=(n,{rate=1,jitter=.08}={})=>{const id=sfx[n].play(); sfx[n].rate(rate*(1+(Math.random()-.5)*jitter*2),id);};
```
Browsers block audio until a gesture: start music on the first "Play" click; resume `Howler.ctx` if suspended.

## Mixing rules
Buses: master → music (−12 dB ≈ .25–.4), sfx (.6–1), ui (.5), ambient (.3). Duck music −6 dB during big stingers. Loudness: normalize SFX to ≈ −16 LUFS, peaks < −1.5 dB. Vary repeated sounds (pitch ±8%, 3–4 variants). Cooldown identical sounds (≥50 ms) to avoid phasing. Settings sliders map to buses and persist. Mute on tab hidden. 
Spatial (3D): Howler `pos()` / WebAudio `PannerNode` (`distanceModel:'inverse'`, `refDistance:2`, `maxDistance:40`), update listener from camera each frame; 2D: stereo pan by x.
Music: seamless loops (no silence at ends — trim/crossfade), layered stems (calm + combat layers faded by intensity), stingers on events. Format: ogg (q4) primary + mp3 fallback; sfx < 100 KB each; music < 2 MB each.

## Procedural music loop (no assets)
```js
const ctx=new AudioContext(),scale=[0,3,5,7,10,12],base=110;let step=0;
setInterval(()=>{const o=ctx.createOscillator(),g=ctx.createGain();o.type='triangle';o.frequency.value=base*2**(scale[(Math.random()*6|0)]/12)*(step%8?1:.5);
g.gain.setValueAtTime(.08,ctx.currentTime);g.gain.exponentialRampToValueAtTime(.0001,ctx.currentTime+.4);o.connect(g).connect(ctx.destination);o.start();o.stop(ctx.currentTime+.4);step++;},250);
```
(Use `ctx.currentTime` scheduling for tight timing in production.)
