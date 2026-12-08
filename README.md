<p align="center">
  <img src="assets/banner.svg" alt="Vela, a calm home for your phone" width="100%">
</p>

<p align="center">
  <a href="https://github.com/MC-MC88/Vela/releases/latest"><img alt="Release" src="https://img.shields.io/github/v/release/MC-MC88/Vela?style=flat-square&labelColor=121212&color=C8F169"></a>
  <a href="https://github.com/MC-MC88/Vela/actions/workflows/release.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/MC-MC88/Vela/release.yml?style=flat-square&labelColor=121212&label=build"></a>
  <img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B-C8F169?style=flat-square&labelColor=121212">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-1.9-C8F169?style=flat-square&labelColor=121212&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-100%25-C8F169?style=flat-square&labelColor=121212&logo=jetpackcompose&logoColor=white">
  <img alt="No ads" src="https://img.shields.io/badge/100%25-No%20Ads-C8F169?style=flat-square&labelColor=121212">
  <img alt="License" src="https://img.shields.io/badge/License-All%20Rights%20Reserved-C8F169?style=flat-square&labelColor=121212">
</p>

<p align="center">
  <b>Vela</b> is an Android launcher built around one idea: your home screen should feel calm.<br>
  Colorless icons that follow your theme. Quick tools one swipe away. Hidden apps behind your own PIN.<br>
  And a Senior mode designed for the people who need a phone to be simple.
</p>

<p align="center"><img src="assets/divider.svg" alt="" width="100%"></p>

**Website:** https://mc-mc88.github.io/Vela/

## See it

<table>
<tr>
<td align="center"><img src="screenshots/01-home.png" width="170" alt="Home"><br><sub><b>Home</b><br>Clock, widgets, dock</sub></td>
<td align="center"><img src="screenshots/02-quick-tools.png" width="170" alt="Quick tools"><br><sub><b>Quick tools</b><br>One swipe down</sub></td>
<td align="center"><img src="screenshots/03-drawer.png" width="170" alt="App drawer"><br><sub><b>App drawer</b><br>Search and A to Z</sub></td>
<td align="center"><img src="screenshots/04-folders.png" width="170" alt="Folders"><br><sub><b>Folders</b><br>Keep things tidy</sub></td>
<td align="center"><img src="screenshots/07-senior-home.png" width="170" alt="Senior mode"><br><sub><b>Senior mode</b><br>Big, clear, simple</sub></td>
</tr>
</table>

<details>
<summary><b>More screens</b></summary>
<br>
<table>
<tr>
<td align="center"><img src="screenshots/05-vault.png" width="170" alt="Hidden apps"><br><sub><b>Hidden apps</b><br>Your private vault</sub></td>
<td align="center"><img src="screenshots/06-settings.png" width="170" alt="Settings"><br><sub><b>Settings</b><br>Make it yours</sub></td>
<td align="center"><img src="screenshots/08-senior-tools.png" width="170" alt="Senior Quick tools"><br><sub><b>Senior tools</b><br>Large, customizable</sub></td>
<td align="center"><img src="screenshots/09-magnifier.png" width="170" alt="Magnifier"><br><sub><b>Magnifier</b><br>Read anything</sub></td>
<td align="center"><img src="screenshots/10-setup.png" width="170" alt="Setup"><br><sub><b>Setup</b><br>First launch</sub></td>
</tr>
</table>
</details>

## Highlights

<p align="center"><img src="assets/features.svg" alt="Vela features" width="100%"></p>

## Clocks

<p align="center"><img src="assets/clocks.svg" alt="Stack, Line and Analog clocks" width="100%"></p>

## Quick tools

<p align="center"><img src="assets/quick-tools.svg" alt="Fourteen Quick tools" width="100%"></p>

Choose which tools you want, in Standard mode and in Senior mode, from **Settings, Quick tools**.

## Gestures

<p align="center"><img src="assets/gestures.svg" alt="Vela gestures" width="100%"></p>

