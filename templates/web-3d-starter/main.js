// 3D starter: third-person movement, GLB + animation loading (placeholder fallback), state machine, HUD, juice.
// Replace CFG.player with a GLB from the vault:  python3 tools/assetkit.py get <Pack> "<glob>" -o assets --flat
import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';

const CFG = { speed: 5, sprint: 1.7, fixed: 1 / 60, player: 'assets/player.glb', goal: 8, time: 60, hazard: { x: 9, z: 9, r: 3 } };
const $ = (s) => document.querySelector(s);
const clamp = (x, a, b) => Math.min(b, Math.max(a, x));
const damp = (a, b, l, dt) => a + (b - a) * (1 - Math.exp(-l * dt));
const S = { MENU: 'menu', PLAY: 'play', PAUSE: 'pause', OVER: 'over' };
const settings = load('settings', { vol: 0.7, q: 'high', shake: 1 });
let state = S.MENU, score = 0, hp = 100, timeLeft = CFG.time, trauma = 0, hitStop = 0;

function load(k, d) { try { return { ...d, ...JSON.parse(localStorage.getItem('mygame:v1:' + k)) }; } catch { return d; } }
function save(k, v) { try { localStorage.setItem('mygame:v1:' + k, JSON.stringify(v)); } catch { /* storage unavailable */ } }

// ---------- renderer / scene ----------
const renderer = new THREE.WebGLRenderer({ canvas: $('#c'), antialias: true });
renderer.toneMapping = THREE.ACESFilmicToneMapping;
renderer.shadowMap.enabled = true;
const scene = new THREE.Scene();
const sky = new THREE.Color(0x9fc5e8);
scene.background = sky; scene.fog = new THREE.Fog(sky, 30, 90);
const camera = new THREE.PerspectiveCamera(60, 1, 0.1, 250);
scene.add(new THREE.HemisphereLight(0xdfefff, 0x4a5a45, 1.1));
const sun = new THREE.DirectionalLight(0xfff1d6, 2.4);
sun.position.set(12, 22, 8); sun.castShadow = true;
Object.assign(sun.shadow.camera, { left: -30, right: 30, top: 30, bottom: -30, near: 1, far: 80 });
sun.shadow.bias = -0.0005; scene.add(sun);

const ground = new THREE.Mesh(new THREE.PlaneGeometry(200, 200), new THREE.MeshStandardMaterial({ color: 0x5f8f5a, roughness: 1 }));
ground.rotation.x = -Math.PI / 2; ground.receiveShadow = true; scene.add(ground);
const hazard = new THREE.Mesh(new THREE.CircleGeometry(CFG.hazard.r, 32), new THREE.MeshBasicMaterial({ color: 0xff4d6d, transparent: true, opacity: 0.35 }));
hazard.rotation.x = -Math.PI / 2; hazard.position.set(CFG.hazard.x, 0.02, CFG.hazard.z); scene.add(hazard);

function applyQuality() {
  const q = settings.q;
  renderer.setPixelRatio(q === 'low' ? 1 : Math.min(devicePixelRatio, q === 'med' ? 1.5 : 2));
  renderer.shadowMap.enabled = q !== 'low'; sun.shadow.mapSize.set(q === 'high' ? 2048 : 1024, q === 'high' ? 2048 : 1024);
  renderer.setSize(innerWidth, innerHeight, false); camera.aspect = innerWidth / innerHeight; camera.updateProjectionMatrix();
}
addEventListener('resize', applyQuality);

// ---------- player (GLB with placeholder fallback) ----------
const player = new THREE.Group(); scene.add(player);
const placeholder = new THREE.Mesh(new THREE.CapsuleGeometry(0.4, 1, 4, 8), new THREE.MeshStandardMaterial({ color: 0xffb020, flatShading: true }));
placeholder.position.y = 0.9; placeholder.castShadow = true; player.add(placeholder);
const anim = { mixer: null, actions: {}, cur: null };
const manager = new THREE.LoadingManager(() => { $('#loading').classList.add('hidden'); show('menu'); });
manager.onProgress = (_, i, n) => { $('#loadfill').style.width = (n ? (i / n) * 100 : 100) + '%'; };
new GLTFLoader(manager).load(CFG.player, (g) => {
  player.remove(placeholder); player.add(g.scene);
  g.scene.traverse((o) => { if (o.isMesh) o.castShadow = true; });
  if (g.animations.length) {
    anim.mixer = new THREE.AnimationMixer(g.scene);
    g.animations.forEach((c) => (anim.actions[c.name.toLowerCase()] = anim.mixer.clipAction(c)));
    console.log('animations:', Object.keys(anim.actions)); fade('idle');
  }
}, undefined, () => console.warn('No', CFG.player, '- using placeholder capsule'));
function fade(name, t = 0.2) {
  const hit = Object.entries(anim.actions).find(([k]) => k.includes(name)); const a = hit && hit[1];
  if (!a || a === anim.cur) return; a.reset().fadeIn(t).play(); if (anim.cur) anim.cur.fadeOut(t); anim.cur = a;
}
setTimeout(() => manager.itemEnd('boot'), 0); manager.itemStart('boot'); // lets the loader finish even with no assets

