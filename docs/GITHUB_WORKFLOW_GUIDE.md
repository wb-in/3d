# GitHub Actions & Release Guide

This guide explains how your repository builds and releases Android APKs automatically, even if you are new to GitHub.

## 1. Where Are My Built APKs?

Every time code is pushed to `main` (inside `games/aetheria-chronicles/`) or when you trigger a manual build:

1. Go to `https://github.com/wb-in/3d`
2. Click the **Actions** tab at the top.
3. Click **Android Build (Debug & Release APK)** on the left.
4. Click the latest workflow run (green checkmark = success).
5. At the bottom under **Artifacts**, click to download:
   - **`aetheria-3d-debug-apk`** — For fast testing on any Android 10+ phone.
   - **`aetheria-3d-release-apk`** — Optimized release build (signed with your permanent key once configured via [KEYSTORE_SETUP.md](KEYSTORE_SETUP.md)).

## 2. How to Trigger a Build Manually

1. Go to **Actions** -> **Android Build (Debug & Release APK)**.
2. Click the **Run workflow** dropdown button on the right -> **Run workflow**.

## 3. How to Publish a Versioned GitHub Release (`v1.0.0`, `v1.0.1`, etc.)

When you want to publish an official downloadable release on your GitHub **Releases** page:

1. Update `versionCode` (increment by 1, e.g. `2`) and `versionName` (e.g. `"1.0.1"`) in `games/aetheria-chronicles/app/build.gradle.kts`.
2. Add your changes to `CHANGELOG.md`.
3. Commit and push to `main`.
4. Create and push a version tag:
   ```bash
   git tag v1.0.1
   git push origin v1.0.1
   ```
5. GitHub Actions will automatically build, test, and attach both `app-debug.apk` and `app-release.apk` to a public GitHub Release!
