# Assets: Sourcing, Harvesting & License Provenance

Find real free assets, verify the licence on the actual source page, download only authorized files, and ship credits with receipts. Pairs with `scripts/asset_search.py` and `scripts/asset_manifest.py`.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Asset Sourcing & License Provenance
*Art & Audio · Use when: Using any third-party model, sprite, texture, font, sound, music, plugin, or generated asset.*

**Core instruction:** Use web search to discover candidates, then inspect the actual asset and license page. Download only authorized direct URLs through terminal tools, save source/author/license/checksum in a manifest, preserve attribution, and exclude unclear or incompatible licenses.

**Procedure**
1. Search reputable libraries with the required type, style, format, and license; never treat search-result availability as a license.
2. Record source page, direct file URL, creator, license, date, commercial permission, modification rights, and attribution text.
3. Download only direct authorized files with curl or wget; do not bypass logins, paywalls, hotlink protection, or robots restrictions.
4. Retain license copies and checksums, generate credits automatically, and quarantine assets with unclear terms.

**Deliverables**
- Asset manifest
- License and attribution files
- Checksums and repeatable fetch script

**Quality gates**
- [ ] Every shipped asset has provenance
- [ ] NC assets never enter commercial builds
- [ ] Unknown licenses block release

---

## Asset Harvesting — Web Search

**Goal:** replace placeholders with consistent, legally usable assets, fast.

### License triage (do this before downloading)
| License | Use commercially? | Attribution | Verdict |
|---|---|---|---|
| **CC0 / Public Domain** | Yes | No | ✅ Best |
| **CC-BY 4.0 / 3.0** | Yes | Yes (credit) | ✅ Add to CREDITS.md |
| **CC-BY-SA** | Yes | Yes + share-alike | ⚠️ Avoid for code-linked assets |
| **CC-BY-NC / NC-ND** | **No** | — | ❌ Skip for commercial |
| **OGA-BY, GPL** | Varies | Yes | ⚠️ Read terms |
| "Free for personal use" | No | — | ❌ Skip |
| Ripped/unknown source | — | — | ❌ Never |

### Top sources (prefer in this order)
#### Art 2D
- **Kenney.nl** — huge CC0 packs (platformer, UI, tiles, characters, particles) — consistent style
- **OpenGameArt.org** — filter by license; CC0 first
- **itch.io /game-assets/free** — filter tags (pixel-art, tileset) and read license on page
- **Craftpix freebies**, **Quaternius** (3D CC0), **Game-icons.net** (CC-BY icons)
- **LPC (Liberated Pixel Cup)** — CC-BY-SA/GPL sprites, check credits
#### Art 3D
- **Quaternius**, **Kenney 3D**, **Poly Haven** (CC0 models/HDRIs/textures), **ambientCG** (CC0 PBR textures), **Sketchfab** (filter CC0/CC-BY + downloadable), **Mixamo** (free animations/rigs, check Adobe terms)
#### Audio
- **Freesound.org** (check CC0/CC-BY per clip), **Kenney Audio**, **OpenGameArt audio**, **Pixabay Music/SFX** (Pixabay license), **Incompetech** (CC-BY music), **FMA**
- Generate SFX: **jsfxr / sfxr / ChipTone / Bfxr** — you own the output
- Generate music: **BeepBox**, **Bosca Ceoil**, **LMMS** with CC0 samples
#### Fonts
- **Google Fonts** (OFL), **Kenney Fonts** (CC0), **DaFont (filter 100% free)**
#### Icons/VFX
- Game-icons.net, Lucide/Tabler (MIT), Kenney particle pack

### Search query templates (web search tool)
~~~
"<style> <thing> sprite pack CC0"                 e.g. "pixel art zombie sprite pack CC0"
"site:opengameart.org <thing> CC0"
"site:kenney.nl assets <category>"
"site:itch.io free game assets <style> <genre>"
"site:freesound.org <sound> cc0"                   e.g. "explosion", "footsteps gravel"
"<thing> 3D model low poly CC0 glb"
"<genre> tileset 16x16 free commercial use"
~~~