// ---------- collectibles ----------
const crystals = []; const crystalGeo = new THREE.OctahedronGeometry(0.35);
const crystalMat = new THREE.MeshStandardMaterial({ color: 0x4cc9f0, emissive: 0x2288cc, emissiveIntensity: 0.8, flatShading: true });
function spawnCrystals() {
  crystals.forEach((c) => scene.remove(c)); crystals.length = 0;
  for (let i = 0; i < CFG.goal; i++) {
    const m = new THREE.Mesh(crystalGeo, crystalMat); const a = (i / CFG.goal) * Math.PI * 2 + Math.random() * 0.5, r = 6 + Math.random() * 12;
    m.position.set(Math.cos(a) * r, 0.9, Math.sin(a) * r); m.castShadow = true; scene.add(m); crystals.push(m);
  }
}

// ---------- input ----------
const keys = new Set(); let yaw = 0, pitch = 0.35, drag = false;
addEventListener('keydown', (e) => {
  keys.add(e.code);
  if (e.code === 'Escape') { if (state === S.PLAY) setState(S.PAUSE); else if (state === S.PAUSE) setState(S.PLAY); }
});
addEventListener('keyup', (e) => keys.delete(e.code));
addEventListener('blur', () => { keys.clear(); if (state === S.PLAY) setState(S.PAUSE); });
const cv = $('#c');
cv.addEventListener('pointerdown', (e) => { drag = true; cv.setPointerCapture(e.pointerId); });
cv.addEventListener('pointerup', () => (drag = false));
cv.addEventListener('pointermove', (e) => { if (!drag) return; yaw -= e.movementX * 0.005; pitch = clamp(pitch + e.movementY * 0.004, 0.05, 1.2); });

// ---------- game logic ----------
const vel = new THREE.Vector3();
function update(dt) {
  const f = (keys.has('KeyW') || keys.has('ArrowUp') ? 1 : 0) - (keys.has('KeyS') || keys.has('ArrowDown') ? 1 : 0);
  const r = (keys.has('KeyD') || keys.has('ArrowRight') ? 1 : 0) - (keys.has('KeyA') || keys.has('ArrowLeft') ? 1 : 0);
  const dir = new THREE.Vector3(r, 0, -f); const moving = dir.lengthSq() > 0;
  if (moving) { dir.normalize().applyAxisAngle(new THREE.Vector3(0, 1, 0), yaw); }
  const sp = CFG.speed * (keys.has('ShiftLeft') ? CFG.sprint : 1);
  vel.x = damp(vel.x, dir.x * sp, 12, dt); vel.z = damp(vel.z, dir.z * sp, 12, dt);
  player.position.addScaledVector(vel, dt);
  player.position.x = clamp(player.position.x, -90, 90); player.position.z = clamp(player.position.z, -90, 90);
  if (moving) player.rotation.y = Math.atan2(vel.x, vel.z);
  fade(moving ? (keys.has('ShiftLeft') ? 'run' : 'walk') : 'idle');

  crystals.forEach((c, i) => {
    c.rotation.y += dt * 2; c.position.y = 0.9 + Math.sin(performance.now() / 400 + i) * 0.12;
    if (c.visible && c.position.distanceTo(player.position.clone().setY(0.9)) < 1.1) {
      c.visible = false; score++; $('#hud-score').textContent = score; toast('+1 CRYSTAL'); trauma = Math.min(1, trauma + 0.15); // sfx/particles hook here
      if (score >= CFG.goal) end(true);
    }
  });
  if (Math.hypot(player.position.x - CFG.hazard.x, player.position.z - CFG.hazard.z) < CFG.hazard.r) damage(25 * dt);
  timeLeft -= dt; $('#hud-time').textContent = Math.max(0, Math.ceil(timeLeft));
  if (timeLeft <= 0) end(false);
}
let vigTimer = 0;
function damage(a) {
  hp = Math.max(0, hp - a); $('#hp-fill').style.width = hp + '%'; trauma = Math.min(1, trauma + 0.02);
  $('#vignette').classList.add('on'); vigTimer = 0.15; if (hp <= 0) end(false);
}
let toastT = 0; function toast(t) { const el = $('#toast'); el.textContent = t; el.classList.add('show'); toastT = 0.9; }

