# Assets: Art Direction, Asset Pipeline, Procedural/AI Art, Audio & Music

A consistent art bible, normalized asset pipeline, procedural fallbacks, and audio that carries feedback.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Art Direction & Asset Bible
*Art & Audio · Use when: Before asset production or sourcing, and whenever a project looks like an inconsistent asset pack collage.*

**Core instruction:** Establish one visual grammar before sourcing assets. Enforce shared scale, pivots, palette, texel density, material response, and naming. Normalize sourced assets and evaluate them in-engine at actual camera distance.

**Procedure**
1. Write a style sentence and reference board for shape language, palette, detail density, materials, and lighting.
2. Lock world scale, texel density, pivot, orientation, naming, polygon, texture, sprite, and export specifications.
3. Reserve value and saturation contrast for gameplay priorities and interactive objects.
4. Review assets together under actual game lighting and camera distance, not only in isolation.

**Deliverables**
- Visual north-star board
- Asset technical bible
- Cohesion review scene

**Quality gates**
- [ ] Interactive silhouettes read at gameplay distance
- [ ] Scale is consistent
- [ ] Mixed sources share one grade and material language

---

## Audio, Music & Feedback
*Art & Audio · Use when: Adding actions, ambience, adaptive music, UI, dialogue, or accessibility cues.*

**Core instruction:** Connect audio to real gameplay events with concurrency limits and variation. Build music transitions around game state, separate volume buses, caption critical information, handle mobile interruptions, and avoid clipping through a controlled mix.

**Procedure**
1. Map gameplay events to sonic roles: confirmation, warning, location, impact, reward, and ambience.
2. Implement buses, priority, voice limits, pitch variation, spatial attenuation, and transition-safe music states.
3. Preserve critical telegraphs in the mix and provide independent volume sliders plus captions or visual equivalents.
4. Test phone speakers, headphones, muted play, background audio interruptions, and loudness consistency.

**Deliverables**
- Audio event map
- Bus and voice budget
- Adaptive music state graph

**Quality gates**
- [ ] Critical cues remain audible
- [ ] No uncontrolled voice stacking
- [ ] Game is playable muted with visual cues

---

## Asset Pipeline, Procedural & AI Art

