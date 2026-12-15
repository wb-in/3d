#!/usr/bin/env python3
"""assetkit - zero-dependency tool for the chunked asset vault in assets/.

  list                      one line per pack
  search WORDS... [-n 30]   find files (all words must match path/pack/tags)
  get PACK GLOB... -o DIR   extract only the files you need (+ glTF sidecars)
  add SRC --pack NAME ...   add dir / zip / file / URL (dedupes by SHA-256)
  guard                     CI bot: ingest assets/_inbox, delete duplicates, verify, reindex
  verify | index            integrity check | rebuild catalog/INDEX.md/registry
Duplicates are detected by file CONTENT hash, never by name.
"""
import argparse, base64, fnmatch, functools, hashlib, json, mimetypes, os, re, shutil
import subprocess, sys, tempfile, urllib.request, zipfile, datetime
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "assets"
REG = ASSETS / "_index" / "hashes.json"
INBOX = ASSETS / "_inbox"
RAW_CHUNK = 729600            # raw bytes -> exactly 972800 base64 chars (<1 MB)
BIG_PACK = 60 * 1024 * 1024   # refuse bigger adds without --force
JUNK = {".ds_store", "thumbs.db", "desktop.ini"}
EXT = {
    "model_3d": "glb gltf fbx obj dae blend usd usdz stl 3ds",
    "audio": "wav ogg mp3 flac m4a opus aif aiff mid",
    "sprite": "png jpg jpeg webp gif svg bmp tga psd ico hdr exr ktx2 dds avif",
    "font": "ttf otf woff woff2",
    "data": "json txt md xml csv tsv yaml yml atlas tmx tsx ini cfg",
}
CAT = {e: c for c, v in EXT.items() for e in v.split()}
MIME = {"glb": "model/gltf-binary", "gltf": "model/gltf+json", "ogg": "audio/ogg",
        "wav": "audio/wav", "ktx2": "image/ktx2", "hdr": "image/vnd.radiance", "fbx": "application/octet-stream"}


def sha(b): return hashlib.sha256(b).hexdigest()
def now(): return datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
def ext(p): return Path(p).suffix.lower().lstrip(".")
def category(p): return CAT.get(ext(p), "other")
def mime(p): return MIME.get(ext(p)) or mimetypes.guess_type(p)[0] or "application/octet-stream"
def mb(n): return f"{n/1048576:.2f} MB" if n >= 102400 else f"{n/1024:.1f} KB"
def jsave(p, d):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


@functools.lru_cache(maxsize=None)
def _m(path): return json.loads(Path(path).read_text(encoding="utf-8"))
def manifest(d): return _m(str(d / "manifest.json"))
def meta(d):
    p = d / "pack.meta.json"
    return json.loads(p.read_text(encoding="utf-8")) if p.exists() else {}
def packs():
    return {d.name: d for d in sorted(ASSETS.iterdir())
            if d.is_dir() and not d.name.startswith(("_", ".")) and (d / "manifest.json").exists()}
def reload(): _m.cache_clear()


def real_locs(P=None):
    """{sha: [loc,...]} for every stored (non-alias) file, loc = 'Pack/originalPath'."""
    out = {}
    for n, d in (P or packs()).items():
        for e in manifest(d)["files"]:
            if not e.get("dupeOf"): out.setdefault(e["sha256"], []).append(f"{n}/{e['originalPath']}")
    return out


def read_entry(pname, e, P):
    if e.get("dupeOf"):
        tp, _, path = e["dupeOf"].partition("/")
        te = next((x for x in manifest(P[tp])["files"] if x["originalPath"] == path), None) if tp in P else None
        if te is None: raise FileNotFoundError(f"alias target missing: {e['dupeOf']}")
        return read_entry(tp, te, P)
    txt = "".join((P[pname] / c).read_text().strip() for c in e["chunkPaths"])
    raw = base64.b64decode(txt) if txt else b""
    if sha(raw) != e["sha256"]: raise ValueError(f"sha mismatch: {pname}/{e['originalPath']}")
    return raw


