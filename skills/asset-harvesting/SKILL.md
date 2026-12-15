---
name: asset-harvesting
description: Download free game assets (3D models, textures, sprites, sounds, music, fonts, icons) from the web using the terminal, with source links, APIs, license rules and optimization. Use when the vault lacks what the game needs.
---
# Asset harvesting (terminal)

**Order:** 1) vault (`asset-vault`) → 2) harvest here → 3) `procedural-assets`. After harvesting, **upload to the vault** (`assetkit add … --push`) so nobody downloads it twice.

## License gate (check BEFORE download)
| OK | Notes |
|---|---|
| CC0 / Public Domain | best; no credit needed |
| CC-BY 3.0/4.0 | OK, must credit → add to `games/<g>/CREDITS.md` |
| Pixabay / Mixkit / Kenney-style custom free licenses | OK for games; no resale of raw asset |
| ✘ CC-NC, CC-ND, GPL art, "personal use only", unknown | do not use |
Record `--license` and `--source` on `assetkit add`. When unsure, skip the asset.

## Sources (all free) — 3D
- Kenney (CC0) https://kenney.nl/assets · Quaternius (CC0) https://quaternius.com · KayKit (CC0) https://kaylousberg.itch.io
- Poly Pizza (CC0/CC-BY, check each) https://poly.pizza · Poly Haven models (CC0) https://polyhaven.com/models
- Sketchfab (filter downloadable + license) https://sketchfab.com/features/free-3d-models · OpenGameArt https://opengameart.org
- Animations: Mixamo https://www.mixamo.com (manual, Adobe login) · Quaternius Universal Animation Library is already in the vault
- GitHub samples: https://github.com/KhronosGroup/glTF-Sample-Assets · https://github.com/mrdoob/three.js/tree/dev/examples/models
## Textures / HDRI (CC0)
- https://polyhaven.com/textures , https://polyhaven.com/hdris · https://ambientcg.com
## 2D art, UI, icons
- Kenney 2D/UI packs (above) · https://opengameart.org · https://itch.io/game-assets/free
- Icons: https://lucide.dev (ISC) · https://phosphoricons.com (MIT) · https://tabler.io/icons (MIT) · https://game-icons.net (CC-BY 3.0, GitHub: `game-icons/icons`)
## Fonts (OFL)
- https://fonts.google.com · self-host via npm `@fontsource/<name>` · https://github.com/google/fonts
## Sound & music
- Kenney Audio packs (CC0) · https://freesound.org (per-sound license! filter CC0) · https://opengameart.org (audio)
- https://mixkit.co/free-sound-effects/ · https://pixabay.com/sound-effects/ · https://pixabay.com/music/
- https://sonniss.com/gameaudiogdc (huge royalty-free bundles) · Music CC-BY: https://incompetech.com
- Generate SFX: https://sfxr.me (jsfxr) · https://killedbyapixel.github.io/ZzFX/ (see `procedural-assets`)
## Tools
- https://gltf-transform.dev · https://meshoptimizer.org (gltfpack) · https://gltf-viewer.donmccurdy.com · https://modelviewer.dev · ffmpeg · ImageMagick · oxipng

## Recipes
```bash
UA='Mozilla/5.0 assetkit'; mkdir -p /tmp/dl && cd /tmp/dl
# Generic download (follow redirects, resumable, fail on HTTP errors)
curl -fL -A "$UA" -C - -o pack.zip "<url>"            # or: wget -c --user-agent="$UA" -O pack.zip "<url>"
unzip -q pack.zip -d pack && find pack -type f | head -50

# Kenney: pack page -> zip link (if grep finds nothing, `curl -s <page> | grep -o 'href="[^"]*zip"'`)
curl -s -A "$UA" https://kenney.nl/assets/<slug> | grep -o 'https://[^"]*\.zip' | head -1

# OpenGameArt: page -> direct file links
curl -s -A "$UA" https://opengameart.org/content/<slug> | grep -o 'https://opengameart.org/sites/default/files/[^"]*' | sort -u

# Poly Haven API (CC0): list, then file URLs
curl -s -A "$UA" "https://api.polyhaven.com/assets?t=models" | python3 -c "import sys,json;print(list(json.load(sys.stdin))[:30])"
curl -s -A "$UA" https://api.polyhaven.com/files/<asset_id>      # JSON with gltf/textures urls (pick 1k)
curl -s -A "$UA" "https://api.polyhaven.com/assets?t=textures&c=brick"

# ambientCG API (CC0 PBR materials)
curl -s "https://ambientcg.com/api/v2/full_json?type=Material&q=brick&limit=5&include=downloadData" | head -c 1500
curl -fL -o brick.zip "https://ambientcg.com/get?file=Brick001_1K-JPG.zip"

# Freesound API (free key: https://freesound.org/apiv2/apply) – CC0 only, HQ mp3 preview needs no OAuth
curl -s "https://freesound.org/apiv2/search/text/?query=coin+pickup&filter=license:%22Creative%20Commons%200%22&fields=id,name,license,previews&token=$FREESOUND_KEY"
#   -> download previews["preview-hq-mp3"]

# Sketchfab search (download needs API token + per-model license check)
curl -s "https://api.sketchfab.com/v3/search?type=models&q=low+poly+tree&downloadable=true&license=cc0"

# GitHub raw / repos (usually reachable even in sandboxes)
curl -fL -O https://raw.githubusercontent.com/<user>/<repo>/<branch>/<path>
git clone --depth 1 https://github.com/game-icons/icons.git

# npm / pip can deliver assets too (fonts, icons)
npm i @fontsource/rajdhani lucide-static   # files: node_modules/@fontsource/rajdhani/files/*.woff2
```
itch.io / Sketchfab downloads that need login/click: ask the user to download and drop the zip into `assets/_inbox/`.

## Optimize BEFORE adding (web budgets: see `qa-ship`)
```bash
npm i -g @gltf-transform/cli gltfpack                      # models
gltf-transform optimize in.glb out.glb --compress meshopt --texture-compress webp
gltfpack -i in.glb -o out.glb -cc -tc                      # alt: meshopt + KTX2 (needs toktx for -tc)
ffmpeg -i in.wav -c:a libvorbis -q:a 4 out.ogg             # sfx/music -> ogg (or mp3 -b:a 128k)
ffmpeg -i in.wav -af loudnorm=I=-16:TP=-1.5 out.wav        # normalize loudness
magick in.png -resize 1024x1024 -strip out.png && oxipng -o 4 --strip safe out.png
```
Keep originals out of `games/`; copy only used files. Name: `snake_case`, no spaces: `tree_pine.glb`, `sfx_coin.ogg`, `ui_click.ogg`.

## Failure handling
`curl` gives 403/Cloudflare/`x-deny-reason` → try once with a browser UA; if still blocked, stop: tell the user the domain to allow or to drop the file in `assets/_inbox/`, and continue with `procedural-assets`. Never paste cookies/tokens into commands that get logged.
