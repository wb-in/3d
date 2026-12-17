# assets/ — chunked asset vault (auto-managed)

- **Find:** `assets/INDEX.md` (table) or `python3 tools/assetkit.py search <words>`
- **Use:** `python3 tools/assetkit.py get <Pack> "<glob>" -o games/<game>/assets --flat`
- **Add:** `python3 tools/assetkit.py add <dir|zip|url> --pack <Name> --license CC0 --source <url> --push`  — or drop files in `_inbox/`
- **Duplicates:** compared by SHA-256 of file content (name is irrelevant). GitHub workflow `asset-guard` deletes newcomers that already exist.
- Layout: `<Pack>/manifest.json · pack.meta.json · README_AI.md · chunks/**.partNNNN.txt` (base64, <1 MB each). `_index/hashes.json` = hash registry. Don't edit by hand.
- Restore a whole pack (rarely needed): `python3 assets/reassemble.py --pack assets/<Pack> --out ./out`
