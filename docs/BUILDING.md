# Building

## From your phone

Run the **Release** workflow. See [RELEASING.md](RELEASING.md).

## From a computer

Requires JDK 17, the Android SDK and Gradle 8.7.

```bash
gradle assembleDebug
```

The APK is at `app/build/outputs/apk/debug/app-debug.apk`. Debug builds use your local debug key, so they cannot update an official release.
