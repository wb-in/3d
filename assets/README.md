# Game Asset Bridge Vault (`assets/`)

This directory contains game development assets uploaded in `< 1 MB` Base64 `.txt` chunks with full folder structure and SHA-256 verification metadata.

## For AI Coding Agents & Developers
1. Inspect `ASSET_CATALOG.json` to discover all available asset packs and sample file paths.
2. Read any pack's `manifest.json` or `README_AI.md` for the full original directory tree.
3. Run the zero-dependency Python reassembler to restore all original binaries (`.png`, `.wav`, `.ogg`, `.glb`, `.ttf`, etc.) into their exact original folders:
```bash
python3 assets/reassemble.py --root assets --out ./game_assets
```

## Synced Asset Packs (6)
- **Universal_Animation_Library_2_Standard** — 13 files (69.43 MB), 107 chunks • [data, model_3d, sprite] • [`manifest.json`](Universal_Animation_Library_2_Standard/manifest.json)
- **Aetheria_LowPoly_World_Props_GLB** — 15 files (583.3 KB), 15 chunks • [model_3d] • [`manifest.json`](Aetheria_LowPoly_World_Props_GLB/manifest.json)
- **Universal_Base_Characters_Standard** — 112 files (126.43 MB), 263 chunks • [data, model_3d, other, sprite] • [`manifest.json`](Universal_Base_Characters_Standard/manifest.json)
- **Universal_Animation_Library_Standard** — 9 files (60.70 MB), 93 chunks • [data, model_3d, sprite] • [`manifest.json`](Universal_Animation_Library_Standard/manifest.json)
- **Ultimate_Modular_Women_Pack-glb** — 10 files (14.97 MB), 30 chunks • [model_3d] • [`manifest.json`](Ultimate_Modular_Women_Pack-glb/manifest.json)
- **kenney_animated-characters-protagonists** — 43 files (8.68 MB), 43 chunks • [data, model_3d, other, sprite] • [`manifest.json`](kenney_animated-characters-protagonists/manifest.json)
