# Spatial Aquarium (空间水族馆)

A standalone PICO spatial app (package `cn.mindsoul.pico.aquarium`) that brings an interactive aquarium into your space: five sea creatures (moon, long-tentacle, glass and rainbow jellyfish, plus a humpback whale) swim freely around you. You can select, drag, scale, rotate, hide, restore and delete them, enter an immersive ocean mode, browse a favorites ranking and wish wall, and import your own self-contained GLB 2.0 models.

The Chinese [README.md](README.md) and the `docs/` folder remain the primary project documentation.

## Honest scope

- **BCI / EEG panels are simulated.** The device list and EEG waveforms are demo data only. No real brain-computer interface is connected and no real brain signals are collected. Nothing in the app is intended for medical use.
- **Photo-to-3D is not implemented.** Photos taken or imported are stored locally as media only; no 3D model is generated from them.
- **Local-only persistence.** The favorites ranking, wish wall, imported models and photos are saved only in the app's private storage on the device. They are not uploaded or synced, and are removed when app data is cleared or the app is uninstalled.
- **Account.** Email sign-up / sign-in uses the MindSoul forum account service (`https://mindsoul.cn/forum`). Guest mode needs no account.
- The camera button requires a device with a system camera app; the PICO emulator does not provide one.

## Requirements

- PICO OS 6 headset or the PICO emulator (validated on emulator 6.2.1)
- PICO Spatial SDK 6.1.9 (BOM, pinned in the version catalog)
- JDK 21, Android SDK Platform 35 (minSdk / targetSdk / compileSdk 35), ABI arm64-v8a
- Gradle Wrapper 8.13, AGP 8.13.2, Kotlin 2.1.20

## Build

1. Open the repository root in Android Studio, or create `local.properties` with your `sdk.dir` (see `local.properties.example`).
2. From the repository root:

   ```bash
   chmod +x gradlew
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```

3. The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The first build downloads Gradle and Maven dependencies, so network access is required.

## Language

The app is bilingual (Simplified Chinese / English).

- By default it follows the system language: Chinese system locales show Chinese, every other locale shows English.
- You can switch manually with the language control (**跟随系统 / System**, **中文**, **English**) on the main aquarium home screen, below the species buttons, or in the top-left corner of the splash screen. The change applies immediately and is remembered across launches.
- The launcher name comes from Android resources (`Spatial Aquarium` by default, `空间水族馆` for Chinese locales) and follows the system language only.