def make_entry(pdir, rel, raw, dupe=None):
    e = {"originalPath": rel, "fileName": Path(rel).name, "byteSize": len(raw), "sha256": sha(raw),
         "mimeType": mime(rel), "category": category(rel)}
    if dupe:
        e.update(chunkCount=0, chunkPaths=[], dupeOf=dupe); return e
    paths = []
    for i in range(0, len(raw), RAW_CHUNK):
        cp = f"chunks/{rel}.part{i // RAW_CHUNK + 1:04d}.txt"
        f = pdir / cp; f.parent.mkdir(parents=True, exist_ok=True)
        f.write_text(base64.b64encode(raw[i:i + RAW_CHUNK]).decode("ascii"))
        paths.append(cp)
    e.update(chunkCount=len(paths), chunkPaths=paths); return e


def drop_chunks(pdir, e):
    for c in e.get("chunkPaths", []): (pdir / c).unlink(missing_ok=True)


def save_manifest(pdir, m):
    fs = m["files"]
    m["totalOriginalFiles"] = len(fs); m["totalOriginalBytes"] = sum(f["byteSize"] for f in fs)
    m["totalChunkFiles"] = sum(f["chunkCount"] for f in fs)
    jsave(pdir / "manifest.json", m); reload()


# ---------------------------------------------------------------- index / docs
def pack_readme(name, d):
    m, me = manifest(d), meta(d)
    tree = {}
    for e in m["files"]:
        k = "/".join(Path(e["originalPath"]).parts[:-1][:3]) or "."
        t = tree.setdefault(k, [0, 0, set()]); t[0] += 1; t[1] += e["byteSize"]; t[2].add(ext(e["originalPath"]))
    L = [f"# {name}", "", me.get("description", ""), "",
         f"- License: {me.get('license', 'check source')}", f"- Source: {me.get('source') or m.get('sourceUrl', '')}",
         f"- Tags: {', '.join(me.get('tags', []))}",
         f"- Files: {m['totalOriginalFiles']} ({mb(m['totalOriginalBytes'])})", "",
         "## Get files (never reassemble the whole pack)", "```bash",
         f'python3 tools/assetkit.py search {name.split("_")[0].lower()} <word>',
         f'python3 tools/assetkit.py get {name} "<glob>" -o game/assets/', "```", "",
         "## Folders (count, size, types)"]
    for k, (n, s, x) in sorted(tree.items())[:60]:
        L.append(f"- `{k}/` {n} files, {mb(s)}, {','.join(sorted(x))}")
    (d / "README_AI.md").write_text("\n".join(L) + "\n", encoding="utf-8")


def reindex():
    reload(); P = packs(); rows = []; cats = []
    for n, d in P.items():
        m, me = manifest(d), meta(d); pack_readme(n, d)
        src = re.sub(r"\?.*$", "", m.get("sourceUrl", ""))
        cs = sorted({e["category"] for e in m["files"]})
        cats.append({"packName": n, "manifestPath": f"assets/{n}/manifest.json", "readmePath": f"assets/{n}/README_AI.md",
                     "sourceUrl": src, "license": me.get("license", ""), "tags": me.get("tags", []),
                     "description": me.get("description", ""), "totalOriginalFiles": m["totalOriginalFiles"],
                     "totalOriginalBytes": m["totalOriginalBytes"], "totalChunkFiles": m["totalChunkFiles"],
                     "categories": cs, "createdAtIso": m.get("createdAtIso", ""), "updatedAtIso": m.get("createdAtIso", ""),
                     "samplePaths": [e["originalPath"] for e in m["files"] if e["category"] in ("model_3d", "audio", "font")][:5]})
        rows.append(f"| [{n}]({n}/README_AI.md) | {me.get('description', '')[:110]} | {','.join(cs)} | "
                    f"{m['totalOriginalFiles']} | {mb(m['totalOriginalBytes'])} | {me.get('license', '?')} | {', '.join(me.get('tags', [])[:8])} |")
    jsave(ASSETS / "ASSET_CATALOG.json", {"schemaVersion": 2, "updatedAtIso": max([c["createdAtIso"] for c in cats] or [""]),
          "tool": "tools/assetkit.py", "packs": cats})
    jsave(REG, {"schema": 1, "note": "sha256 -> known stored locations. Used by the duplicate guard.",
                "hashes": dict(sorted(real_locs(P).items()))})
    md = ["# Asset Index (auto-generated, do not edit)", "",
          "Find: `python3 tools/assetkit.py search <words>` | Extract: `python3 tools/assetkit.py get <Pack> \"<glob>\" -o <dir>`", "",
          "| Pack | What | Types | Files | Size | License | Tags |", "|---|---|---|---|---|---|---|"] + rows
    (ASSETS / "INDEX.md").write_text("\n".join(md) + "\n", encoding="utf-8")