| Gesture | Result |
| --- | --- |
| Swipe up | Open the app drawer (Home + Apps layout) |
| Tap the search bar | Open the drawer with the keyboard ready |
| Swipe down | Open Quick tools |
| Double tap an empty spot | Lock the screen |
| Long-press an empty spot | Open Settings |
| Long-press the clock | Open the hidden vault |
| Long-press an app | Pin, add to dock, add to folder, hide, info, uninstall |
| Press Home | Close everything and return to the first page |

## Themes

<p align="center"><img src="assets/themes.svg" alt="Six Vela themes" width="100%"></p>

<details>
<summary><b>Every theme on a real phone</b></summary>
<br>
<table>
<tr>
<td align="center"><img src="screenshots/themes/graphite.png" width="140" alt="Graphite"><br><sub>Graphite</sub></td>
<td align="center"><img src="screenshots/themes/paper.png" width="140" alt="Paper"><br><sub>Paper</sub></td>
<td align="center"><img src="screenshots/themes/midnight.png" width="140" alt="Midnight"><br><sub>Midnight</sub></td>
<td align="center"><img src="screenshots/themes/ember.png" width="140" alt="Ember"><br><sub>Ember</sub></td>
<td align="center"><img src="screenshots/themes/mist.png" width="140" alt="Mist"><br><sub>Mist</sub></td>
<td align="center"><img src="screenshots/themes/plum.png" width="140" alt="Plum"><br><sub>Plum</sub></td>
</tr>
</table>
</details>

## Install

1. Open the [latest release](https://github.com/MC-MC88/Vela/releases/latest) on your phone.
2. Download `Vela.apk`.
3. Open the file. If Android asks, allow installs from your browser or file manager.
4. Open Vela and follow the short setup. It ends by asking you to make Vela your home app.

> **Updating from an older test build?** Uninstall it first, once. The signing key changed once when releases moved to a private key. From then on, every release uses the same key, so updates install in place and keep all your settings.

## What Vela asks for

Everything below is optional. Vela works without it.

| Permission | Used for |
| --- | --- |
| Calendar | The next event widget |
| Modify system settings | Brightness and auto-rotate inside Quick tools |
| Accessibility service | Double tap to lock, and the screenshot tool. Vela never reads your screen. |
| Camera | The Magnifier, requested the first time you open it |

Vela declares **no internet permission**. See [docs/PRIVACY.md](docs/PRIVACY.md).

## Documentation

| Document | What is inside |
| --- | --- |
| [User guide](docs/USER_GUIDE.md) | Every feature, step by step |
| [Features](docs/FEATURES.md) | Standard mode and Senior mode side by side |
| [Design language](docs/DESIGN.md) | Colors, type, motion and the rules behind them |
| [Architecture](docs/ARCHITECTURE.md) | How the code is organized |
| [Building](docs/BUILDING.md) | Build from your phone or your computer |
| [Releasing](docs/RELEASING.md) | The routine for shipping a new version |
| [Screenshots](docs/SCREENSHOTS.md) | The shot list for this repository |
| [Privacy](docs/PRIVACY.md) | What Vela stores and what it never does |
| [Changelog](CHANGELOG.md) | What changed in each version |
| [Contributing](CONTRIBUTING.md) | How to report, suggest and contribute |
| [Security](SECURITY.md) | Reporting a vulnerability |

## Build from source

```bash
git clone https://github.com/MC-MC88/Vela.git
cd Vela
./gradlew assembleDebug
```

Requires JDK 17. The APK is written to `app/build/outputs/apk/debug/`. No computer? The repository builds itself with GitHub Actions. See [docs/BUILDING.md](docs/BUILDING.md).

## Roadmap

- [x] Setup, Home, Drawer, Quick tools, Hidden apps, Settings
- [x] Six themes, three clocks, fonts, icon shapes
- [x] Folders and custom app order
- [x] Senior mode with original app colors
- [x] Magnifier and customizable Quick tools
- [ ] Colorless icon pack
- [ ] Backup and restore of settings
- [ ] Custom actions for gestures
- [ ] More widgets
- [ ] Signed release channel with in-app update check

## License

Copyright © 2026 MC88. All rights reserved. See [LICENSE](LICENSE).

<p align="center"><img src="assets/divider.svg" alt="" width="100%"></p>

<p align="center"><sub>Designed and built by <b>MC88</b>. 100% no ads.</sub></p>
