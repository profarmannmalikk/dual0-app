# Dual Space (Android)

A Kotlin Android app that gives you **two spaces** on one device:

- **Main Space** – your everyday apps.
- **Private Space** – a separate, lockable area where you pin only the apps you choose.

## Features
- Tabbed switch between the two spaces with an app grid launcher (RecyclerView).
- Pin/unpin apps per space (persisted in SharedPreferences as JSON).
- Per-space "Lock" toggle to mark a space as private.
- App picker dialog with search to add apps to a space.
- Tap an app icon to launch it; long-press to open its App Info page.
- One-tap jump to the system **Android Private Spaces** settings on Android 15+ (API 35),
  with graceful fallback messaging on older versions.

## Project structure
```
DualSpaceApp/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/dualspaceapp/
│       │   ├── MainActivity.kt          # tabbed dual-space home
│       │   ├── SpaceActivity.kt         # single-space detail + app picker + lock
│       │   ├── AppGridAdapter.kt        # launcher grid adapter
│       │   └── data/
│       │       ├── AppRepository.kt     # PackageManager app enumeration
│       │       └── SpacePrefs.kt        # per-space persistence
│       └── res/                         # layouts, theme, icons
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/wrapper/                      # Gradle 8.7 wrapper
```

## Build & run
1. Install Android Studio (Hedgehog+) or the Android SDK.
2. Open the `DualSpaceApp` folder in Android Studio and let it sync, **or** from CLI:
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug   # with a device/emulator connected
   ```
3. Requirements: JDK 17, compileSdk 34, minSdk 24.

## Notes on real OS-level dual spaces
True app/data isolation between profiles requires device-owner/admin APIs or the
built-in **Private Spaces** feature (Android 15+). This app provides an in-app
dual-space experience and links out to the system Private Space settings when available.
