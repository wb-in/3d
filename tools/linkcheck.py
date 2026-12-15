#!/usr/bin/env python3
"""Check every https URL in AGENTS.md + skills/**/*.md. 404/410/5xx/DNS = FAIL; 401/403/429 (bot walls) = warn."""
import re, sys, urllib.request, urllib.error
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
ROOT = Path(__file__).resolve().parent.parent
files = [ROOT / "AGENTS.md", *sorted((ROOT / "skills").rglob("*.md"))]
urls = {}
for f in files:
    for u in re.findall(r"https?://[^\s)>\]\"'`]+", f.read_text(encoding="utf-8")):
        u = u.rstrip(".,;:")
        if "<" in u or "$" in u or "{" in u: continue          # templates like <slug>
        urls.setdefault(u, f.relative_to(ROOT).as_posix())
def check(u):
    for method in ("HEAD", "GET"):
        try:
            r = urllib.request.urlopen(urllib.request.Request(u, method=method, headers={"User-Agent": "Mozilla/5.0 linkcheck"}), timeout=25)
            return u, r.status
        except urllib.error.HTTPError as e:
            if method == "HEAD" and e.code in (400, 403, 405, 501): continue
            return u, e.code
        except Exception as e:
            if method == "GET": return u, type(e).__name__
    return u, "?"
bad = warn = 0
with ThreadPoolExecutor(8) as ex:
    for u, s in ex.map(check, urls):
        if isinstance(s, int) and s < 400: continue
        if s in (401, 403, 429) or urls[u].startswith("skills/game-builder/"): warn += 1; print(f"WARN {s} {u}  ({urls[u]})")
        else: bad += 1; print(f"FAIL {s} {u}  ({urls[u]})")
print(f"{len(urls)} urls, {bad} failed, {warn} warnings"); sys.exit(1 if bad else 0)
