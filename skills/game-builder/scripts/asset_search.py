#!/usr/bin/env python3
"""
asset_search.py: find candidate free game assets from sources that have real APIs.

Stdlib only (Python 3.8+). Needs outbound HTTPS to the provider.

IMPORTANT: results are *candidates*, never permission. Open every `sourcePage`
and confirm the licence yourself, then record it with asset_manifest.py
(`import` -> `review` -> `fetch`). The licence shown here is the provider's
metadata, which can be wrong or incomplete.

Commands:
  asset_search.py openverse "pixel art tileset" [--type images|audio] [--license cc0|safe] [--limit 12] [--json]
  asset_search.py polyhaven [--type textures|models|hdris] [--query brick] [--limit 20] [--json]
  asset_search.py polyhaven-files <asset_id>        # list direct file URLs for one Poly Haven asset
  asset_search.py sources ["query"]                 # manual-search directory (Kenney, OpenGameArt, Freesound, itch.io, Quaternius)

Examples:
  asset_search.py openverse "forest ambience" --type audio --license cc0 --json > cand.json
  asset_manifest.py import cand.json --select 0,3
"""
import argparse
import json
import sys
import urllib.error
import urllib.parse
import urllib.request

UA = "game-builder-asset-search/1.0"
TIMEOUT = 20


def get_json(url):
    if not url.startswith("https://"):
        raise ValueError("HTTPS only")
    req = urllib.request.Request(url, headers={"Accept": "application/json", "User-Agent": UA})
    with urllib.request.urlopen(req, timeout=TIMEOUT) as r:
        return json.loads(r.read().decode("utf-8"))


def openverse_url(query, kind, license_mode, limit):
    lic = "cc0,pdm" if license_mode == "cc0" else "cc0,pdm,by"
    return ("https://api.openverse.org/v1/{kind}/?q={q}&license={lic}&page_size={n}&mature=false"
            .format(kind="audio" if kind == "audio" else "images", q=urllib.parse.quote(query[:100]),
                    lic=lic, n=max(1, min(limit, 50))))


def normalize_openverse(results, kind):
    out = []
    for r in results:
        lic = (r.get("license") or "").upper()
        if r.get("license_version"):
            lic += " " + r["license_version"]
        creator = r.get("creator") or ""
        title = r.get("title") or "Untitled"
        out.append({
            "name": title,
            "kind": "audio" if kind == "audio" else "2D image",
            "author": creator,
            "license": lic or "Unknown / needs review",
            "sourcePage": r.get("foreign_landing_url") or "",
            "downloadUrl": r.get("url") or "",
            "attribution": f'"{title}" by {creator or "unknown"} ({lic}); source: {r.get("foreign_landing_url") or "n/a"}',
            "notes": "provider=openverse; filetype=%s%s" % (r.get("filetype") or "?",
                      f"; duration={r['duration']}ms" if r.get("duration") else ""),
        })
    return out


def normalize_polyhaven(catalog, query, kind_label, limit):
    q = (query or "").lower().strip()
    out = []
    for aid, meta in catalog.items():
        hay = " ".join([aid, meta.get("name", "")] + list(meta.get("categories", [])) + list(meta.get("tags", []))).lower()
        if q and q not in hay:
            continue
        out.append({
            "name": meta.get("name", aid),
            "kind": kind_label,
            "author": ", ".join((meta.get("authors") or {}).keys()) or "Poly Haven contributors",
            "license": "CC0",
            "sourcePage": f"https://polyhaven.com/a/{aid}",
            "downloadUrl": "",  # fill from `polyhaven-files <id>` after opening the page
            "attribution": "",
            "notes": f"provider=polyhaven; id={aid}; categories={','.join(meta.get('categories', []))}",
        })
        if len(out) >= limit:
            break
    return out


def collect_urls(node, path=()):
    """Flatten Poly Haven /files tree into (path, url, size) tuples."""
    res = []
    if isinstance(node, dict):
        if "url" in node and isinstance(node["url"], str):
            res.append(("/".join(path), node["url"], node.get("size")))
        for k, v in node.items():
            if isinstance(v, (dict, list)):
                res += collect_urls(v, path + (str(k),))
    elif isinstance(node, list):
        for i, v in enumerate(node):
            res += collect_urls(v, path + (str(i),))
    return res