# ---------------------------------------------------------------- commands
def cmd_list(a):
    for n, d in packs().items():
        m, me = manifest(d), meta(d)
        print(f"{n} | {m['totalOriginalFiles']} files {mb(m['totalOriginalBytes'])} | {me.get('license', '?')} | {', '.join(me.get('tags', [])[:6])}")


def cmd_search(a):
    words = [w.lower() for w in a.words]; hits = []
    for n, d in packs().items():
        m, me = manifest(d), meta(d); extra = (n + " " + " ".join(me.get("tags", []))).lower()
        for e in m["files"]:
            if a.type and e["category"] != a.type: continue
            hay = (e["originalPath"] + " " + extra).lower()
            if all(w in hay for w in words): hits.append((n, e))
    if not hits: print("no match (try fewer words, or `list`)"); return
    print(f"{len(hits)} match(es)")
    if len(hits) <= a.n:
        for n, e in hits: print(f"{n} :: {e['originalPath']}  ({mb(e['byteSize'])})")
    else:
        g = {}
        for n, e in hits: g.setdefault((n, str(Path(e["originalPath"]).parent)), []).append(e)
        for (n, dd), es in sorted(g.items())[:a.n]: print(f"{n} :: {dd}/  [{len(es)} files e.g. {es[0]['fileName']}]")
        print("narrow with more words or --type model_3d|audio|sprite|font|data")


def cmd_get(a):
    P = packs()
    if a.pack not in P: sys.exit(f"unknown pack {a.pack}; run `list`")
    ents = {e["originalPath"]: e for e in manifest(P[a.pack])["files"]}
    sel = set()
    for g in a.globs:
        for p in ents:
            if fnmatch.fnmatch(p.lower(), g.lower()) or ("/" not in g and fnmatch.fnmatch(Path(p).name.lower(), g.lower())): sel.add(p)
    if not sel: sys.exit("no file matches; use `search`")
    for p in list(sel):                       # glTF sidecars (.bin / textures)
        if ext(p) == "gltf":
            try: j = json.loads(read_entry(a.pack, ents[p], P))
            except Exception: continue
            for u in [x.get("uri", "") for x in j.get("buffers", []) + j.get("images", [])]:
                if u and not u.startswith("data:"):
                    q = os.path.normpath(str(Path(p).parent / urllib.request.url2pathname(u))).replace("\\", "/")
                    if q in ents: sel.add(q)
    out = Path(a.out); seen = {}
    for p in sorted(sel):
        dest = out / (Path(p).name if a.flat else p)
        if a.flat and dest in seen: sys.exit(f"--flat name clash: {dest.name}")
        seen[dest] = 1; dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_bytes(read_entry(a.pack, ents[p], P)); print(f"wrote {dest} ({mb(ents[p]['byteSize'])})")


def collect(src, include, exclude):
    files = {}
    for f in sorted(p for p in src.rglob("*") if p.is_file()):
        rel = f.relative_to(src).as_posix()
        if f.name.lower() in JUNK or "__MACOSX" in rel or f.name == "pack.meta.json": continue
        if include and not any(fnmatch.fnmatch(rel.lower(), g.lower()) or fnmatch.fnmatch(f.name.lower(), g.lower()) for g in include): continue
        if any(fnmatch.fnmatch(rel.lower(), g.lower()) for g in exclude): continue
        files[rel] = f
    return files


