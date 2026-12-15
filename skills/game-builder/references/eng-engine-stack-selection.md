# Engineering: Engine, Stack & Scope Selection

Choose the engine and stack an AI agent can actually drive end-to-end (CLI-buildable, text-based assets), and fix the scope before coding.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Engine & Stack Selector

**Rule for AI agents:** prefer engines whose projects are **plain text** (scripts, scenes, JSON) and **buildable from the CLI**. They are far more reliable to generate and verify headlessly.

### Quick pick
| Situation | Pick | Why |
|---|---|---|
| 2D game, any platform, AI-written | **Godot 4 (GDScript)** | Text scenes (.tscn), CLI export, tiny, free, Android/PC/Web |
| Runs in browser instantly, easy to preview | **Phaser 3 + Vite (TypeScript)** | npm only, hot reload, host anywhere, wrap with Capacitor for Android |
| 3D in browser / lightweight 3D | **Three.js** or **Babylon.js** | npm, no editor needed |
| 3D with editor tooling, asset store | **Unity (C#)** | Biggest ecosystem; scenes are YAML but fiddly to hand-write |
| AAA-looking 3D, PC/console | **Unreal (C++/Blueprints)** | Blueprints are binary: AI should use C++ or Python editor scripts |
| Rust, ECS, high perf | **Bevy** | Code-only, great for simulation-heavy games |
| Flutter dev, simple 2D mobile | **Flutter + Flame** | One codebase for Android/iOS/Web/Desktop |
| Tiny builds, low-end phones | **Defold (Lua)** | ~2 MB builds, CLI bob.jar |
| Java/Kotlin Android native | **LibGDX** | Mature, JVM |
| Retro/arcade fast prototype | **Pygame / love2d** | Minimal code, quick |

### Default when user gives no preference
- 2D / casual / mobile+PC → **Godot 4**. If the environment can't install Godot → **Phaser 3 + Vite + TypeScript** (always works with npm).
- 3D → **Three.js** (browser) unless user names Unity/Unreal.

### Setup recipes
#### Phaser + Vite
~~~
npm create vite@latest mygame -- --template vanilla-ts
cd mygame && npm i phaser
npm run dev          # http://localhost:5173
npm run build        # dist/ -> upload to itch.io or wrap with Capacitor
~~~

#### Godot 4 (headless CLI)
~~~
# Linux download (check latest version at godotengine.org/download)
curl -L -o godot.zip https://github.com/godotengine/godot/releases/download/4.3-stable/Godot_v4.3-stable_linux.x86_64.zip
unzip godot.zip && chmod +x Godot_v4.3-stable_linux.x86_64
./Godot_v4.3-stable_linux.x86_64 --headless --path . --import          # import assets
./Godot_v4.3-stable_linux.x86_64 --headless --path . --export-release "Linux" build/game.x86_64
./Godot_v4.3-stable_linux.x86_64 --headless --path . --script tests/run.gd   # logic tests
~~~

#### Three.js
~~~
npm create vite@latest my3d -- --template vanilla-ts && cd my3d && npm i three @types/three
~~~

#### Unity (batch mode)
~~~
Unity -batchmode -nographics -quit -projectPath . -executeMethod BuildScript.BuildAndroid -logFile -
~~~

### Verification per engine
- Godot: run headless with --quit-after 120 and grep stderr for "ERROR|SCRIPT ERROR".
- Phaser/Three: build with tsc, then a Playwright smoke test that loads the page and checks for console errors.
- Unity: batchmode compile must exit 0.

### Decision output format
State: **Engine · Language · Target platforms · Why · Run command · Build command.**

---

## Auto-pick decision rule

1. 3D keywords (3d, fps, first/third-person, open world, low-poly, voxel) **and** web target → **Three.js + Vite (TypeScript)**: npm-only, instantly previewable, wraps to Android via Capacitor.
2. 3D on PC/Android → **Godot 4**: text scenes, CLI export, small builds.
3. Browser target (2D) → **Phaser 3 + Vite (TypeScript)**: hot reload, one-command builds.
4. Otherwise 2D on PC + Android → **Godot 4**: text-based scenes, headless CLI export for every target, no royalties.
5. If the user names an engine, use it. If an existing project exists, **follow its engine and idioms**.
6. Web-runtime targeting Android/iOS/console: implement a real installable PWA or maintained native wrapper (e.g., Capacitor) and verify the actual package. Never call a browser build a verified native build.

---

## Engine option table

| Engine | Language | Guidance |
|---|---|---|
| Godot 4 | n/a | Use typed GDScript or C# consistently, scene composition, Resources for content, InputMap actions, signals with explicit ownership, and headless tests where practical. |
| Unity 6 | n/a | Use asmdef boundaries, serialized data or ScriptableObjects, Input System actions, explicit scene lifecycles, object pooling where measured, and EditMode/PlayMode tests. |
| Unreal Engine 5 | n/a | Use appropriate Actor/Component/Pawn ownership, Data Assets or Data Tables, Enhanced Input, Gameplay Tags where useful, Blueprint/C++ boundaries, and Automation tests. |
| Web / Phaser / Three.js | n/a | Use TypeScript, a fixed-step simulation separated from rendering, asset preloading, responsive scaling, visibility lifecycle, object pools where measured, and production build verification. |
| Custom / Other | n/a | Inspect the existing project first, follow its idioms and engine lifecycle, document dependencies, isolate deterministic simulation, and provide reproducible run/build commands. |

### Extended engine list (agent-friendly stacks)

- **Godot 4**
- **Phaser 3 + Vite (TypeScript)**
- **Three.js (3D web)**
- **Unity (C#)**
- **Unreal Engine**
- **Bevy (Rust)**
- **Flutter + Flame**

---

## Scope presets

### By duration
- **Rapid prototype** (1–3 days): One mechanic, one complete loop, aggressive cuts
- **Vertical slice** (2–8 weeks): A polished end-to-end sample with real progression
- **Full production** (3+ months): Content pipeline, hardening, release and post-launch plan

### By content targets
| Preset | Enemies | Levels | Weapons | Bosses | Required extras |
|---|---|---|---|---|---|
| Jam / prototype | 3 | 5 levels or 1 endless mode | 2 | 1 | title + pause + game over; high score save |
| Small release | 6 | 10 levels or 3 biomes | 5 | 2 | title/pause/settings/credits; save system; permanent upgrades; tutorial prompts; achievements (10) |
| Complex vertical slice | 12 | 3 worlds x 8 levels + boss each | 10 | 4 | full menu flow; save slots + cloud-ready; meta progression + unlock tree; achievements (30); daily challenge / leaderboard; difficulty settings; accessibility options; localization-ready strings; balance simulator |
