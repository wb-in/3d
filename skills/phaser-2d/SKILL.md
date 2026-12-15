---
name: phaser-2d
description: Build 2D browser games with Phaser 3 — scenes, sprites/atlases, tilemaps, arcade physics, input, camera, audio, pixel-perfect and mobile scaling. Use for any 2D game.
---
# Phaser 2D

```html
<script src="https://cdn.jsdelivr.net/npm/phaser@3.80.1/dist/phaser.min.js"></script>
```
```js
new Phaser.Game({type:Phaser.AUTO, parent:'game', backgroundColor:'#0b1020',
  scale:{mode:Phaser.Scale.FIT, autoCenter:Phaser.Scale.CENTER_BOTH, width:1280, height:720},
  physics:{default:'arcade', arcade:{gravity:{y:900}, debug:false}},
  pixelArt:false, scene:[Boot, Menu, Play, UI]});   // pixel art: pixelArt:true + integer zoom
```
## Structure
`Boot` (preload all assets, progress bar) → `Menu` → `Play` (+ parallel `UI` scene for HUD via `scene.launch('UI')`) → `GameOver`. Share data through `this.registry` or an event emitter, not globals.

## Assets
Use texture atlases (TexturePacker or free `free-tex-packer`) not 200 loose PNGs; spritesheets for animation: `this.anims.create({key:'run',frames:this.anims.generateFrameNumbers('hero',{start:0,end:7}),frameRate:12,repeat:-1})`. Tilemaps: Tiled (`.tmj`) → `this.make.tilemap`, collision from layer property. Audio: ogg+mp3 fallback, `this.sound.play('coin',{volume:.6})`, unlock on first input.

## Feel
Platformer: coyote time (100 ms), jump buffer (100 ms), variable jump height (cut velocity on release), acceleration/friction not instant velocity. Camera: `cameras.main.startFollow(p,true,.1,.1)`, deadzone, `setBounds`, shake/flash/fade for impact. Tween everything (`this.tweens.add`). Particles: `this.add.particles(x,y,'spark',{speed:{min:60,max:200},lifespan:400,scale:{start:1,end:0},emitting:false}).explode(12)`.

## Gotchas
Fixed internal resolution + FIT scaling for any screen; touch controls = on-screen zones (`this.input.addPointer(2)`); disable context menu; pool bullets with `physics.add.group({maxSize, runChildUpdate})`; destroy listeners on scene shutdown; keep UI crisp with a separate high-res DOM overlay when text-heavy (use `ui.css` from the starter).
