---
name: three-js-3d
description: Build 3D browser games with three.js — setup, GLB loading, animation mixing, third-person/top-down cameras, lighting, physics, instancing and optimization. Use for any 3D game.
---
# three.js 3D games

Start from `templates/web-3d-starter/` (importmap, loop, state machine, HUD, third-person controller, GLB+animation loader with placeholder fallback).
```html
<script type="importmap">{"imports":{"three":"https://cdn.jsdelivr.net/npm/three@0.170.0/build/three.module.js","three/addons/":"https://cdn.jsdelivr.net/npm/three@0.170.0/examples/jsm/"}}</script>
```

## Look (what makes it "pro")
- `renderer.toneMapping = THREE.ACESFilmicToneMapping; toneMappingExposure ≈ 1`; sRGB output (default). 
- Lighting: HemisphereLight (sky/ground) + 1 DirectionalLight (shadows, warm) + optional rim; fog matching sky; gradient/HDRI background. HDRI: `RGBELoader` → `PMREMGenerator` → `scene.environment` (huge realism boost for PBR).
- Post (optional, cost!): `EffectComposer` + `UnrealBloomPass` (strength .3–.6) + vignette; gate behind quality setting.
- Shadows: `sun.shadow.mapSize=2048`, tight ortho frustum following the player; `shadow.bias=-0.0005`.
- One palette, consistent scale (1 unit = 1 m; humanoid ≈ 1.8).

## Loading
```js
import {GLTFLoader} from 'three/addons/loaders/GLTFLoader.js';
import {DRACOLoader} from 'three/addons/loaders/DRACOLoader.js';   // only if Draco-compressed
import {MeshoptDecoder} from 'three/addons/libs/meshopt_decoder.module.js'; // meshopt-compressed
const loader=new GLTFLoader(manager).setMeshoptDecoder(MeshoptDecoder);
const gltf=await loader.loadAsync('assets/tree_pine.glb');   // gltf.scene, gltf.animations
```
Use `THREE.LoadingManager` for a progress bar. Clone skinned models with `SkeletonUtils.clone(gltf.scene)` (addons/utils/SkeletonUtils.js). Many copies of static meshes → `InstancedMesh`.

## Animation
```js
const mixer=new THREE.AnimationMixer(model); const act=n=>mixer.clipAction(THREE.AnimationClip.findByName(clips,n));
function fadeTo(next,t=.2){ if(cur===next)return; next.reset().fadeIn(t).play(); cur?.fadeOut(t); cur=next; }
mixer.update(dt)   // every frame
```
Locomotion: blend idle/walk/run by speed; one-shots (attack/hit/jump): `action.setLoop(THREE.LoopOnce); action.clampWhenFinished=true`, return to locomotion on `mixer.addEventListener('finished')`.
**Reusing animations from another file** (e.g. vault `Universal_Animation_Library_Standard` GLB on `Universal_Base_Characters_Standard` character): bones share names → `mixer.clipAction(clipFromOtherFile)` on the character works when skeletons match; if not, `SkeletonUtils.retargetClip(target, source, clip, opts)`. Log `clip.name`s and pick by substring ("idle","run","jump"). Root-motion `_RM` variants: don't also move the object in code.

## Cameras
- Third person: pivot at player+1.6 y, yaw/pitch from pointer drag/stick, distance 4–7, `damp` follow, raycast from pivot to camera to avoid wall clipping, FOV 55–70 (+5 when sprinting).
- Top-down/ARPG: fixed pitch 50–60°, follow with `damp`, mouse raycast to ground plane for aim.
- Side-scroller: orthographic or perspective with depth parallax.
- Pointer lock (FPS): `canvas.requestPointerLock()`, handle `pointerlockchange` → pause menu.

## Movement & physics
Simple games: kinematic movement + AABB/sphere/raycast checks (`Raycaster`, `Box3`), ground via raycast or heightfield. Real physics: `cannon-es` (`https://cdn.jsdelivr.net/npm/cannon-es@0.20.0/dist/cannon-es.js`) or Rapier (`@dimforge/rapier3d-compat`, better for character controllers). Fixed-step physics; sync meshes from bodies. Don't simulate far/off-screen objects.

## World building
Terrain: vault `terrain_world.glb` or `PlaneGeometry` + noise height; scatter props with Poisson/jittered grid + `InstancedMesh`; keep-out zones; paths via splines; skybox/fog; day-night by rotating sun + lerping colors. Colliders = invisible simple shapes, not render meshes. Use `Object3D.layers`/frustum culling; LOD for far props (`THREE.LOD`).

## Performance
`renderer.info.render.calls/triangles` in a debug overlay (F3). Merge static geometry (`BufferGeometryUtils.mergeGeometries`), share materials, `frustumCulled=true`, avoid `new Vector3` per frame, dispose geometries/materials/textures on unload, cap pixel ratio, `antialias` off on mobile + FXAA/none.
