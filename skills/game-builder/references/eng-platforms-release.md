# Engineering: Platforms (PC, Android, iOS, Console, Web), Builds & Release

Per-platform input, budgets, lifecycle, packaging, store compliance and release readiness.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Contents
- Platform profiles
- Headless build & export commands by engine
- Build, Release & Store Readiness
- PC Build & Publish
- Android & Mobile
- Web / HTML5 Games & PWA
- Platform Builds & Compliance

---

## Platform profiles

### PC / Desktop
- **Target:** Windows first; validate macOS/Linux when promised
- **Input:** Keyboard + mouse and controller, live device switching, remapping
- **Performance budget:** 60 fps at 1080p on declared minimum hardware; scalable presets
- **Requirements:**
  - Rebindable semantic inputs
  - Resolution, fullscreen, and graphics presets
  - Pause on focus loss where appropriate
  - Atomic local saves and crash recovery
- **Release:** Clean-machine install, signed release where required, depot/package smoke test

### Android
- **Target:** Declare a minimum Android/API level and test low/mid-tier physical devices
- **Input:** Multi-touch, 48 dp targets, safe areas, optional controller and haptics
- **Performance budget:** Sustained 30/60 fps tier, thermal and memory tested over 20 minutes
- **Requirements:**
  - Suspend/resume and process-death recovery
  - Back-button navigation
  - No unnecessary permissions
  - Adaptive icons and offline launch behavior
- **Release:** Versioned AAB, protected signing key, Play Data Safety and content rating

### iOS / iPadOS
- **Target:** Declare minimum iOS and representative older iPhone/iPad hardware
- **Input:** Multi-touch, 44 pt targets, safe areas, optional controller and haptics
- **Performance budget:** Sustained target frame rate with thermal, memory, and battery profiling
- **Requirements:**
  - Interruption and background recovery
  - Dynamic text and orientation policy
  - Audio session interruption handling
  - Offline and denied-permission behavior
- **Release:** Signed archive, App Store privacy details, age rating, review notes and device tests

### Console / Handheld
- **Target:** Name the actual console family and handheld/docked modes when relevant
- **Input:** Controller-first focus navigation, multiple users, disconnect handling
- **Performance budget:** Platform frame-time and memory certification budgets on dev hardware
- **Requirements:**
  - User sign-in and save ownership
  - Suspend/resume and controller disconnect
  - Safe areas and required system dialogs
  - No platform API claims without SDK access
- **Release:** Platform certification requirements, age ratings, submission packages and rollback plan

### Web / Browser
- **Target:** Current Chrome, Firefox, Safari, and Edge with explicit mobile-browser policy
- **Input:** Keyboard, pointer, touch where supported; prevent browser gesture conflicts
- **Performance budget:** Fast first interaction, compressed assets, capped memory, stable mobile thermals
- **Requirements:**
  - Responsive canvas and safe-area layout
  - Autoplay-safe audio start
  - IndexedDB/local save failure handling
  - Tab visibility pause and focus recovery
- **Release:** Production bundle, cache/version policy, HTTPS hosting and browser smoke tests

---

## Headless build & export commands by engine

### Godot 4
```bash
godot --headless --path . --import
godot --headless --path . --export-release "Windows Desktop" build/win/game.exe
godot --headless --path . --export-release "Linux" build/linux/game.x86_64
godot --headless --path . --export-release "Android" build/game.apk
godot --headless --path . --export-release "Web" build/web/index.html
```

### Phaser / Three.js (Vite)
```bash
npm run build                      # -> dist/
npx cap add android && npx cap sync && (cd android && ./gradlew assembleDebug)   # Android via Capacitor
npx electron-builder --win --linux # desktop (or Tauri)
```

### Unity
```bash
Unity -batchmode -nographics -quit -projectPath . -executeMethod BuildScript.Build -logFile -
```

### Flutter + Flame
```bash
flutter build apk --release && flutter build windows && flutter build web
```

### Bevy (Rust)
```bash
cargo build --release
cargo build --release --target wasm32-unknown-unknown
```

> Only run commands whose toolchains are actually installed. If a toolchain (Android SDK, Xcode, console SDK) is missing, say so and produce everything up to that boundary; never claim a signed or store-ready build you did not produce.

---

## Build, Release & Store Readiness
*Production · Use when: Preparing demos, external tests, store submissions, updates, or platform ports.*

**Core instruction:** Generate actual platform builds when tools exist and report unavailable SDKs honestly. Automate versioning and smoke tests, protect signing secrets, request only necessary permissions, ship attribution and privacy disclosures, and verify upgrades plus rollback.

**Procedure**
1. Create clean-machine debug and release builds with locked dependencies, version numbers, and environment-specific configuration.
2. Handle signing, keystore secrecy, package identifiers, icons, screenshots, content ratings, permissions, and privacy disclosures.
3. Test install, upgrade, offline launch, minimum OS, supported graphics, controller/touch, and uninstall data behavior.
4. Prepare rollback, save compatibility, crash reporting, license notices, credits, support, and patch validation.

