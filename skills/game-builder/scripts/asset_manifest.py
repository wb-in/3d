#!/usr/bin/env python3
"""
asset_manifest.py: license-aware asset manifest, downloader and credits generator.

Stdlib only (Python 3.8+). It enforces the asset protocol from
references/assets-sourcing-licensing.md:

  * every asset needs a creator, an HTTPS source page, an authorized HTTPS
    direct-file URL and a recorded licence;
  * a human/agent must record that the REAL source page was opened and the
    licence checked ("review") before anything is downloaded;
  * unknown / non-commercial licences are blocked, share-alike / GPL / other
    licences need an explicit review note;
  * downloads are HTTPS-only (redirects too), atomic, size-capped and
    checksummed (SHA-256), with a per-file provenance record;
  * CREDITS.md is generated from the manifest.

This is operational hygiene, NOT legal advice or automatic licence
verification. The tool cannot read a licence for you; `review` records that
YOU did.

Usage:
  asset_manifest.py init
  asset_manifest.py add --name "Tileset" --kind "2D sprites" --author "Kenney" \
        --license "CC0" --source-page https://kenney.nl/assets/x \
        --download-url https://kenney.nl/media/pages/x.zip [--reviewed --note "..."]
  asset_manifest.py import candidates.json [--select 0,2]
  asset_manifest.py review <id> --note "Opened page; CC0 stated under the download button"
  asset_manifest.py validate
  asset_manifest.py fetch [--root assets] [--max-mb 200]
  asset_manifest.py credits [--out CREDITS.md]
  asset_manifest.py list
"""
import argparse
import datetime as dt
import hashlib
import json
import os
import re
import sys
import tempfile
import urllib.error
import urllib.parse
import urllib.request

DEFAULT_MANIFEST = "asset-manifest.json"
UA = "game-builder-asset-manifest/1.0"


# ----------------------------------------------------------------- helpers
def slugify(value, maxlen=60):
    s = re.sub(r"[^a-z0-9]+", "-", value.lower()).strip("-")
    return (s[:maxlen] or "asset")


def safe_filename(value, maxlen=100):
    s = re.sub(r"[^a-zA-Z0-9._-]+", "-", value.strip())
    s = re.sub(r"\.{2,}", ".", s).strip("-.")
    return (s[:maxlen] or "asset.bin")


def now_iso():
    return dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def load(path):
    if not os.path.exists(path):
        sys.exit(f"Manifest not found: {path}. Run `asset_manifest.py init` first.")
    with open(path, "r", encoding="utf-8") as f:
        data = json.load(f)
    data.setdefault("assets", [])
    return data