MANUAL_SOURCES = [
    ("Kenney", "CC0 library", "2D, 3D, UI, audio", "https://kenney.nl/assets", "https://kenney.nl/support", "https://kenney.nl/assets?q={q}"),
    ("Poly Haven", "CC0 library", "models, textures, HDRIs", "https://polyhaven.com/", "https://polyhaven.com/license", "https://polyhaven.com/all?s={q}"),
    ("OpenGameArt", "mixed per item", "2D, 3D, music, SFX", "https://opengameart.org/", "https://opengameart.org/content/faq", "https://opengameart.org/art-search?keys={q}"),
    ("Freesound", "mixed per item", "SFX, ambience", "https://freesound.org/", "https://freesound.org/help/tos_web/", "https://freesound.org/search/?q={q}"),
    ("itch.io assets", "mixed per item", "packs, fonts, tools", "https://itch.io/game-assets", "https://itch.io/docs/legal/terms", "https://itch.io/game-assets/free?q={q}"),
    ("Quaternius", "CC0 / QAL", "low-poly animated 3D packs", "https://quaternius.com/", "https://quaternius.com/faq", "https://quaternius.com/"),
]


def print_table(items):
    for i, it in enumerate(items):
        print(f"[{i}] {it['name'][:60]}")
        print(f"     by {it['author'] or '?'}  |  {it['license']}")
        print(f"     page: {it['sourcePage']}")
        if it["downloadUrl"]:
            print(f"     file: {it['downloadUrl']}")
    print(f"\n{len(items)} candidate(s). Open each page, verify the licence, then: asset_manifest.py import <file.json> --select ...")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sp = p.add_subparsers(dest="cmd", required=True)

    s = sp.add_parser("openverse")
    s.add_argument("query")
    s.add_argument("--type", choices=["images", "audio"], default="images")
    s.add_argument("--license", choices=["cc0", "safe"], default="cc0",
                   help="cc0 = CC0/public domain only; safe = also CC BY (attribution required)")
    s.add_argument("--limit", type=int, default=12)
    s.add_argument("--json", action="store_true")

    s = sp.add_parser("polyhaven")
    s.add_argument("--type", choices=["textures", "models", "hdris"], default="textures")
    s.add_argument("--query", default="")
    s.add_argument("--limit", type=int, default=20)
    s.add_argument("--json", action="store_true")

    s = sp.add_parser("polyhaven-files")
    s.add_argument("asset_id")

    s = sp.add_parser("sources")
    s.add_argument("query", nargs="?", default="")

    a = p.parse_args()
    try:
        if a.cmd == "openverse":
            data = get_json(openverse_url(a.query, a.type, a.license, a.limit))
            items = normalize_openverse(data.get("results", []), a.type)
        elif a.cmd == "polyhaven":
            data = get_json("https://api.polyhaven.com/assets?t=" + a.type)
            items = normalize_polyhaven(data, a.query, {"textures": "texture", "models": "3D model", "hdris": "HDRI"}[a.type], a.limit)
        elif a.cmd == "polyhaven-files":
            tree = get_json("https://api.polyhaven.com/files/" + urllib.parse.quote(a.asset_id))
            for path, url, size in collect_urls(tree):
                print(f"{path}\t{url}\t{size or ''}")
            return
        else:  # sources
            q = urllib.parse.quote_plus(a.query)
            for name, lic, best, site, terms, search in MANUAL_SOURCES:
                print(f"{name}  ({lic}; best for: {best})\n  site:   {site}\n  terms:  {terms}\n  search: {search.format(q=q)}\n")
            print("These have no safe public download API here: open the item page, read the licence, then record the direct file URL manually with asset_manifest.py add.")
            return
    except (urllib.error.URLError, TimeoutError, ValueError, json.JSONDecodeError) as e:
        sys.exit(f"Request failed: {e}\n(If the network is restricted, use `sources` for manual search links.)")

    if getattr(a, "json", False):
        json.dump(items, sys.stdout, indent=2, ensure_ascii=False)
        print()
    else:
        print_table(items)


if __name__ == "__main__":
    try:  # exit quietly when output is piped into `head` etc.
        import signal
        signal.signal(signal.SIGPIPE, signal.SIG_DFL)
    except (ImportError, AttributeError, ValueError):
        pass  # e.g. Windows has no SIGPIPE
    main()