**Deliverables**
- Reproducible release pipeline
- Store compliance checklist
- Launch and rollback runbook

**Quality gates**
- [ ] Secrets never enter repository or client
- [ ] Upgrade preserves saves
- [ ] Third-party notices ship with game

---

## PC Build & Publish

### PC design checklist
- Resolutions 1280×720 → 4K, ultrawide safe; fullscreen/borderless/windowed toggle; VSync + FPS cap
- Keyboard+mouse AND gamepad (Steam Deck friendly: 1280×800, readable text ≥ 12 pt, no mouse-only UI)
- Graphics settings: quality preset, resolution scale, shadows, particles density
- Save in user directory; never write next to the exe

### Exports
#### Godot
~~~
# export_presets.cfg defines Windows/Linux/macOS presets
godot --headless --export-release "Windows Desktop" build/win/game.exe
godot --headless --export-release "Linux" build/linux/game.x86_64
godot --headless --export-release "macOS" build/mac/game.zip
~~~
#### Unity
Build Settings → Standalone; IL2CPP for performance; batchmode with -buildTarget StandaloneWindows64.
#### Electron/Tauri wrapper for web games
~~~
npm i -D electron electron-builder      # or Tauri: cargo tauri build (smaller)
npx electron-builder --win --linux --mac
~~~
#### Python (pygame)
~~~
pip install pyinstaller && pyinstaller --onefile --windowed main.py
~~~

### Distribution
| Store | Steps |
|---|---|
| **itch.io** | Install butler → butler login → butler push build/win user/game:windows (channels: windows, linux, mac, web, android) |
| **Steam** | $100 Steamworks fee, SteamPipe via steamcmd + depot scripts, store page + trailer + capsule art (460×215, 616×353, 1232×706, library 600×900), achievements via Steamworks SDK / GodotSteam |
| **Epic / GOG** | Similar dev programs, more curated |

~~~
butler push build/win myuser/mygame:windows --userversion 0.1.0
steamcmd +login <user> +run_app_build ../scripts/app_build.vdf +quit
~~~

### Store assets to generate
Capsule art, 5 screenshots (1920×1080, show gameplay not menus), 30–60 s trailer (screen-record with ffmpeg: ffmpeg -f x11grab ...), short/long description, tags, system requirements, price, age rating questionnaire.

### Release hygiene
Version number in title screen · crash log to file · "Open logs folder" button · no debug keys active · remove test assets · include LICENSES/ folder with third-party notices.

### CI example (GitHub Actions)
Use barichello/godot-ci or game-ci/unity-builder; matrix over win/linux/mac; upload artifacts; optional butler push on tag.

---

## Android & Mobile

### Mobile design rules
- **Sessions 2–5 min**, instant resume, one-hand playable portrait if casual
- Touch targets ≥ 48 dp; no hover; drag & tap gestures; avoid tiny HUD
- Battery/thermal: cap 60 FPS (30 for idle games), avoid overdraw, pooled particles, ≤ 150 draw calls
- Handle interruptions: onPause saves, audio focus, back button = pause/menu (never instant exit)
- Orientation, notches/safe-area, 16:9 to 21:9 aspect ratios, tablets

### Performance budgets (mid-range Android, 2GB RAM)
Textures ≤ 2048², compress ETC2/ASTC · APK/AAB < 150 MB (Play base limit 200 MB) · RAM < 500 MB · cold start < 3 s · GC pauses minimal (pool objects).

### Toolchain setup (headless Linux)
~~~
sudo apt install openjdk-17-jdk
mkdir -p ~/android-sdk/cmdline-tools && cd ~/android-sdk/cmdline-tools
curl -L -o tools.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip tools.zip && mv cmdline-tools latest
export ANDROID_HOME=~/android-sdk; export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools
yes | sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
~~~

### Signing
~~~
keytool -genkey -v -keystore release.keystore -alias game -keyalg RSA -keysize 2048 -validity 10000
# NEVER commit the keystore or passwords. Back it up: losing it = cannot update the app.
~~~

### Build paths by engine
#### Godot 4
Install export templates + set Android SDK path in editor settings (or in editor_settings-4.tres). Then:
~~~
godot --headless --export-release "Android" build/game.apk       # use .aab with gradle build enabled for Play
~~~
#### Unity
Set Scripting Backend IL2CPP, ARM64, Target API 34, Build App Bundle; batchmode -executeMethod.
#### Web game → Android (Phaser/Three/etc.)
~~~
npm i @capacitor/core @capacitor/cli @capacitor/android
npx cap init MyGame com.studio.mygame --web-dir=dist
npm run build && npx cap add android && npx cap sync
cd android && ./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
cd android && ./gradlew bundleRelease          # AAB for Play
~~~
#### Flutter + Flame
~~~
flutter create mygame && flutter pub add flame
flutter build apk --release   |   flutter build appbundle
~~~