def save(path, data):
    d = os.path.dirname(os.path.abspath(path))
    os.makedirs(d, exist_ok=True)
    fd, tmp = tempfile.mkstemp(dir=d, prefix=".manifest-", suffix=".tmp")
    with os.fdopen(fd, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")
    os.replace(tmp, path)  # atomic


# ------------------------------------------------------- licence classification
def classify_license(lic):
    """Return (status, note). status in {'ok','ok-attribution','review','blocked'}."""
    l = (lic or "").strip().lower()
    if not l or "unknown" in l or "needs review" in l:
        return "blocked", "Licence unknown: resolve before release"
    if re.search(r"\bnc\b|non[- ]?commercial|by-nc", l):
        return "blocked", "Non-commercial licence: blocks commercial release"
    if re.search(r"\bnd\b|no[- ]?deriv|by-nd", l):
        return "review", "No-derivatives: cannot modify/convert/recolor; confirm usage fits"
    if re.search(r"\bsa\b|share[- ]?alike|by-sa|gpl|agpl|lgpl|copyleft", l):
        return "review", "Share-alike / copyleft: needs compatibility review with your game's licence"
    if "cc0" in l or "public domain" in l or re.search(r"\bpdm\b", l):
        return "ok", "Public domain / CC0 (still keep provenance)"
    if re.search(r"\bcc[- ]?by\b|\bby\b|attribution", l):
        return "ok-attribution", "Attribution required: credit must ship with the game"
    return "review", "Other / custom licence: read the actual terms on the source page"


def block_reasons(item, for_fetch=True):
    r = []
    if not item.get("name", "").strip():
        r.append("name required")
    if not item.get("author", "").strip():
        r.append("creator required")
    if not str(item.get("sourcePage", "")).startswith("https://"):
        r.append("HTTPS source page required")
    if for_fetch and not str(item.get("downloadUrl", "")).startswith("https://"):
        r.append("authorized HTTPS direct file URL required")
    status, note = classify_license(item.get("license", ""))
    if status == "blocked":
        r.append(note)
    if not item.get("reviewed"):  # applies to BOTH the fetch gate and the release gate
        r.append("not reviewed: open the real source page, confirm the licence, then run `review`")
    if status == "review" and item.get("reviewed") and len(item.get("reviewNote", "").strip()) < 25:
        r.append("licence needs a real review note (25+ chars) explaining why it is compatible with this game")
    return r


# ------------------------------------------------------------------- commands
def cmd_init(a):
    if os.path.exists(a.manifest):
        print(f"Manifest already exists: {a.manifest}")
    else:
        save(a.manifest, {"version": 1, "created": now_iso(), "assets": []})
        print(f"Created {a.manifest}")
    for sub in ("raw", "licenses"):
        os.makedirs(os.path.join(a.root, sub), exist_ok=True)
    print(f"Directories ready under {a.root}/ (raw, licenses)")


def new_item(a):
    return {
        "id": slugify(a.name),
        "name": a.name,
        "kind": a.kind,
        "author": a.author or "",
        "license": a.license or "Unknown / needs review",
        "sourcePage": a.source_page or "",
        "downloadUrl": a.download_url or "",
        "filename": a.filename or "",
        "attribution": a.attribution or "",
        "notes": a.notes or "",
        "reviewed": bool(a.reviewed),
        "reviewNote": a.note or "",
        "retrieved": None,
        "sha256": None,
    }


def cmd_add(a):
    data = load(a.manifest)
    item = new_item(a)
    if a.reviewed and not item["reviewNote"]:
        sys.exit("--reviewed requires --note describing what you verified on the source page.")
    if any(x["id"] == item["id"] for x in data["assets"]):
        sys.exit(f"Asset id already exists: {item['id']} (use a different --name)")
    if not item["filename"] and item["downloadUrl"]:
        item["filename"] = safe_filename(os.path.basename(urllib.parse.urlparse(item["downloadUrl"]).path) or item["name"])
    data["assets"].append(item)
    save(a.manifest, data)
    status, note = classify_license(item["license"])
    print(f"Added {item['id']}  [{status}] {note}")
    if not item["reviewed"]:
        print("  Next: open the source page, then `review` it before fetching.")


def cmd_import(a):
    data = load(a.manifest)
    with open(a.file, "r", encoding="utf-8") as f:
        cands = json.load(f)
    if isinstance(cands, dict):
        cands = cands.get("results", cands.get("assets", []))
    sel = None
    if a.select:
        sel = {int(x) for x in a.select.split(",") if x.strip()}
    added = 0
    for i, c in enumerate(cands):
        if sel is not None and i not in sel:
            continue
        item = {
            "id": slugify(c.get("name") or c.get("title") or f"asset-{i}"),
            "name": c.get("name") or c.get("title") or f"asset-{i}",
            "kind": c.get("kind", "unspecified"),
            "author": c.get("author") or c.get("creator") or "",
            "license": c.get("license") or "Unknown / needs review",
            "sourcePage": c.get("sourcePage") or c.get("source") or "",
            "downloadUrl": c.get("downloadUrl") or c.get("url") or "",
            "filename": c.get("filename") or "",
            "attribution": c.get("attribution") or "",
            "notes": c.get("notes") or "",
            "reviewed": False,  # imports are NEVER pre-reviewed
            "reviewNote": "",
            "retrieved": None,
            "sha256": None,
        }
        if any(x["id"] == item["id"] for x in data["assets"]):
            print(f"skip (exists): {item['id']}")
            continue
        if not item["filename"] and item["downloadUrl"]:
            item["filename"] = safe_filename(os.path.basename(urllib.parse.urlparse(item["downloadUrl"]).path) or item["name"])
        data["assets"].append(item)
        added += 1
        print(f"imported: {item['id']}  licence={item['license']!r}  (NOT reviewed yet)")
    save(a.manifest, data)
    print(f"{added} asset(s) imported. Open each source page and run `review` before fetching.")


def cmd_review(a):
    data = load(a.manifest)
    for it in data["assets"]:
        if it["id"] == a.id:
            if not a.note.strip():
                sys.exit("--note is required: state what you verified on the source page.")
            if a.license:
                it["license"] = a.license
            it["reviewed"] = True
            it["reviewNote"] = a.note
            it["reviewedAt"] = now_iso()
            save(a.manifest, data)
            status, note = classify_license(it["license"])
            print(f"Reviewed {a.id}: licence={it['license']!r} -> [{status}] {note}")
            return
    sys.exit(f"No such asset id: {a.id}")


def cmd_list(a):
    data = load(a.manifest)
    if not data["assets"]:
        print("(empty manifest)")
    for it in data["assets"]:
        status, _ = classify_license(it["license"])
        flag = "reviewed" if it.get("reviewed") else "UNREVIEWED"
        got = "fetched" if it.get("sha256") else "not fetched"
        print(f"{it['id']:<32} {it['license'][:22]:<22} [{status}] {flag}, {got}")


def cmd_validate(a):
    data = load(a.manifest)
    bad = 0
    for it in data["assets"]:
        reasons = block_reasons(it, for_fetch=a.for_fetch)
        status, note = classify_license(it["license"])
        if reasons:
            bad += 1
            print(f"✗ {it['id']}  ({status})")
            for r in reasons:
                print(f"    - {r}")
        else:
            print(f"✓ {it['id']}  ({status}: {note})")
    print(f"\n{len(data['assets']) - bad}/{len(data['assets'])} assets pass" + (" (fetch gate)" if a.for_fetch else " (release gate)"))
    sys.exit(1 if bad else 0)


class HttpsOnlyRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        if not newurl.lower().startswith("https://"):
            raise urllib.error.URLError(f"Blocked redirect to non-HTTPS URL: {newurl}")
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def download(url, dest, max_bytes):
    if not url.lower().startswith("https://"):
        raise ValueError(f"Blocked non-HTTPS URL: {url}")
    opener = urllib.request.build_opener(HttpsOnlyRedirect())
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    h = hashlib.sha256()
    part = dest + ".part"
    total = 0
    with opener.open(req, timeout=60) as resp, open(part, "wb") as out:
        while True:
            chunk = resp.read(1 << 16)
            if not chunk:
                break
            total += len(chunk)
            if total > max_bytes:
                out.close()
                os.remove(part)
                raise ValueError(f"Download exceeds size cap ({max_bytes // (1 << 20)} MB)")
            h.update(chunk)
            out.write(chunk)
    os.replace(part, dest)
    return h.hexdigest(), total


def cmd_fetch(a):
    data = load(a.manifest)
    raw = os.path.join(a.root, "raw")
    lic = os.path.join(a.root, "licenses")
    os.makedirs(raw, exist_ok=True)
    os.makedirs(lic, exist_ok=True)
    ok = skipped = failed = 0
    for it in data["assets"]:
        reasons = block_reasons(it, for_fetch=True)
        if reasons:
            skipped += 1
            print(f"⊘ skip {it['id']}: {'; '.join(reasons)}")
            continue
        name = safe_filename(it.get("filename") or it["name"])
        dest = os.path.join(raw, name)
        try:
            digest, size = download(it["downloadUrl"], dest, a.max_mb * (1 << 20))
        except Exception as e:  # network errors are reported, never hidden
            failed += 1
            print(f"✗ fail {it['id']}: {e}")
            continue
        it["sha256"] = digest
        it["retrieved"] = now_iso()
        it["filename"] = name
        status, note = classify_license(it["license"])
        record = "\n".join([
            f"Name: {it['name']}", f"Kind: {it['kind']}", f"Creator: {it['author']}",
            f"License: {it['license']} [{status}] {note}",
            f"Source page: {it['sourcePage']}", f"Direct file: {it['downloadUrl']}",
            f"Attribution: {it.get('attribution') or '(none supplied)'}",
            f"Review note: {it.get('reviewNote')}", f"Retrieved: {it['retrieved']}",
            f"SHA-256: {digest}", f"Size: {size} bytes", "",
            "Recorded by asset_manifest.py. Provenance record, not legal advice.", ""])
        with open(os.path.join(lic, name + ".source.txt"), "w", encoding="utf-8") as f:
            f.write(record)
        ok += 1
        print(f"✓ {it['id']} -> {dest}  sha256={digest[:12]}…  {size} bytes")
    save(a.manifest, data)
    print(f"\nfetched={ok} skipped={skipped} failed={failed}")
    print("Reminder: validate file type/content before importing into the project; keep the licence records.")
    sys.exit(1 if failed else 0)


def cmd_credits(a):
    data = load(a.manifest)
    lines = ["# Third-party asset credits", "",
             f"Generated {now_iso()}. This is a provenance record, not legal advice or automatic licence verification.", ""]
    problems = 0
    for it in data["assets"]:
        status, note = classify_license(it["license"])
        if not it.get("author"):
            problems += 1
        lines += [f"## {it['name']}",
                  f"- Type: {it.get('kind', '')}",
                  f"- Creator: {it.get('author') or 'NOT RECORDED: resolve before release'}",
                  f"- License: {it['license']}  ({note})",
                  f"- Source: {it.get('sourcePage') or 'NOT RECORDED'}",
                  f"- Retrieved: {it.get('retrieved') or 'not yet fetched'}"]
        if it.get("sha256"):
            lines.append(f"- SHA-256: `{it['sha256']}`")
        if status == "ok-attribution" or it.get("attribution"):
            lines.append(f"- Required attribution: {it.get('attribution') or 'Credit the creator and link the licence (CC BY)'}")
        if it.get("notes"):
            lines.append(f"- Notes: {it['notes']}")
        lines.append("")
    with open(a.out, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))
    print(f"Wrote {a.out} ({len(data['assets'])} assets" + (f", {problems} missing creator" if problems else "") + ")")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--manifest", default=DEFAULT_MANIFEST)
    p.add_argument("--root", default="assets", help="asset root (raw/ and licenses/ live here)")
    sp = p.add_subparsers(dest="cmd", required=True)

    sp.add_parser("init").set_defaults(fn=cmd_init)

    s = sp.add_parser("add")
    for k in ("name", "kind", "author", "license", "filename", "attribution", "notes", "note"):
        s.add_argument(f"--{k}", default=None if k != "kind" else "unspecified")
    s.add_argument("--source-page", default="")
    s.add_argument("--download-url", default="")
    s.add_argument("--reviewed", action="store_true")
    s.set_defaults(fn=cmd_add)

    s = sp.add_parser("import")
    s.add_argument("file")
    s.add_argument("--select", help="comma-separated candidate indexes")
    s.set_defaults(fn=cmd_import)

    s = sp.add_parser("review")
    s.add_argument("id")
    s.add_argument("--note", required=True)
    s.add_argument("--license", help="correct the recorded licence if the page says otherwise")
    s.set_defaults(fn=cmd_review)

    sp.add_parser("list").set_defaults(fn=cmd_list)

    s = sp.add_parser("validate")
    s.add_argument("--for-fetch", action="store_true", help="apply the stricter pre-download gate")
    s.set_defaults(fn=cmd_validate)

    s = sp.add_parser("fetch")
    s.add_argument("--max-mb", type=int, default=200)
    s.set_defaults(fn=cmd_fetch)

    s = sp.add_parser("credits")
    s.add_argument("--out", default="CREDITS.md")
    s.set_defaults(fn=cmd_credits)

    a = p.parse_args()
    a.fn(a)


if __name__ == "__main__":
    try:  # exit quietly when output is piped into `head` etc.
        import signal
        signal.signal(signal.SIGPIPE, signal.SIG_DFL)
    except (ImportError, AttributeError, ValueError):
        pass  # e.g. Windows has no SIGPIPE
    main()
