# Inbox — drop raw assets here

Put loose files, a `.zip`, or a folder (`assets/_inbox/<PackName>/…`) here (also works from the GitHub web UI: *Add file → Upload files*).
The `asset-guard` bot will chunk them into a proper pack, delete anything already in the vault (same content, any name),
rebuild `assets/INDEX.md`, and empty this folder. Optional `<PackName>/pack.meta.json`:
`{"license":"CC0","source":"https://…","tags":["ui","2d"],"description":"…"}`
