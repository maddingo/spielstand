# Spielstand

A scorepad for round-based games. Kotlin and Compose Multiplatform; Android 8.0 or newer.

## Build

[mise](https://mise.jdx.dev) installs everything the build needs: JDK 21 and the Android SDK. Run this once
in the project folder. Using the SDK means accepting [Google's terms](https://developer.android.com/studio/terms).

```sh
mise trust
mise install
mise run android-sdk
```

The last command installs `adb`, platform 37 and the build tools in `~/Android/Sdk`, and creates
`local.properties`, which tells Gradle where they are. Git ignores that file.

Then build:

```sh
mise exec -- ./gradlew :shared:jvmTest            # scoring tests, no phone needed
mise exec -- ./gradlew :androidApp:installDebug   # build and install on a connected phone
```

If mise is [activated in your shell](https://mise.jdx.dev/getting-started.html), you can leave out
`mise exec --`. The APK ends up in `androidApp/build/outputs/apk/debug/`.

### Connect a phone

1. On Arch-based Linux, install the USB access rules with `sudo pacman -S android-udev`, then replug the
   phone.
2. On the phone, tap **Build number** seven times (usually under Settings > About phone), then turn on
   **USB debugging** in Developer options.
3. Run `mise exec -- adb devices` and accept the prompt on the phone. It should be listed
   as `device`, not `unauthorized`.

## GitHub

Every push to `master` and every pull request runs the tests and builds the app. Open the run under
Actions and download `spielstand.apk`.

### Signing

Android only updates an installed app if the new APK has the same signing key. To give GitHub the debug
key from your PC (created by the first local build), run this once in the repository:

```sh
base64 -w0 ~/.config/.android/debug.keystore | gh secret set DEBUG_KEYSTORE
```

On some PCs the key is in `~/.android/` instead.

Without `gh`, add the `base64` output as a secret named `DEBUG_KEYSTORE` under Settings > Secrets and
variables > Actions. A Play Store release needs its own release key.

## Layout

- `shared/`: scoring, saving and every screen, in common code
- `androidApp/`: file storage, start-up and icon
- `docs/superpowers/`: the design and the build plan
- `fastlane/metadata/android/`: app descriptions for F-Droid, per language

## Languages

English (default), German and Norwegian, following the phone's language. The text is in
`shared/src/commonMain/composeResources/values*/strings.xml`. `values-nn` is a copy of `values-nb`, so
Nynorsk phones get Norwegian rather than English; change both together. To add a language, copy
`values/strings.xml` to `values-<language code>/` and translate it.

## iPhone later

Add `iosArm64()` and `iosSimulatorArm64()` targets in `shared/build.gradle.kts`, a `GameStorage` for
iOS and a small Xcode project. Building needs a Mac.

## License

Copyright (C) 2026 Martin Goldhahn

Spielstand is free software: you can redistribute it and/or modify it under the terms of the GNU General
Public License as published by the Free Software Foundation, either version 3 of the License, or (at your
option) any later version. It comes without any warranty. See [LICENSE](LICENSE) for the full text.

SPDX-License-Identifier: GPL-3.0-or-later