def do_add(src, pack, me, include=(), exclude=(), append=False, replace=False, force=False, dry=False):
    pack = re.sub(r"[^A-Za-z0-9._-]+", "_", pack).strip("_")
    P = packs(); d = ASSETS / pack; files = collect(src, include, exclude)
    if not files: print("nothing to add (empty after filters)"); return 2
    total = sum(f.stat().st_size for f in files.values())
    if total > BIG_PACK and not force:
        print(f"{mb(total)} is large. Pick only needed files with --include '<glob>' (or --force)."); return 2
    if pack in P and not append:
        print(f"pack '{pack}' exists. Use --append to add files, or choose another --pack name."); return 2
    m = manifest(d) if pack in P else {"schemaVersion": 1, "packName": pack, "sourceUrl": me.get("source", ""),
        "createdAtIso": now(), "chunkMaxBytes": 972800, "encoding": "base64-concat", "files": []}
    have = {e["originalPath"]: e for e in m["files"]}
    known = real_locs(P); new, dups, skipped, conflicts = [], [], [], []
    for rel, f in files.items():
        raw = f.read_bytes(); h = sha(raw)
        if rel in have:
            if have[rel]["sha256"] == h: skipped.append(rel); continue
            if not replace: conflicts.append(rel); continue
        if known.get(h): dups.append((rel, known[h][0])); new.append((rel, raw, known[h][0])); continue
        known[h] = [f"{pack}/{rel}"]; new.append((rel, raw, None))
    if conflicts:
        print(f"CONFLICT same path, different content: {conflicts[:5]} -> rename the file or use --replace"); return 2
    if not any(x[2] is None for x in new):
        print(f"NOTHING NEW: all {len(files)} file(s) already in vault (same content). e.g. "
              + "; ".join(f"{r} == {l}" for r, l in dups[:4]) if dups else f"nothing new ({len(skipped)} identical files already in pack)")
        return 3
    print(f"{'DRY RUN: ' if dry else ''}pack {pack}: +{sum(1 for x in new if x[2] is None)} new, {len(dups)} duplicate(s) of existing content, {len(skipped)} unchanged")
    for r, l in dups[:8]: print(f"  dup  {r}  == {l}")
    if dry: return 0
    d.mkdir(parents=True, exist_ok=True)
    for rel, raw, dupe in new:
        if rel in have: drop_chunks(d, have[rel]); m["files"].remove(have[rel])
        m["files"].append(make_entry(d, rel, raw, dupe))
    m["files"].sort(key=lambda e: e["originalPath"]); m["sourceUrl"] = m.get("sourceUrl") or me.get("source", "")
    save_manifest(d, m)
    old = meta(d); old.update({k: v for k, v in me.items() if v}); jsave(d / "pack.meta.json", old)
    reindex(); print(f"OK -> assets/{pack}  ({mb(sum(len(x[1]) for x in new if x[2] is None))} stored)"); return 0


def resolve_src(s, tmp):
    if re.match(r"https?://", s):
        f = Path(tmp) / (os.path.basename(s.split("?")[0]) or "download.bin")
        req = urllib.request.Request(s, headers={"User-Agent": "assetkit/1.0 (game asset vault)"})
        with urllib.request.urlopen(req, timeout=120) as r, open(f, "wb") as o: shutil.copyfileobj(r, o)
        s = str(f)
    p = Path(s)
    if p.is_file() and p.suffix.lower() == ".zip":
        out = Path(tmp) / ("z_" + p.stem); out.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(p) as z:
            for i in z.infolist():
                t = (out / i.filename).resolve()
                if i.is_dir() or out.resolve() not in t.parents: continue
                t.parent.mkdir(parents=True, exist_ok=True); t.write_bytes(z.read(i))
        return out, p.stem
    if p.is_file():
        out = Path(tmp) / "f"; out.mkdir(exist_ok=True); shutil.copy(p, out / p.name); return out, p.stem
    if p.is_dir(): return p, p.name
    sys.exit(f"source not found: {s}")


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, check=True)


