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

### Spielstand Dev

Debug builds, from your PC or from pushes to `master`, install as a separate app called "Spielstand Dev"
(`no.maddin.spielstand.dev`). It sits next to the released Spielstand and has its own game, so you can test
without touching your real scores.

### Connect a phone

1. On Arch-based Linux, install the USB access rules with `sudo pacman -S android-udev`, then replug the
   phone.
2. On the phone, tap **Build number** seven times (usually under Settings > About phone), then turn on
   **USB debugging** in Developer options.
3. Run `mise exec -- adb devices` and accept the prompt on the phone. It should be listed
   as `device`, not `unauthorized`.

## GitHub

Every push to `master` and every pull request runs the tests and builds the app. Open the run under
Actions and download `spielstand.apk`, which installs as [Spielstand Dev](#spielstand-dev).

### Signing

Android only updates an installed app if the new APK has the same signing key. To give GitHub the debug
key from your PC (created by the first local build), run this once in the repository:

```sh
base64 -w0 ~/.config/.android/debug.keystore | gh secret set DEBUG_KEYSTORE
```

On some PCs the key is in `~/.android/` instead.

Without `gh`, add the `base64` output as a secret named `DEBUG_KEYSTORE` under Settings > Secrets and
variables > Actions. Releases use their own key; see below.

## Releases

The git tag sets the version: `v1.2.3` becomes version 1.2.3. Set up the [release key](#release-key) once,
then for each release:

1. Push everything to `master` and check that its build passes.
2. If you like, write release notes (see below) and push them too.
3. Tag the commit and push the tag:

   ```sh
   git tag v1.2.3
   git push origin v1.2.3
   ```

The workflow in `.github/workflows/release.yml` then:

1. checks that the tag looks like `v1.2.3` and is on `master`
2. runs the tests
3. builds the APK with that version and signs it with the release key
4. publishes a GitHub release with the notes and `spielstand-1.2.3.apk`

### Version numbers

Raise the major, minor or patch number as in [semantic versioning](https://semver.org). Android also needs
a whole number that grows with every release, the version code. It is major × 10000 + minor × 100 + patch,
so 1.2.3 becomes 10203. Minor and patch must therefore stay below 100. Pre-releases such as `v1.2.3-beta`
are not supported. Builds without a tag are called `dev`.

### Release notes

The notes list the commits since the previous tag. To put your own text above them, add
`fastlane/metadata/android/en-US/changelogs/<version code>.txt` before tagging, for example `10203.txt`.
F-Droid shows the same text, up to 500 characters. German and Norwegian go in `de-DE` and `nb-NO`; only
F-Droid uses those.

### If a release fails

Open the run under Actions to see why. If the cause was outside the code, such as a missing secret, fix it
and choose **Re-run jobs**. If the code has to change, push the fix and move the tag, but only while no
release has been published for it:

```sh
git push --delete origin v1.2.3
git tag -d v1.2.3
```

Then tag again. Once a version is published, use a new number instead.

### Release key

Needed once, before the first release. This needs [1Password's `op` command](https://developer.1password.com/docs/cli/)
and `gh`, both signed in. Run it in the project folder. It lets 1Password generate the password, creates
the key, stores both in 1Password and gives them to GitHub:

```sh
(
  set -e
  KEY="$HOME/.config/spielstand/release.keystore"
  REPO=maddingo/spielstand
  [ ! -e "$KEY" ] || { echo "$KEY already exists"; exit 1; }
  mkdir -p "$(dirname "$KEY")"

  op item create --category password --title "Spielstand Release Keystore Password" \
    --generate-password='letters,digits,40' > /dev/null
  PW="$(op item get "Spielstand Release Keystore Password" --fields label=password --reveal)"
  [ -n "$PW" ]

  PW="$PW" mise exec -- keytool -genkeypair -keystore "$KEY" -alias spielstand \
    -keyalg RSA -keysize 4096 -validity 20000 -dname "CN=Spielstand" -storepass:env PW

  op document create "$KEY" --title "Spielstand Release Keystore" > /dev/null

  base64 -w0 "$KEY" | gh secret set RELEASE_KEYSTORE --repo "$REPO"
  printf '%s' "$PW" | gh secret set RELEASE_KEYSTORE_PASSWORD --repo "$REPO"
)
```

Check that the copy in 1Password matches and that GitHub has both secrets:

```sh
op document get "Spielstand Release Keystore" | cmp - ~/.config/spielstand/release.keystore && echo "backup OK"
gh secret list --repo maddingo/spielstand
```

If the script stops halfway, delete the new 1Password items and the key file before running it again. Only
do that before the first release: without the original key and password you can't publish updates that
install over earlier releases. Never commit the key.

To get the key back on another PC:

```sh
mkdir -p ~/.config/spielstand
op document get "Spielstand Release Keystore" --out-file ~/.config/spielstand/release.keystore
```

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