### Style consistency (the most-ignored rule)
Pick ONE art pack as the base (same pixel size, palette, outline). Fill gaps from the same author. Mixing 16px with 32px or different palettes looks amateur → if mixing, apply a shared palette (palette swap) and uniform scale.

### Verification checklist per asset
- [ ] License read on the *asset page*, not the site footer
- [ ] Attribution text + URL copied
- [ ] File opens, correct dimensions, transparent background
- [ ] Added to assets/_sources.json
- [ ] Optimized (see *Asset Pipeline*)

### CREDITS.md entry format
~~~
| Asset | Author | License | Source URL |
| Platformer Pack Redux | Kenney | CC0 | https://kenney.nl/assets/platformer-pack-redux |
~~~

### Fallback ladder (never stall on assets)
1. Search + download CC0 pack → 2. Generate programmatically (shapes, noise, SVG) → 3. AI image generation, then clean up → 4. Colored primitives with strong silhouettes. Ship progress with placeholders; swap later by file name, so code never changes.

---

## Asset Harvesting — Terminal & APIs

Automate everything. Always: download → verify license → organize → log source.

### Setup
~~~
mkdir -p assets/{sprites,tiles,ui,audio/sfx,audio/music,fonts,models,textures} assets/_incoming
echo '[]' > assets/_sources.json
# tools: curl wget unzip jq git imagemagick ffmpeg sox
~~~

### Download a pack directly
~~~
cd assets/_incoming
curl -L -o pack.zip "https://kenney.nl/media/pages/assets/<pack>/<hash>/kenney_<pack>.zip"
unzip -q pack.zip -d pack && rm pack.zip
find pack -name "License*" -o -name "*.txt" | head       # read license
~~~
Direct-link pages (Kenney, itch, OGA) often need the real link: fetch the page and grep the href.
~~~
curl -sL https://kenney.nl/assets/platformer-pack-redux | grep -oE 'https://[^"]+\.zip' | head
~~~

### Openverse API (no key; images + audio with license metadata)
~~~
# Images, CC0/public-domain only
curl -s "https://api.openverse.org/v1/images/?q=pixel+tree&license=cc0,pdm&page_size=10" \
 | jq -r '.results[] | [.title,.license,.creator,.url,.foreign_landing_url] | @tsv'

# Audio
curl -s "https://api.openverse.org/v1/audio/?q=explosion&license=cc0&page_size=10" \
 | jq -r '.results[] | [.title,.license,.url] | @tsv'

# Download first hit
URL=$(curl -s "https://api.openverse.org/v1/audio/?q=coin&license=cc0&page_size=1" | jq -r '.results[0].url')
curl -L -o assets/audio/sfx/coin.mp3 "$URL"
~~~

### Freesound API (free key: freesound.org/apiv2/apply)
~~~
curl -s "https://freesound.org/apiv2/search/text/?query=sword+hit&filter=license:%22Creative%20Commons%200%22&fields=id,name,previews,license&token=$FREESOUND_KEY" | jq
# previews['preview-hq-mp3'] is downloadable without OAuth
~~~

### Poly Haven API (CC0 models, textures, HDRIs, no key)
~~~
curl -s https://api.polyhaven.com/assets?t=models | jq 'keys[:20]'
curl -s https://api.polyhaven.com/files/<asset_id> | jq '.gltf'
~~~

### GitHub (lots of CC0/MIT assets & templates)
~~~
git clone --depth 1 https://github.com/<user>/<repo> assets/_incoming/repo
gh search repos "godot 2d platformer assets cc0" --limit 10     # with GitHub CLI
curl -s "https://api.github.com/search/repositories?q=pixel+art+tileset+cc0" | jq -r '.items[].html_url'
~~~

### Google Fonts (OFL)
~~~
curl -L -o assets/fonts/PressStart2P.ttf "https://github.com/google/fonts/raw/main/ofl/pressstart2p/PressStart2P-Regular.ttf"
~~~

