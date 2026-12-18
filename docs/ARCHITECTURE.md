# Technical Architecture — Aetheria 3D

## Stack Overview
- **Language**: Kotlin 2.4 (`minSdk = 24`, `targetSdk = 37`, Android 10+ optimized)
- **3D Rendering**: Google Filament `1.82.0` (`filament-android`, `gltfio-android`, `filament-utils-android`)
- **UI & HUD**: Jetpack Compose Material 3 + custom bundled Google Fonts (`Cinzel`, `Plus Jakarta Sans`, `JetBrains Mono`)
- **Persistence**: Jetpack DataStore Preferences (`SettingsRepository`)
- **Audio**: Native Android `SoundPool` (low-latency SFX) + `MediaPlayer` (ambient OGG loops)

## Key Modules (`games/aetheria-chronicles/app/src/main/java/com/example/game/`)

| Package | Responsibility |
|---|---|
| `model/GameModels.kt` | Immutable UI state, hero/monster definitions, upgrades, quality & FPS presets |
| `perf/PerformanceGovernor.kt` | Rolling 45-frame duration analyzer, RAM detector, dynamic resolution & dynamic FPS governor |
| `world/TerrainHeightSampler.kt` | Parses `terrain_world.glb` vertex buffer into an O(1) bilinear `96x96` height grid |
| `world/WorldSimulation.kt` | Deterministic 3D combat, AI, dodge roll i-frames, campfire/shrine buffs, wave director |
| `render/FilamentEngineController.kt` | Native `SurfaceView` + Filament `Engine`, GLB asset pooling, skeletal animation, IBL & DRS |
| `audio/SoundEngine.kt` | `SoundPool` & `MediaPlayer` lifecycle-safe OGG playback |
| `data/SettingsRepository.kt` | DataStore persistence for graphics/control settings and high-score records |
| `ui/` | Compose `TitleScreen`, `GameHudOverlay` (virtual joystick + camera drag + popups), and modals |

## Android 10+ (4–6 GB RAM) Optimization Strategy
1. **GLB Buffer Caching & Monster Asset Pooling**: Dead monster `FilamentAsset`s are detached from the `Scene` and recycled into a per-species pool, preventing runtime allocations and GC pauses.
2. **Hardware Dynamic Resolution Scaling**: `View.DynamicResolutionOptions` scales GPU render resolution (`55%–100%`) dynamically when frame times exceed budget.
3. **Adaptive FPS Governor**: Targets `60 FPS` on high-headroom devices and steps smoothly (`60 -> 45 -> 30`) if thermal or GPU load rises.
4. **Zero-Decompression Assets**: `.glb` and `.ogg` files are marked `noCompress` in Gradle for instant memory mapping.