def cmd_add(a):
    with tempfile.TemporaryDirectory() as tmp:
        src, default = resolve_src(a.src, tmp)
        me = {"license": a.license, "source": a.source or (a.src if a.src.startswith("http") else ""),
              "tags": [t.strip() for t in (a.tags or "").split(",") if t.strip()], "description": a.desc or ""}
        rc = do_add(src, a.pack or default, me, a.include or (), a.exclude or (), a.append, a.replace, a.force, a.dry_run)
    if rc == 0 and a.push and not a.dry_run:
        git("add", "-A", "assets"); git("commit", "-m", f"asset: add {a.pack or default}")
        subprocess.run(["git", "pull", "--rebase", "--autostash"], cwd=ROOT); git("push")
    sys.exit(0 if rc in (0, 3) else rc)


def verify(P=None):
    P = P or packs(); errs = []
    for n, d in P.items():
        ref = set()
        for e in manifest(d)["files"]:
            ref.update(e["chunkPaths"])
            try: read_entry(n, e, P)
            except Exception as x: errs.append(f"{n}: {x}")
        for c in (d / "chunks").rglob("*.txt") if (d / "chunks").exists() else []:
            if c.relative_to(d).as_posix() not in ref: errs.append(f"{n}: orphan chunk {c.relative_to(d)}")
    return errs



def autometa(d):
    """Fill missing pack.meta.json fields (packs uploaded by the AssetSync app have none)."""
    me, m, ch = meta(d), manifest(d), False
    cats = sorted({e["category"] for e in m["files"]})
    if not me.get("tags"):
        me["tags"] = sorted(set([t for t in re.split(r"[^a-z0-9]+", d.name.lower()) if len(t) > 2] + cats)); ch = True
    if not me.get("source") and m.get("sourceUrl"): me["source"] = re.sub(r"\?.*$", "", m["sourceUrl"]); ch = True
    if not me.get("description"): me["description"] = f"{m['totalOriginalFiles']} files ({', '.join(cats)})"; ch = True
    if not me.get("license"):
        for e in m["files"]:
            if re.search(r"licen[sc]e", e["fileName"], re.I) and e["byteSize"] < 30000 and not e.get("dupeOf"):
                try: t = read_entry(d.name, e, packs()).decode("utf-8", "ignore").lower()
                except Exception: continue
                lic = ("NON-COMMERCIAL (do not use)" if re.search(r"non-?commercial", t) else "CC0" if re.search(r"cc0|creative commons zero|public domain", t)
                       else "CC-BY" if re.search(r"attribution|cc[- ]by", t) else "MIT" if "mit license" in t else "")
                if lic: me["license"] = lic + " (auto-detected, verify)"; ch = True; break
    if ch: jsave(d / "pack.meta.json", me)
    return ch


def restore_static(log):
    """Repo-owned helper files; the app re-uploads its own copies on every sync, so put ours back."""
    for src, dst in (("reassemble.py", "reassemble.py"), ("reassemble.sh", "reassemble.sh"), ("assets_README.md", "README.md")):
        s, t = ROOT / "tools" / "static" / src, ASSETS / dst
        if s.exists() and (not t.exists() or t.read_bytes() != s.read_bytes()):
            shutil.copyfile(s, t); log.append(f"restored assets/{dst}")


