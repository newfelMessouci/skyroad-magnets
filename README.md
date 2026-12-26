skyroad-magnets
===============

The "Skyroad Magnets" android game

## Project layout

The project uses [libGDX](https://libgdx.com/) and is built with Gradle.

- `core/`: the game itself, shared by every platform.
- `lwjgl3/`: the desktop launcher, used to develop and test on a computer.
- `android/`: the Android launcher.
- `assets/`: the files shipped with the game (images, sounds...), shared by every platform.

## Running on a computer

A JDK 11 or newer is enough. From the root of the project:

    ./gradlew lwjgl3:run

(`gradlew.bat lwjgl3:run` in a Windows command prompt.)

Controls on a computer:

- Left magnet: `F` pulls, `E` and `D` move it up and down.
- Right magnet: `J` pulls, `I` and `K` move it up and down.
- The mouse acts as one finger: pressing a button on the left or the right half of the window
  takes the magnet of that side, which follows the pointer until the button is released.
- `Space` or `Enter` starts a new game once the game is over (so does a click).

On a touch screen, a finger put down on the left half of the screen takes the left magnet, a
finger put down on the right half takes the right one.

## Building for Android

The Android module needs a JDK 17 or newer and the Android SDK; installing Android Studio
provides both. It is only part of the build when an SDK is found, through `sdk.dir` in a
`local.properties` file at the root of the project (Android Studio writes it when it opens
the project) or through the `ANDROID_HOME` environment variable.

    ./gradlew android:assembleDebug

The APK is written to `android/build/outputs/apk/debug/`.
