# 3D / Game Studio Repo

AI-ready game workshop: asset vault + skills + starter template + automatic duplicate cleanup.

**How to use with any AI** (Claude, ChatGPT, Gemini, Cursor…): give it this repo and say, e.g.
> Read AGENTS.md, then make me a low-poly zombie survival game with a professional UI.

| Folder | What |
|---|---|
| `AGENTS.md` | the one file every AI reads first |
| `skills/` | 13 skills: `game-builder` master skill (75 expert playbooks) + design, 3D, 2D, UI, juice, audio, asset harvesting, QA — index in `skills/INDEX.md` |
| `assets/` | chunked asset vault + `INDEX.md` · drop raw files in `assets/_inbox/` |
| `tools/assetkit.py` | search / extract / add / dedupe assets |
| `templates/web-3d-starter/` | runnable three.js game starter with pro UI kit |
| `games/` | finished games |
| `.github/workflows/` | `asset-guard` (dedupe bot), `link-check` (weekly source-link check) |

Security: never put access tokens in chat, files or git remotes; use short-lived, repo-scoped tokens.