function cameraRig(dt) {
  const t = player.position.clone().setY(1.5), d = 6;
  const want = new THREE.Vector3(Math.sin(yaw) * Math.cos(pitch) * d, Math.sin(pitch) * d, Math.cos(yaw) * Math.cos(pitch) * d).add(t);
  camera.position.lerp(want, 1 - Math.exp(-10 * dt));
  trauma = Math.max(0, trauma - 1.5 * dt); const s = trauma * trauma * 0.4 * settings.shake;
  camera.position.x += (Math.random() - 0.5) * s; camera.position.y += (Math.random() - 0.5) * s; camera.lookAt(t);
}

// ---------- state / screens ----------
function show(id) { ['menu', 'settings', 'pause', 'over'].forEach((n) => $('#' + n).classList.toggle('hidden', n !== id)); }
function setState(s) {
  state = s;
  $('#hud').classList.toggle('hidden', !(s === S.PLAY || s === S.PAUSE));
  show(s === S.PAUSE ? 'pause' : s === S.MENU ? 'menu' : s === S.OVER ? 'over' : '');
}
function reset() {
  score = 0; hp = 100; timeLeft = CFG.time; vel.set(0, 0, 0); player.position.set(0, 0, 0); yaw = 0;
  $('#hud-score').textContent = 0; $('#hud-goal').textContent = CFG.goal; $('#hp-fill').style.width = '100%'; spawnCrystals();
}
function end(win) {
  if (state !== S.PLAY) return; const best = Math.max(score, load('best', { v: 0 }).v); save('best', { v: best });
  $('#over-title').textContent = win ? 'Victory!' : 'Game Over'; $('#over-stats').textContent = `Crystals ${score}/${CFG.goal} · Best ${best}`; setState(S.OVER);
}
const start = () => { reset(); setState(S.PLAY); };
$('#btn-start').onclick = start; $('#btn-retry').onclick = start; $('#btn-restart').onclick = start;
$('#btn-resume').onclick = () => setState(S.PLAY);
$('#btn-quit').onclick = () => setState(S.MENU); $('#btn-menu').onclick = () => setState(S.MENU);
$('#btn-settings').onclick = () => show('settings'); $('#btn-settings-back').onclick = () => show('menu');
$('#set-vol').value = settings.vol; $('#set-q').value = settings.q; $('#set-shake').value = settings.shake;
$('#set-vol').oninput = (e) => { settings.vol = +e.target.value; save('settings', settings); /* Howler.volume(settings.vol) */ };
$('#set-q').onchange = (e) => { settings.q = e.target.value; save('settings', settings); applyQuality(); };
$('#set-shake').oninput = (e) => { settings.shake = +e.target.value; save('settings', settings); };

// ---------- main loop (fixed update, variable render) ----------
let last = performance.now(), acc = 0;
function frame(now) {
  requestAnimationFrame(frame);
  const dt = Math.min((now - last) / 1000, 0.1); last = now;
  if (state === S.PLAY) {
    acc += dt; while (acc >= CFG.fixed) { update(CFG.fixed); acc -= CFG.fixed; }
    anim.mixer && anim.mixer.update(dt);
    if (vigTimer > 0 && (vigTimer -= dt) <= 0) $('#vignette').classList.remove('on');
    if (toastT > 0 && (toastT -= dt) <= 0) $('#toast').classList.remove('show');
  }
  if (state === S.MENU) { yaw += dt * 0.15; }   // idle camera orbit behind the menu
  cameraRig(dt); renderer.render(scene, camera);
}
applyQuality(); spawnCrystals(); requestAnimationFrame(frame);
