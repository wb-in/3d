# Aetheria 3D: Shattered Crown

[![Android CI Build](https://github.com/wb-in/3d/actions/workflows/android-build.yml/badge.svg)](https://github.com/wb-in/3d/actions/workflows/android-build.yml)
[![Version](https://img.shields.io/badge/version-1.0.0-gold.svg)](CHANGELOG.md)
[![Android](https://img.shields.io/badge/Android-10%2B%20(minSdk%2024)-3DDC84.svg)](games/aetheria-chronicles/app/build.gradle.kts)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**Aetheria 3D: Shattered Crown** is a production-grade, native Android 3D Action RPG built with **Kotlin**, **Jetpack Compose (Material 3)**, and **Google Filament (`1.82.0`)** physically-based rendering, powered by the CC0/open-source 3D models and OGG audio from this repository's Asset Vault.

Engineered specifically to run **butter-smooth on Android 10+ devices with 4–6 GB RAM**, featuring an adaptive **Dynamic FPS & Dynamic Resolution Governor**, pooled GLB GPU buffers, and zero-lag native OGG audio.

---

## Key Game Features

- **Native Google Filament 3D PBR Engine**: Real-time `.glb` skeletal animations, 3-band spherical harmonics IBL sky lighting, warm sanctuary campfire point lighting, and atmospheric fog.
- **Three Playable Champions**:
  - **Valeria** (*Crown Shieldmaiden*) — High vitality & sweeping melee arcs (`Sunfire Cleave`)
  - **Lyra** (*Arcane Warden*) — High burst damage & rapid skill cooldown (`Aether Nova`)
  - **Kaelen** (*Valley Pathfinder*) — Fastest footwork & agile dodge rolls (`Tempest Surge`)
- **Five Escalating Waves + Apex Boss**: Fight Thorn Spiders, Risen Sentinels, Venomfang Snakes, Dusk Wraiths, Hollow Pumpkins, Shadow Raptors, and **Rex of the Shattered Valley** (Wave 5 Boss).
- **Interactive Sanctuary Valley**:
  - Stand near the **Sanctuary Campfire** to regenerate HP & stamina.
  - Touch the **Obelisk Shrine** for a +35% Power & Speed blessing.
  - Collect **Aether Crystals** and upgrade weapons/vitality/boots/cooldowns in the **Sanctuary Forge**.
- **Anti-Lag Dynamic FPS & Resolution Governor**:
  - Automatically adapts GPU render scale (`55%–100%`), shadow/FXAA toggles, and target FPS (`30 / 45 / 60` or `Auto`) based on rolling frame times and device RAM.
  - Optional live Performance HUD (`FPS | Frame ms | Res % | RAM MB`).
- **Offline-First & Zero Network Dependency**: All 3D `.glb` models and `.ogg` audio files are bundled inside the APK (`9.6 MB` compressed-free assets).

---

## Getting the APKs (GitHub Actions)

Every push to `main` or manual run of **Android Build (Debug & Release APK)** automatically runs unit/Robolectric tests and builds **both Debug and Release APKs**:

1. Open the **Actions** tab on GitHub -> **Android Build (Debug & Release APK)**.
2. Click the latest workflow run.
3. Scroll to **Artifacts** to download:
   - `aetheria-3d-debug-apk` (`app-debug.apk`)
   - `aetheria-3d-release-apk` (`app-release.apk`)

For step-by-step instructions on setting up your **permanent signing key** (never random keys!), see **[docs/KEYSTORE_SETUP.md](docs/KEYSTORE_SETUP.md)** and **[docs/GITHUB_WORKFLOW_GUIDE.md](docs/GITHUB_WORKFLOW_GUIDE.md)**.

---

## Local Build Instructions

```bash
cd games/aetheria-chronicles
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Debug APK output: `games/aetheria-chronicles/app/build/outputs/apk/debug/app-debug.apk`

---

## Repository Structure

| Path | Description |
|---|---|
| `games/aetheria-chronicles/` | Complete Android Studio / Gradle Kotlin + Jetpack Compose + Filament 3D game |
| `.github/workflows/android-build.yml` | CI/CD workflow that tests and builds Debug & Release APKs |
| `docs/` | Keystore setup, GitHub Actions guide, and technical architecture docs |
| `assets/` | Chunked 3D & audio asset vault (`INDEX.md`) |
| `tools/assetkit.py` | Search, extract, add, and deduplicate vault assets |
| `skills/` | Game architecture & asset workflow playbooks |
| `CREDITS.md` | Full attribution & license log for all 3D models, audio, fonts, and libraries |
| `LICENSE` | MIT License (Tamal Mitra) |
| `CHANGELOG.md` | Semantic version release history |
