<p align="center">
  <img src="docs/icon.png" alt="Npltz for Android app icon" width="120">
</p>

<p align="center">
  <a href="https://github.com/harilvfs/npltz-android"><img src="https://img.shields.io/badge/Built%20with-Java%20%2B%20Material%203-7E4FDB?style=flat&labelColor=2B1757&logo=android&logoColor=white" alt="Built with Java and Material 3"></a>
  <a href="https://github.com/harilvfs/npltz-android/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/harilvfs/npltz-android/ci.yml?branch=main&style=flat&label=CI&color=9B7FD4&labelColor=2B1757&logo=githubactions&logoColor=white" alt="CI status"></a>
  <a href="https://github.com/harilvfs/npltz-android/blob/main/LICENSE"><img src="https://img.shields.io/github/license/harilvfs/npltz-android?style=flat&color=F5B454&labelColor=2B1757&logo=gnu&logoColor=white" alt="GPL-3.0 license"></a>
  <a href="https://github.com/harilvfs/npltz-android/releases/latest"><img src="https://img.shields.io/github/v/release/harilvfs/npltz-android?style=flat&label=latest%20release&color=E5405E&labelColor=2B1757&logo=github&logoColor=white" alt="Latest release"></a>
</p>

# npltz for Android

A clean, native Android calendar for Nepali dates (Bikram Sambat), driven by
the same calendar data as [npltz](https://github.com/harilvfs/npltz), the
terminal calendar. Offline, Material 3, no ads and no tracking.

<p align="center">
  <a href="https://harilvfs.github.io/npltz-android/"><strong>Website</strong></a> ·
  <a href="https://harilvfs.github.io/npltz-android/#features">Features</a> ·
  <a href="https://harilvfs.github.io/npltz-android/#screenshots">Screenshots</a> ·
  <a href="https://harilvfs.github.io/npltz-android/#guide">Guide</a> ·
  <a href="https://harilvfs.github.io/npltz-android/#build">Build</a>
</p>

<p align="center">
  <a href="docs/screens-1.png"><img src="docs/screens-1.png" width="560" alt="Month view, year view and the day sheet in phone frames"></a>
</p>

## Download

Get the latest signed APK from the
[Releases page](https://github.com/harilvfs/npltz-android/releases/latest) and
open it on your phone. You may need to allow installs from your browser or file
manager.

<p align="center">
  <a href="https://github.com/harilvfs/npltz-android/releases/latest/download/npltz-android.apk">
    <img src="docs/assets/qr-scan.webp" width="230" alt="Animated phone scanning a QR code to download the latest Npltz APK">
  </a>
</p>
<p align="center"><sub>Scan with your phone to download the latest APK.</sub></p>

After installing, Npltz updates itself in place: open **Settings → Check for
updates**, and it downloads the new signed APK and opens the installer directly.
Release APKs use the same signing key, so updates keep your events and settings.

<p>
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium%3A%2F%2Fapp%2F%257B%2522id%2522%253A%2522com.harilvfs.npltz%2522%252C%2522url%2522%253A%2522https%253A%252F%252Fgithub.com%252Fharilvfs%252Fnpltz-android%2522%252C%2522author%2522%253A%2522harilvfs%2522%252C%2522name%2522%253A%2522Npltz%2522%257D"><img src="docs/assets/badge_obtainium.png" alt="Get it on Obtainium" height="56"></a>
<a href="https://zapstore.dev/apps/com.harilvfs.npltz"><img src="docs/assets/badge_zapstore.png" alt="Get it on Zapstore" height="56"></a>
</p>

## Features

- Bikram Sambat month and year views, with the matching AD date under each day.
- Events, notes and reminders, plus search by BS year, month or full date.
- Daily date notifications and date, month and greeting widgets.
- Nine Material 3 themes, four text sizes and English/Nepali scripts.
- Offline calendar data for 1975–2100 BS, with no ads or tracking.

Controls, device notes, screenshots and every other feature are on the
[website](https://harilvfs.github.io/npltz-android/).

## Build

Requires JDK 17+, an Android SDK with platform 35 and build-tools 36.0.0, and
`python3`.

```sh
python3 build.py              # build the debug APK to dist/npltz-android.apk
python3 build.py --install    # build and install on a connected phone via adb
python3 build.py --test       # run the calendar checks only
```

For SDK setup, the in-app data pipeline and the full build notes, see the
[website guide](https://harilvfs.github.io/npltz-android/#build).

## Contributing

Bug reports and pull requests are welcome. Open an issue in the
[issue tracker](https://github.com/harilvfs/npltz-android/issues) or use
Settings → Report a bug in the app. Read the full
[contributing notes](https://harilvfs.github.io/npltz-android/#contribute) and
the [Code of Conduct](.github/CODE_OF_CONDUCT.md) before you start.

## License

Copyright (C) 2026 Hari Chalise.

Npltz for Android is released under the
[GNU General Public License v3.0](LICENSE). The original npltz terminal project
is MIT licensed; this Android app is GPL-3.0.

---

Made with ❤️ by Hari Chalise in Nepal.