def cmd_guard(a):
    log = []
    # 1) ingest assets/_inbox (raw files/zips/folders dropped by AI or by you in the GitHub web UI)
    if INBOX.exists():
        for it in sorted(INBOX.iterdir()):
            if it.name.startswith(".") or it.name.lower() == "readme.md": continue
            with tempfile.TemporaryDirectory() as tmp:
                src, name = resolve_src(str(it), tmp)
                me = json.loads((it / "pack.meta.json").read_text()) if it.is_dir() and (it / "pack.meta.json").exists() else {}
                name = me.get("name") or (name if it.is_dir() or it.suffix.lower() == ".zip" else f"Inbox_{datetime.date.today():%Y%m%d}")
                rc = do_add(src, name, me, append=True, replace=True, force=True)
                log.append(f"inbox {it.name}: rc={rc}")
            shutil.rmtree(it) if it.is_dir() else it.unlink()
    # 2) duplicate guard (content hash). Registered locations are grandfathered.
    reload(); P = packs()
    reg = json.loads(REG.read_text())["hashes"] if REG.exists() else None
    cur = real_locs(P); removed = []
    if reg is None: log.append("bootstrap: registry created, existing files grandfathered")
    else:
        newseen = {}
        for n, d in P.items():
            m = manifest(d); ch = False
            for e in m["files"]:
                if e.get("dupeOf"): continue
                loc, h = f"{n}/{e['originalPath']}", e["sha256"]
                if loc in reg.get(h, []): continue
                keep = [l for l in reg.get(h, []) if l in cur.get(h, []) and l != loc] or ([newseen[h]] if h in newseen else [])
                if keep:
                    drop_chunks(d, e); e.update(chunkCount=0, chunkPaths=[], dupeOf=keep[0]); ch = True
                    removed.append(f"{loc} == {keep[0]}")
                else: newseen[h] = loc
            if ch:
                if all(e.get("dupeOf") for e in m["files"]):
                    shutil.rmtree(d); removed.append(f"pack {n} deleted (100% duplicate content)"); continue
                save_manifest(d, m)
    reload(); P = packs()
    # 3) integrity + orphans (orphans that are copies of real chunks are deleted)
    for n, d in P.items():
        if autometa(d): log.append(f"meta filled: {n}")
    restore_static(log)
    errs = verify(P)
    refc = {hashlib.sha256((P[n] / c).read_bytes()).hexdigest() for n, d in P.items() for e in manifest(d)["files"] for c in e["chunkPaths"]}
    for x in list(errs):
        if "orphan chunk" in x:
            n, _, c = x.partition(": orphan chunk "); f = P[n] / c
            if hashlib.sha256(f.read_bytes()).hexdigest() in refc: f.unlink(); errs.remove(x); removed.append(f"orphan {n}/{c}")
    reindex()
    print("\n".join(log + [f"REMOVED DUPLICATE: {r}" for r in removed] + [f"ERROR: {e}" for e in errs]) or "clean: no duplicates")
    sys.exit(1 if errs else 0)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    s = ap.add_subparsers(dest="cmd", required=True)
    s.add_parser("list").set_defaults(f=cmd_list)
    p = s.add_parser("search"); p.add_argument("words", nargs="+"); p.add_argument("-n", type=int, default=30); p.add_argument("--type"); p.set_defaults(f=cmd_search)
    p = s.add_parser("get"); p.add_argument("pack"); p.add_argument("globs", nargs="+"); p.add_argument("-o", "--out", required=True); p.add_argument("--flat", action="store_true"); p.set_defaults(f=cmd_get)
    p = s.add_parser("add"); p.add_argument("src"); p.add_argument("--pack"); p.add_argument("--license", default="")
    p.add_argument("--source", default=""); p.add_argument("--tags"); p.add_argument("--desc"); p.add_argument("--include", action="append")
    p.add_argument("--exclude", action="append"); p.add_argument("--append", action="store_true"); p.add_argument("--replace", action="store_true")
    p.add_argument("--force", action="store_true"); p.add_argument("--dry-run", action="store_true"); p.add_argument("--push", action="store_true"); p.set_defaults(f=cmd_add)
    s.add_parser("guard").set_defaults(f=cmd_guard)
    s.add_parser("verify").set_defaults(f=lambda a: (lambda e: (print("\n".join(e) or "all files verified"), sys.exit(1 if e else 0)))(verify()))
    s.add_parser("index").set_defaults(f=lambda a: reindex())
    a = ap.parse_args(); a.f(a)


if __name__ == "__main__":
    main()
