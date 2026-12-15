---
name: procedural-assets
description: Generate game assets in code (models, textures, sprites, icons, sound effects, music) when downloads are blocked or no suitable asset exists. Zero-download fallback for any game.
---
# Procedural assets (no download needed)

**3D from primitives (looks good if styled):** merge simple geometry + flat `MeshStandardMaterial({flatShading:true})`, 4–6 muted palette colors, one warm directional light, hemisphere fill, soft shadows, fog. Group = prefab.
```js
function tree(){const g=new THREE.Group();
 const t=new THREE.Mesh(new THREE.CylinderGeometry(.15,.2,1.2,6),new THREE.MeshStandardMaterial({color:0x6b4a2f,flatShading:true})); t.position.y=.6;
 for(let i=0;i<3;i++){const c=new THREE.Mesh(new THREE.ConeGeometry(1-i*.22,1.1,7),new THREE.MeshStandardMaterial({color:0x2f7d4f,flatShading:true})); c.position.y=1.3+i*.7; g.add(c);}
 g.add(t); g.traverse(o=>o.castShadow=true); return g;}
```
Use `InstancedMesh` for 100s of copies. Randomize scale/rotation/tint per instance.

**Textures:** `CanvasTexture` (noise, gradients, checker), or SVG data-URIs. Set `texture.colorSpace=THREE.SRGBColorSpace`, `wrapS=wrapT=RepeatWrapping`.
**Sprites/UI:** inline SVG + CSS gradients/box-shadows; emoji only as placeholder. Icons: Lucide/Phosphor via npm (`lucide-static`) → SVG.
**Particles:** `THREE.Points` + soft round sprite from canvas; or CSS/canvas2D for 2D.
**Skybox:** gradient `scene.background` + fog, or large inverted sphere with canvas gradient shader.

**SFX with ZzFX (≈1 KB; get the function: `curl -fL https://raw.githubusercontent.com/KilledByAPixel/ZzFX/master/ZzFXMicro.min.js -o zzfx.js`)**
```js
zzfx(...[,,925,.04,.3,.6,1,.3,,6.27,-184,.09,.17]); // example sound; tune/design at https://killedbyapixel.github.io/ZzFX/
```
Or jsfxr presets (https://sfxr.me): pickup, laser, explosion, powerup, hit, jump, blip. Export → `.wav` → ffmpeg → `.ogg`.
**Music:** WebAudio step sequencer (pentatonic scale, 90–120 bpm, square/triangle osc + lowpass, 4-bar loop, 2 layers: bass+arp) — see `audio-design`.
**Fonts:** `@fontsource/*` npm package or Google Fonts link with `system-ui` fallback.

Always: put placeholders behind the same function signature (`makeTree()` ↔ `loadGLB('tree.glb')`) so real assets drop in later.
