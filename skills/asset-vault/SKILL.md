---
name: asset-vault
description: Find, extract and upload assets in this repo's chunked vault (assets/). Use before downloading anything; use `add` to contribute new assets. Includes duplicate protection.
---
# Asset vault

Assets live in `assets/<Pack>/` as base64 `.txt` chunks (<1 MB each, GitHub-friendly) + `manifest.json` (path, size, SHA-256).
You never decode by hand — use `tools/assetkit.py` (python3, zero dependencies).

## Find (cheap)
```bash
python3 tools/assetkit.py list                       # packs, 1 line each
python3 tools/assetkit.py search tree                # all words must match path/pack/tags
python3 tools/assetkit.py search hair long --type model_3d    # types: model_3d audio sprite font data
```
Or read `assets/INDEX.md` (one table). Big results are grouped by folder; add words to narrow.

## Extract only what you need
```bash
python3 tools/assetkit.py get Aetheria_LowPoly_World_Props_GLB "tree_*.glb" "rock_*.glb" -o games/mygame/assets --flat
python3 tools/assetkit.py get Universal_Base_Characters_Standard "*Godot - UE/Superhero_Male_FullBody.gltf" -o /tmp/x
```
- Globs match full path or bare filename (case-insensitive). `--flat` = drop folders (errors on name clash).
- `.gltf` files automatically bring their `.bin` + textures. Prefer `.glb` for the web.
- For three.js use the **glTF/GLB** variants (folders named "Godot", "glTF", "GLB"). Skip FBX unless needed.

## Upload NEW assets (AI → repo)
```bash
python3 tools/assetkit.py add ./downloaded_dir --pack Kenney_UI_Pack --license CC0 \
  --source https://kenney.nl/assets/ui-pack --tags ui,buttons,panels,2d --desc "Kenney UI pack: buttons, panels, icons" --push
# SRC may be a folder, a .zip, a single file, or an https URL (it downloads it).
# --include "*.glb" --exclude "*preview*"   pick only what's useful (packs >60 MB are refused without --force)
# --dry-run to preview; --append to add files to an existing pack; --replace to overwrite same-path/different-content
```
Pack naming: `Source_Theme_Format` e.g. `Kenney_Platformer_Kit`, `Freesound_UI_Clicks`, `Quaternius_Fantasy_Props`.
Exit message `NOTHING NEW` = everything was already in the vault → use the existing location it prints.

## Duplicate protection (how it works)
- Hash = SHA-256 of file **content**. Renaming, re-zipping or moving a file doesn't fool it.
- `add` skips duplicates locally. If someone pushes without the tool, the GitHub workflow `asset-guard` runs `assetkit guard`:
  duplicate file → chunks deleted, manifest keeps a tiny alias (`dupeOf`) so relative glTF paths still work;
  a pack that is 100% duplicate → deleted; orphan/duplicate chunks → deleted; every file re-verified; index rebuilt.
- Original (older) files are never deleted — only the newcomer.
- No tool/CLI available (e.g. web UI)? Drop raw files or a `.zip` in `assets/_inbox/<PackName>/` (optional `pack.meta.json`:
  `{"license":"CC0","source":"url","tags":["ui"],"description":"..."}`); the bot chunks, dedupes, indexes, and clears the inbox.

## Don'ts
Don't edit manifests/index by hand. Don't `cat` chunks. Don't re-add a pack under another name. Don't add 100 MB "just in case".
