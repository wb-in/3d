# First-Time Keystore Setup Guide (Important!)

## Why You Must Use ONE Permanent Key Forever

On Android, every **Release APK** is cryptographically signed with your developer keystore (`.jks` file).
- If you generate a **random key** on every build, Android will **refuse to update** the app over an older version (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`), and Google Play will reject updates.
- By creating **one permanent keystore once** and saving it in GitHub Secrets, **every future Release APK** built by GitHub Actions will share the exact same key forever!

> **Keep a backup copy** of `my-upload-key.jks` and your password in a safe place (like a password manager or encrypted cloud drive). Never commit `my-upload-key.jks` into Git!

---

## Step 1: Create Your Permanent Keystore (Run Once on Your PC/Mac/Phone Termux)

Run this command **once** (requires Java JDK `keytool`):

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=Tamal Mitra, OU=Aetheria3D, O=TamalMitra, L=Kolkata, ST=WB, C=IN"
```

When prompted, type a strong password (use the **same password** for both keystore password and key password so setup is simple) and confirm with `yes`.

> **Important**: Keep `-alias upload` exactly as `upload` because `app/build.gradle.kts` looks for `keyAlias = "upload"`.

---

## Step 2: Convert `my-upload-key.jks` to Base64 Text

### On Linux / macOS:
```bash
base64 -w 0 my-upload-key.jks > keystore.base64.txt
# On macOS if -w 0 is unsupported, use:
# base64 -i my-upload-key.jks | tr -d '\n' > keystore.base64.txt
```

### On Windows (PowerShell):
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Out-File -Encoding ascii keystore.base64.txt
```

Open `keystore.base64.txt` and copy the entire single line of text.

---

## Step 3: Add Secrets to Your GitHub Repository

1. Open your repository on GitHub: `https://github.com/wb-in/3d`
2. Click **Settings** (top menu bar).
3. On the left sidebar, click **Secrets and variables** -> **Actions**.
4. Click **New repository secret** and add these **3 secrets**:

| Secret Name | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Paste the entire contents of `keystore.base64.txt` |
| `ANDROID_STORE_PASSWORD` | The keystore password you chose in Step 1 |
| `ANDROID_KEY_PASSWORD` | The key password you chose in Step 1 |

*(Optional)* If you also want **Debug APKs** across every CI run to share one fixed debug signature, create a fixed `debug.keystore` once and add `ANDROID_DEBUG_KEYSTORE_BASE64` as well.

---

## Step 4: Verify Your Signed Release Build

1. Go to the **Actions** tab on GitHub.
2. Select **Android Build (Debug & Release APK)** -> click **Run workflow**.
3. Once green, download `aetheria-3d-release-apk` — your `app-release.apk` is now permanently signed with your `upload` key!
4. Delete `keystore.base64.txt` from your computer once uploaded (keep `my-upload-key.jks` backed up safely).
