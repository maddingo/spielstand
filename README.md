# Spielstand

A scorepad for round-based games. Kotlin and Compose Multiplatform; Android 8.0 or newer.

## Build

You need JDK 21 and the Android SDK with platform 37 (Android Studio installs it for you).

```sh
./gradlew :shared:jvmTest               # scoring tests, no phone needed
./gradlew :androidApp:installDebug      # build and install on a connected phone
```

The APK ends up in `androidApp/build/outputs/apk/debug/`.

## GitHub

Every push to `main` and every pull request runs the tests and builds the app. Open the run under
Actions and download `spielstand.apk`.

### Signing

Android only updates an installed app if the new APK has the same signing key. To give GitHub the debug
key from your PC (created by the first local build), run this once in the repository:

```sh
base64 -w0 ~/.android/debug.keystore | gh secret set DEBUG_KEYSTORE
```

Without `gh`, add the `base64` output as a secret named `DEBUG_KEYSTORE` under Settings > Secrets and
variables > Actions. A Play Store release needs its own release key.

## Layout

- `shared/`: scoring, saving and every screen, in common code
- `androidApp/`: file storage, start-up and icon
- `docs/superpowers/`: the design and the build plan

## Languages

English (default), German and Norwegian, following the phone's language. The text is in
`shared/src/commonMain/composeResources/values*/strings.xml`. `values-nn` is a copy of `values-nb`, so
Nynorsk phones get Norwegian rather than English; change both together. To add a language, copy
`values/strings.xml` to `values-<language code>/` and translate it.

## iPhone later

Add `iosArm64()` and `iosSimulatorArm64()` targets in `shared/build.gradle.kts`, a `GameStorage` for
iOS and a small Xcode project. Building needs a Mac.