### Search from the terminal (when no web tool)
~~~
curl -s "https://html.duckduckgo.com/html/?q=site:opengameart.org+zombie+sprite+cc0" | grep -oE 'https://opengameart.org/content/[a-z0-9-]+' | sort -u
~~~

### Log every asset (provenance)
~~~
jq --arg f "assets/audio/sfx/coin.mp3" --arg l "CC0" --arg u "$URL" \
   '. += [{file:$f, license:$l, url:$u}]' assets/_sources.json > /tmp/s.json && mv /tmp/s.json assets/_sources.json
~~~
Then generate CREDITS.md from _sources.json (jq -r to markdown table).

### Safe-download rules
- Only https; check Content-Type and size (HEAD request: curl -sI)
- Cap at 100 MB per file; unzip into _incoming and inspect before moving
- Never execute downloaded binaries/scripts; ignore .exe/.sh in packs
- Respect rate limits (sleep 1 between calls) and robots/ToS; no scraping paywalled stores

### Batch rename & normalize (see Asset Pipeline)
~~~
for f in assets/_incoming/**/*.png; do mv "$f" "assets/sprites/$(basename "$f" | tr 'A-Z ' 'a-z_')"; done
~~~

---

## Web Asset Harvesting & Licensing
*Production · Find real media, preserve provenance and download reproducibly.*

Searches openly licensed image and audio catalogs, records attribution and produces resumable terminal harvest scripts.

**Procedure**
1. Search documented APIs such as Openverse instead of scraping pages; honor rate limits and cache results.
2. Store the creator, source page, direct file URL, license name and license URL for every selected asset.
3. Filter for commercial or modification rights as required, then verify the current license on the original source before shipping.
4. Download with curl --fail --location, use safe unique filenames, generate a credits file and never bulk-mirror a catalog.

**Outputs**
- Source and license manifest
- Attribution credits
- Shell harvest script
- Asset replacement policy

**Checks**
- [ ] Every redistributable asset has traceable provenance and a license review status.
- [ ] NC assets are excluded from commercial releases and ND assets are not modified.
- [ ] Broken or revoked assets can be replaced by stable ID without breaking game content.

**Useful tools / techniques:** Openverse API, curl, jq, SPDX-style manifests

---

## Asset acquisition protocol (summary)

1. Search reputable sources by type + style + format + licence. A search result is **not** a licence: open the actual source page.
2. Prefer **CC0**. CC BY needs attribution. SA/GPL need compatibility review. NC blocks commercial use. Unknown blocks release.
3. Use terminal downloads only for **authorized direct HTTPS file URLs**. Never bypass authentication, payment, hotlink protection, rate limits or robots rules.
4. Record in the manifest: name, kind, creator, source page, direct URL, licence, attribution text, retrieval date, SHA-256.
5. Preserve licence files; generate CREDITS.md; quarantine unclear assets; validate file type and content before importing.
6. Normalize scale, pivots, palette, materials and performance to the art bible.
7. This is operational hygiene, not legal advice.

## Source directory

| Source | Licence | Best for | Note |
|---|---|---|---|
| Kenney (kenney.nl/assets) | CC0 library | 2D, 3D, UI, audio | Public domain; keep the licence file and provenance anyway. |
| Poly Haven (polyhaven.com) | CC0 library | Models, textures, HDRIs | Has a public API (api.polyhaven.com). Respect the terms; no unauthorized scraping. |
| Openverse (api.openverse.org) | Per item (filter cc0/pdm/by) | Images, audio | Public API; filter by licence, exclude mature content. |
| OpenGameArt (opengameart.org) | Mixed per item | 2D, 3D, music, SFX | CC0, CC BY, SA, GPL coexist; review every submission. |
| Freesound (freesound.org) | Mixed per item | SFX, ambience | Check each sound's licence; account-only downloads must use the authorized site flow. |
| itch.io assets (itch.io/game-assets) | Mixed per item | Packs, fonts, tools | Free ≠ public domain; review each creator's licence. |
| Quaternius (quaternius.com) | CC0 / QAL | Low-poly animated 3D packs | Check whether the specific pack is CC0 or QAL and observe redistribution limits. |
