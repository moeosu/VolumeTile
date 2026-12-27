# VolumeTile

An Android Quick Settings tile that displays the current media volume level and opens Android's native volume panel when tapped.

## Features

- Shows the media volume level as `current/maximum` (for example, `12/15`).
- Renders the current level as the tile icon.
- Opens the system volume UI without intentionally changing the volume.
- Lets you set the media volume directly with numeric input and +/-10 / +/-1 controls.
- Validates input against the device's supported volume range.
- Supports Android 8.0 (API 26) and newer.

## Add the tile

1. Install and open VolumeTile once.
2. Expand Android Quick Settings by swiping down from the top of the screen twice.
3. Open the Quick Settings editor (usually the pencil icon).
4. Find **音量等级** / **Volume level** and drag it into the active tiles.
5. Tap the tile to show the system volume panel.

The tile reports the **media** stream volume. Android device manufacturers may customize Quick Settings and volume-panel behavior.

## Build

Requirements:
- JDK 17
- Android SDK Platform 36
- Gradle 9.9.4

Open the project in a recent Android Studio version, or build from a terminal with Gradle installed:

```bash
gradle assembleDebug
```

The APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Build APK with GitHub Actions

This repository intentionally builds APKs **only when manually requested**.

1. Open the repository's **Actions** tab.
2. Select **Build APK**.
3. Click **Run workflow**.
4. When the run finishes, download the `VolumeTile-debug-apk` artifact.

There are no push or pull-request build triggers.

## Dependency updates

Dependabot checks Gradle dependencies and GitHub Actions versions every Monday and can open update pull requests.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE).
