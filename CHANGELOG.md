# Changelog

All notable changes to **Aetheria 3D: Shattered Crown** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-18

### Added
- Initial production release of **Aetheria 3D: Shattered Crown** (`versionCode = 1`, `versionName = "1.0.0"`).
- Native Google Filament `1.82.0` 3D PBR rendering engine with pooled GLB assets and skeletal animation playback.
- O(1) bilinear `TerrainHeightSampler` parsed directly from `terrain_world.glb`.
- Three playable hero classes (`Valeria`, `Lyra`, `Kaelen`) and 7 animated monster species including the Wave 5 `Trex` Boss.
- Sanctuary mechanics: Campfire healing aura, Obelisk Shrine buff, Aether Crystal pickups, and Sanctuary Forge gold upgrades.
- Adaptive `PerformanceGovernor` with Dynamic Resolution Scaling (`55%–100%`) and Dynamic FPS pacing (`30 / 45 / 60 / Auto`) tuned for Android 10+ 4–6 GB RAM devices.
- Native `SoundPool` + `MediaPlayer` audio engine using CC0 OGG sound effects and forest/night ambient loops.
- Jetpack Compose Material 3 UI with custom bundled typography (`Cinzel`, `Plus Jakarta Sans`, `JetBrains Mono`), virtual thumbstick, touch-drag orbit camera, and DataStore persistence.
- GitHub Actions CI/CD workflow building Debug & Release APKs plus full documentation (`docs/KEYSTORE_SETUP.md`, `docs/GITHUB_WORKFLOW_GUIDE.md`, `docs/ARCHITECTURE.md`).
