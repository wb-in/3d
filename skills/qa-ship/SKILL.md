---
name: qa-ship
description: Quality checklist, performance budgets, automated smoke tests, credits/licenses, and deployment (GitHub Pages, itch.io, Netlify) for finished browser games. Use before declaring any game done.
---
# QA & ship

## Definition of done
- [ ] Start → play → win/lose → restart works with zero console errors/404s (check DevTools; missing assets fall back gracefully)
- [ ] First 30 s teach controls; objective visible; Pause/Settings/Restart work; settings persist
- [ ] 60 fps desktop, ≥30 fps mid phone; initial download ≤ 8 MB (≤ 3 MB for 2D); loading screen present
- [ ] Mobile: touch controls, no scroll/zoom bounce, correct on 360×640 & landscape; desktop: 1366×768 → 4K
- [ ] Audio: unlock on first click, volumes sane, mute works; no clipping
- [ ] UI passes `game-ui-ux` polish checklist; no default fonts/buttons; no placeholder text ("Lorem", "TODO")
- [ ] `CREDITS.md` lists every third-party asset: name, author, license, URL (needed for CC-BY)
- [ ] `README.md`: title, how to play/controls, how to run, credits

## Test fast (token-cheap)
```bash
cd games/<name> && python3 -m http.server 8000 &      # serve (ES modules need http, not file://)
npm i -D playwright && npx playwright install chromium  # only if allowed; else manual
node -e "const {chromium}=require('playwright');(async()=>{const b=await chromium.launch();const p=await b.newPage({viewport:{width:1280,height:720}});const errs=[];p.on('console',m=>m.type()==='error'&&errs.push(m.text()));p.on('pageerror',e=>errs.push(String(e)));await p.goto('http://localhost:8000');await p.waitForTimeout(3000);await p.screenshot({path:'/tmp/shot.png'});console.log('errors:',errs);await b.close()})()"
```
View the screenshot; fix; re-run. Test with 4× CPU throttling idea: reduce quality if < 45 fps. Debug overlay (F3): fps, draw calls, triangles, entity counts.

## Perf budgets
Draw calls ≤150 · triangles ≤300k · textures ≤1024² (≤4 MB GPU each) · shadow maps ≤2 · lights ≤4 (1 shadowing) · particles ≤500 · JS frame ≤8 ms · GLB each ≤1 MB when possible · total JS ≤ 300 KB own code.

## Deploy
- **GitHub Pages:** repo → Settings → Pages → deploy from branch `main` / `/ (root)`; game at `https://<user>.github.io/<repo>/games/<name>/`. Use relative paths only (`assets/x.glb`, never `/assets`).
- **itch.io:** zip the game folder (index.html at zip root), upload as "HTML", enable "SharedArrayBuffer" only if needed, set viewport 1280×720 + fullscreen button.
- **Netlify/Cloudflare Pages:** drag the folder. 
Add `<meta name="viewport" …>`, `<title>`, favicon (inline SVG data-URI), OG image optional, `loading="lazy"` for non-critical.

## Final answer to the user (keep it short)
Where it is (`games/<name>/`), how to run/play (controls), what assets came from where, what was cut ("Next" list), one-line deploy instructions.
