#!/usr/bin/env python3
"""Restore WHOLE packs to disk. Prefer `python3 tools/assetkit.py get <Pack> "<glob>" -o <dir>` for just the files you need.
  python3 assets/reassemble.py --root assets --out ./game_assets          # all packs
  python3 assets/reassemble.py --pack assets/<Pack> --out ./game_assets   # one pack"""
import argparse, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "tools"))
import assetkit as A

ap = argparse.ArgumentParser(); ap.add_argument("--root", default=None); ap.add_argument("--pack", default=None)
ap.add_argument("--out", default="./reconstructed_assets"); a = ap.parse_args()
P = A.packs()
names = [Path(a.pack).name] if a.pack else list(P)
for n in names:
    if n not in P: sys.exit(f"unknown pack: {n}")
    for e in A.manifest(P[n])["files"]:
        dest = (Path(a.out) / n / e["originalPath"]).resolve()
        if Path(a.out).resolve() not in dest.parents: sys.exit(f"unsafe path blocked: {e['originalPath']}")
        dest.parent.mkdir(parents=True, exist_ok=True); dest.write_bytes(A.read_entry(n, e, P))
    print(f"[assetkit] restored {n} -> {Path(a.out) / n}")
