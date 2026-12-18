# Contributing to Aetheria 3D

Thank you for contributing! Please follow these guidelines to keep the repository clean, reproducible, and release-ready.

## Branch & Commit Workflow

1. Create a feature branch from `main` (e.g., `feat/wave-six-boss`, `fix/camera-smoothing`).
2. Use clear commit messages (`feat: ...`, `fix: ...`, `docs: ...`, `ci: ...`).
3. Keep `games/aetheria-chronicles/app/build.gradle.kts` `versionCode` and `versionName` synchronized with `CHANGELOG.md` for releases.

## Testing Before Pushing

```bash
cd games/aetheria-chronicles
./gradlew :app:testDebugUnitTest
./gradlew :app:compileDebugKotlin
```

## Asset Vault Rules

- Never hand-edit `assets/**/manifest.json`, `assets/INDEX.md`, or `assets/ASSET_CATALOG.json`.
- Use `python3 tools/assetkit.py` to search, extract, or add new CC0/permissive assets.
- Always document new asset attributions in `CREDITS.md` and `games/aetheria-chronicles/CREDITS.md`.

## Security

- **NEVER** commit `.jks`, `.keystore`, `.env`, or GitHub Personal Access Tokens to the repository.
