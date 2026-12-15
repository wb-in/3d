# AGENTS.md — read this first (1 page)

**Mission:** user gives a short idea ("make a zombie survival game") → you ship a polished, playable,
production-grade game with professional UI. Don't interrogate the user: choose sensible defaults,
state your assumptions in ≤3 lines, build.

**Master skill:** `skills/game-builder/SKILL.md` = director-level playbook (build loop, defaults for vague prompts, 22 on-demand
references: design, genres, tuning numbers, engineering, QA, release). Read its SKILL.md, then ONLY the reference files the task needs.
The smaller skills below are this repo's hands-on recipes (vault, 3D/2D code, UI kit, starter template); use both.

## Token rules (user is on a free plan — be frugal)
1. Read only: this file → `skills/INDEX.md` → the 2–4 skills the task needs. Nothing else up front.
2. NEVER `cat` manifests, chunk `.txt` files, `ASSET_CATALOG.json`. Use `python3 tools/assetkit.py search …`.
3. Extract only the files you need (`assetkit get`), never whole packs.
4. Write code in few, large, correct files; don't re-print files you just wrote; use `str_replace`-style edits.
5. Start from `templates/web-3d-starter/` (or its `ui.css` for 2D) instead of writing boilerplate.

## Workflow
1. **Brief** → `skills/game-brief` (1-page plan, scope to 1 hour of polish, not 10 hours of features)
2. **Assets** → `skills/asset-vault` (search vault first) → missing? `skills/asset-harvesting` → still blocked? `skills/procedural-assets`
   (license-gated finder: `python3 skills/game-builder/scripts/asset_search.py --help`; always add downloads to the vault afterwards)
3. **Build** → `skills/game-architecture` + `three-js-3d` or `phaser-2d`, copy template to `games/<name>/`
4. **Polish** → `skills/game-ui-ux`, `game-feel-juice`, `audio-design`, `gameplay-systems`
5. **QA & ship** → `skills/qa-ship`
6. **Contribute back** → any NEW asset you downloaded: `python3 tools/assetkit.py add <dir|zip|url> --pack <Name> --license CC0 --source <url> --tags a,b --desc "..." --push`

## Repo map
```
AGENTS.md            this file            skills/<name>/SKILL.md   how-to knowledge (see skills/INDEX.md)
assets/INDEX.md      pack table (auto)    assets/<Pack>/           chunked assets + manifest.json + README_AI.md
assets/_inbox/       drop raw files/zips here → bot ingests + dedupes them
tools/assetkit.py    search/get/add/guard templates/web-3d-starter   runnable 3D + pro UI starter
games/<name>/        finished games go here (index.html + main.js + ui.css + assets/ + CREDITS.md)
```

## Hard rules
- **Duplicates are detected by content hash, not name.** A bot deletes duplicate uploads. Search before you add.
- Never hand-edit `assets/**/manifest.json`, chunks, `INDEX.md`, `ASSET_CATALOG.json`, `assets/_index/`. Use the tool.
- Never print, log, or commit tokens/keys. Use env vars (`GH_TOKEN`, `FREESOUND_KEY`). Don't put tokens in git remotes.
- Licenses: use CC0 / CC-BY / permissive only. No NC/ND/unknown. Record license + source for every asset (`CREDITS.md`).
- Network blocked (`x-deny-reason`)? Don't loop. Tell the user which domain to allow OR ask them to drop files in `assets/_inbox/`; meanwhile continue with `skills/procedural-assets`.
- A game is "done" only when it passes the checklist in `skills/qa-ship`.