### Image processing (ImageMagick)
~~~
# Nearest-neighbour scale for pixel art (never bilinear)
magick in.png -filter point -resize 400% out.png
# Trim transparent borders
magick in.png -trim +repage out.png
# Make magenta transparent
magick in.png -transparent "#ff00ff" out.png
# Sprite sheet from frames (horizontal strip)
magick frames/*.png +append sheet.png
# Grid sheet 8 columns
magick montage frames/*.png -tile 8x -geometry +0+0 -background none sheet.png
# Slice a sheet into 32x32 tiles
magick sheet.png -crop 32x32 +repage +adjoin tiles/tile_%03d.png
# Unify palette (use a Lospec palette image)
magick in.png -remap palette.png -dither None out.png
# Outline
magick in.png \( +clone -channel A -morphology EdgeOut Diamond:1 +channel +level-colors black \) -compose DstOver -composite out.png
# Flip / hue shift variants for enemy recolors
magick in.png -modulate 100,100,30 variant.png
~~~

### Atlases
Godot: AtlasTexture / import presets. Unity: Sprite Atlas. Phaser/Pixi: TexturePacker or free-tex-packer-cli (npm i -g free-tex-packer-cli). Keep atlases ≤ 2048² for mobile compatibility.

### Audio (ffmpeg / sox)
~~~
ffmpeg -i in.wav -ar 44100 -ac 1 -c:a libvorbis -q:a 4 out.ogg      # SFX: mono ogg
ffmpeg -i music.mp3 -af loudnorm=I=-16:TP=-1.5 music_norm.ogg        # normalize loudness
ffmpeg -i in.wav -af silenceremove=1:0:-50dB out.wav                  # trim leading silence
sox in.wav out.wav pitch 200 reverb 30                                # variants
~~~
Formats: SFX = .ogg/.wav; music = .ogg (loops need loop points; avoid MP3 for seamless loops). Web: ogg + mp3 fallback.

### 3D
~~~
gltf-transform optimize in.glb out.glb --compress draco --texture-compress webp    # npm i -g @gltf-transform/cli
blender -b -P export.py                                                              # headless conversions
~~~
Target mobile: < 10k tris per character, 1–2 materials, 512–1024 textures.

### Procedural placeholder art (instantly playable)
- **Shapes with identity**: circle=player, triangle=enemy, square=wall; distinct colors; add 2px outline
- Generate sprites in code (canvas / Godot Image / Pillow):
~~~
python3 -c "from PIL import Image,ImageDraw; im=Image.new('RGBA',(32,32)); d=ImageDraw.Draw(im); d.ellipse((4,4,28,28),fill=(80,200,120,255),outline=(0,0,0,255)); im.save('player.png')"
~~~
- Tilemaps: autotile with bitmasking (47-tile blob) when art arrives
- Backgrounds: parallax layers from gradients + noise
- SFX: jsfxr presets (coin, jump, hit, explosion, powerup) exported as wav

### AI-generated art workflow (when no pack fits)
1. Prompt for **style lock**: "16-bit pixel art, side view, transparent background, limited 16-color palette, consistent lighting, game asset sprite sheet"
2. Generate in a consistent batch (same seed/model/style words)
3. Clean: remove background, snap to pixel grid (downscale with nearest), reduce palette
4. Keep an assets/_prompts.md log; check the generator's commercial terms

### Naming conventions
lowercase_snake, prefix by type: spr_player_idle_01.png, sfx_hit_01.ogg, mus_forest_loop.ogg, ui_btn_primary.png, tile_grass_01.png. Code refers to names via a manifest — swapping art never touches logic.

### Manifest example
~~~
{ "sprites": { "player": "assets/sprites/spr_player.png" },
  "sfx": { "hit": ["sfx_hit_01.ogg","sfx_hit_02.ogg"] } }
~~~

---

## Audio & Music Design

### SFX minimum set (every game)
UI: click, hover, back, confirm, error · Player: move/step, jump, land, dash, hurt, die · Combat: swing, shoot, hit-flesh, hit-armor, explode · World: pickup coin, pickup item, chest, door, level-up, win, lose · Ambience: 1 loop per biome.

### Mix levels (dBFS targets)
Music −18 LUFS-ish, SFX peaks −6, UI −12, voice −3. Provide separate Master/Music/SFX/UI buses and sliders.

### Adaptive music
- **Layering**: stems (pad, drums, lead) fade in with intensity (enemy count, boss proximity)
- **Horizontal resequencing**: calm loop → combat loop → victory sting at bar boundaries
- Keep loop points on bar lines; 60–120 s loops; crossfade 1–2 s between tracks

### Style guidance by genre
Horror: sparse drones, silence as tool · Platformer: bouncy chiptune/orchestral · Roguelike: driving synthwave · Puzzle: soft ambient · Racing: breakbeat/EDM · RPG: orchestral/folk themes with leitmotifs.

### Implementation rules
- Preload SFX; stream music
- Pitch randomization and round-robin variations
- Positional audio for 3D; stereo pan for 2D based on x-offset
- Respect OS: pause when app backgrounded; mute switch on iOS; audio focus on Android
- Web: audio can start only after a user gesture — unlock on first tap

### Free music workflow
1. Search CC0/CC-BY loops (OpenGameArt, Incompetech, Pixabay) matching mood + BPM
2. Normalize with ffmpeg loudnorm, convert to ogg
3. Verify seamless loop by playing end→start
4. Credit authors in CREDITS.md

---

## Art Direction & Asset Pipeline
*Experience · Create a coherent look that can actually ship.*

Defines visual grammar, asset specifications, import rules and optimization from concept to runtime.

**Procedure**
1. Lock camera, perspective, target resolution, palette roles and shape language before producing final assets.
2. Write dimensions, pivots, texel density, topology, LOD and compression rules for each asset class.
3. Use stable semantic names and automated import presets; never rely on manual per-file inspector fixes.
4. Check readability under motion, common color-vision deficiencies and the smallest target display.

**Outputs**
- Art bible
- Silhouette and color grammar
- Asset naming contract
- Import presets

**Checks**
- [ ] Interactive elements separate from backgrounds by value and motion, not outlines alone.
- [ ] Every asset has a known owner, source and license.
- [ ] Importing the same source twice produces the same runtime settings.

**Useful tools / techniques:** Blender, Aseprite, Krita, Texture compression

---

## Audio & Adaptive Music
*Experience · Turn sound into feedback, space and emotion.*

Specifies responsive SFX, mixing, spatial audio and music states with accessible alternatives.

**Procedure**
1. Map gameplay events to sounds with priority, cooldown, pitch variation and maximum concurrent voices.
2. Sidechain or duck low-priority sounds around critical threats and dialogue; avoid solving mix problems with loudness alone.
3. Transition music on musical boundaries while responding immediately through stems or layers when danger changes.
4. Provide independent sliders, subtitles or visual equivalents for gameplay-critical sound cues.

**Outputs**
- Audio event map
- Mix hierarchy
- Music state machine
- Voice and concurrency budgets

**Checks**
- [ ] Repeated common actions do not produce fatiguing identical sounds.
- [ ] Critical cues remain audible on phone speakers and in a noisy room.
- [ ] Muting audio never makes a required threat unknowable.

**Useful tools / techniques:** FMOD, Wwise, Audacity, Web Audio