### Test
~~~
sdkmanager "system-images;android-34;google_apis;x86_64" && avdmanager create avd -n test -k "system-images;android-34;google_apis;x86_64"
emulator -avd test -no-window -gpu swiftshader_indirect &
adb install -r app-debug.apk && adb shell monkey -p com.studio.mygame -c android.intent.category.LAUNCHER 1
adb logcat | grep -E "FATAL|AndroidRuntime|godot|Unity"
~~~
Also test: low-end device profile, rotate, background/resume, no network, back button.

### Publishing (Google Play)
$25 one-time dev account · target API within 1 year of latest · AAB required · Privacy Policy URL · Data Safety form · content rating (IARC) · store listing: icon 512², feature graphic 1024×500, ≥ 2 phone screenshots · closed testing (12+ testers for 14 days for new personal accounts) before production.

### Other stores
Amazon Appstore, Samsung Galaxy Store, itch.io (APK), Huawei AppGallery. Direct APK sideload: host on a website with signed APK.

### iOS notes
Requires macOS + Xcode + Apple Developer ($99/yr). Godot/Unity export an Xcode project; Capacitor: npx cap add ios. TestFlight for beta.

### Mobile monetization/privacy
Use test ad IDs in dev. Add consent (UMP SDK) for EU. Declare ads in Data Safety.

---

## Web / HTML5 Games & PWA

Web is the **fastest feedback loop for AI builds**: one command, instant preview, shareable URL.

### Starter (Phaser 3, TypeScript)
~~~
npm create vite@latest game -- --template vanilla-ts && cd game && npm i phaser
~~~
Config essentials:
~~~
new Phaser.Game({
  type: Phaser.AUTO, width: 960, height: 540,
  scale: { mode: Phaser.Scale.FIT, autoCenter: Phaser.Scale.CENTER_BOTH },
  physics: { default: "arcade", arcade: { debug: false } },
  input: { activePointers: 3 },
  pixelArt: true, scene: [Boot, Title, Game, Result]
});
~~~

### Three.js basics
Renderer with setPixelRatio(min(devicePixelRatio,2)), requestAnimationFrame loop with delta time, GLTFLoader + DRACOLoader, instancing for crowds, frustum culling, baked lighting for mobile.

### Must-handle web quirks
- **Audio needs a user gesture** → "Tap to start" screen unlocks AudioContext
- Pause on visibilitychange; use delta time (never frame counts)
- Prevent browser gestures: touch-action: none; no scroll/zoom; disable context menu on canvas
- Fullscreen API on button press; screen.orientation.lock after fullscreen (Android)
- Preload with a progress bar; compress textures (WebP/basis), audio ogg+mp3
- Save to localStorage (small) or IndexedDB (large)
- Keep the first load < 5 MB for portals

### PWA (installable on Android/PC)
manifest.webmanifest (name, icons 192/512, display: "fullscreen", orientation) + service worker (vite-plugin-pwa) for offline play.

### Test headlessly
~~~
npx playwright install chromium
# smoke test: open page, wait for canvas, assert no console.error, press keys, take screenshot
~~~

### Publish
| Target | How |
|---|---|
| itch.io | Zip dist/ (index.html at root) → upload as "HTML5, playable in browser" or butler push dist user/game:web |
| GitHub Pages / Netlify / Vercel / Cloudflare Pages | Static hosting; set base path in Vite config |
| Poki / CrazyGames / Newgrounds | Their SDK for ads, strict size/loading guidelines |
| Android / Desktop | Capacitor / Electron / Tauri wrappers (see platform skills) |

### Engine web exports
Godot 4 Web export needs cross-origin isolation headers (COOP/COEP) for threads, or use single-threaded export (4.3+). Unity WebGL: Brotli compression + proper server headers.

---

## Platform Builds & Compliance
*Engineering · Package once correctly, then reproduce everywhere.*

Covers signing, capabilities, store metadata, input lifecycle and automated release builds.

**Procedure**
1. Create debug, development and release configurations with explicit feature flags and environment endpoints.
2. Keep signing credentials and service secrets outside source control and inject them only in protected CI jobs.
3. Automate version codes, symbols, artifacts and changelogs; verify a clean-machine install from the produced artifact.
4. Check privacy disclosures, permissions, age ratings, controller requirements, suspend behavior and store-specific review rules.

**Outputs**
- Build matrix
- Signing and secret policy
- Store checklist
- Release smoke tests

**Checks**
- [ ] Release builds contain no test endpoints, verbose secrets or debug cheats.
- [ ] An update preserves saves and uses the correct increasing version code.
- [ ] Every requested device permission has a just-in-time user-facing reason.

**Useful tools / techniques:** GitHub Actions, Fastlane, Xcode Cloud, Gradle
