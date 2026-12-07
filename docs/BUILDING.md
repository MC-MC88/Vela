# Building Vela

## Option 1: GitHub Actions (no computer needed)

The repository builds itself. This is how Vela is developed from a phone.

1. Push a change to `main`. The **Build** workflow starts.
2. Open **Actions**, then the latest **Build** run.
3. Scroll to **Artifacts** and download the APK.

Artifacts are kept for 14 days. For a permanent download, publish a release. See [RELEASING.md](RELEASING.md).

### Shipping many files at once

Zip the changed files keeping their folders, name the zip `Vela-update.zip`, upload it to the repository root, then run **Apply Update and Build** from the Actions tab. It unpacks the zip, commits the files, builds the app and attaches the APK.

## Option 2: your computer

Requirements: JDK 17, and the Android SDK (platform 34). Android Studio installs both.

```bash
git clone https://github.com/MC-MC88/Vela.git
cd Vela
./gradlew assembleDebug
```

The APK is at `app/build/outputs/apk/debug/app-debug.apk`. Install it with `adb install -r`.

## Signing

All builds are signed with `app/vela-signing.p12`, so one version can update another without uninstalling. This key is meant for sideloaded builds. If Vela is ever published to a store, create a private key, keep it in repository secrets and never commit it.

## Common build errors

| Message | Cause and fix |
| --- | --- |
| `Plugin [id: 'com.android.application'] was not found` | The wrong `build.gradle.kts` is in the repository root. The root file must only declare the two plugins with `apply false`. |
| `This foundation API is experimental` | Add the opt-in compiler arguments to `app/build.gradle.kts`. They are already there. |
| `Platform declaration clash` | A Kotlin property and a function share a JVM name, for example a property `brightness` and a function `setBrightness`. Rename the function. |
| `Unresolved reference` | A missing import or a renamed class. Search the project for the name. |
| `App not installed` on the phone | The installed app was signed with a different key. Uninstall it once. |

## Reading a failed run from your phone

1. Open the failed run, then the red step.
2. Use **Search logs** and type `e:`.
3. The first lines show the file, line and reason. One error often causes many lines. Fix the first.
