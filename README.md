# A Birthday for bingxue

A native PICO Spatial birthday card with a pink frosted cake, floating birthday wishes, and a repeatable confetti celebration.

The card displays **Happy Birthday!**, **bingxue，加油哦**, and **You've got this!**. Its three-line greeting gently moves together. The **Celebrate** button starts a three-second celebration; tapping again restarts the current confetti sequence. The application uses one bounded 960 × 800 × 400 dp Volume, an original 3D cake and paper models, and an original layered cake launcher icon.

## Development status

The native implementation, original models, launcher resources, Debug APK, and unsigned Release APK are present. Local builds and targeted timing tests passed. An earlier candidate displayed the card and cake on a real PICO headset.

The final V1.0.0 Debug APK has been verified in the official PICO 6.2.1 emulator: foreground greeting motion, native Celebrate button, restart during an active celebration, restart after completion, paper cleanup, and lifecycle re-entry passed. A monotonic-clock trace measured the first celebration at 3.02 seconds and subsequent completed celebrations at 2.99 and 3.00 seconds. The transparent scene is composed before native controls so it does not hide their accessibility nodes.

An independent release build passed with initially empty Gradle and Maven caches, public dependencies, JDK 17, and no build-time Node or Spatial Editor. The final repaired Debug and unsigned Release APKs were then built with the validated dependency cache. Emulator evidence does not measure real-headset frame rate. Publishing uses actual emulator screenshots and a separate JPEG of the original launcher icon.

## Build

Use JDK 17 and Android SDK Platform 35. The project uses Gradle 8.13, AGP 8.13.2, Kotlin 2.1.20, and the public PICO Spatial BOM 6.2.8. Java/Kotlin bytecode targets are 11.

On Windows:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
```

On Linux or macOS:

```sh
bash gradlew assembleDebug
bash gradlew assembleRelease
```

Outputs:

- `app/build/outputs/apk/debug/app-debug.apk`: locally installable Debug candidate.
- `app/build/outputs/apk/release/app-release-unsigned.apk`: unsigned release output for platform signing and release validation.

## Install and launch

Connect a compatible PICO headset with USB debugging enabled, or prepare a compatible PICO emulator. Obtain an online serial from `pico-cli device list --format json` and replace `SERIAL` below.

```powershell
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --device SERIAL --replace --format json
pico-cli app launch com.bingxue.birthdaycard --device SERIAL --activity .platform.LaunchActivity --format json
```

For a connected real headset whose display is asleep:

```powershell
pico-cli adb shell cmd power wakeup --device SERIAL
```

ADB must show the device online before wake, install, launch, or capture commands can reach it. PICO screen-timeout policies should be saved before temporary capture changes and restored afterward.

## Source map

- [Main.kt](app/src/main/java/com/bingxue/birthdaycard/Main.kt): native window and PicoTheme entry.
- [BirthdayScreen.kt](app/src/main/java/com/bingxue/birthdaycard/ui/birthday/BirthdayScreen.kt): foreground lifecycle and frame updates.
- [CardContent.kt](app/src/main/java/com/bingxue/birthdaycard/ui/birthday/components/CardContent.kt): native greeting, card, button, and feedback.
- [BirthdayScene.kt](app/src/main/java/com/bingxue/birthdaycard/ui/birthday/components/BirthdayScene.kt): model loading, placement, lights, and bounded confetti instances.
- [BirthdayViewModel.kt](app/src/main/java/com/bingxue/birthdaycard/ui/birthday/BirthdayViewModel.kt): independent greeting and celebration state.
- `app/src/main/assets/models/`: nine original, self-contained GLB runtime assets.

Debug-only observation reads actual button events, draw callbacks, renderer state, and monotonic timestamps. It adds no second celebration trigger or visible test panel. The normal-clock smoke must run on an online target before being cited as successful runtime evidence.

## VibeLab preparation

The requested end state is a **draft**, linked to the public GitHub repository **bingxueyeah/bingxue-birthday-card**. Publishing inputs are an actual runtime poster and five detail images, plus a separate JPEG conversion of the application launcher icon with its source preserved. Publishing video is omitted. A preview URL is reported only after the VibeLab service saves the draft.
