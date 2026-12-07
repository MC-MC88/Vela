# Contributing to Vela

Thank you for caring about Vela. This page explains how to help.

Vela is proprietary software owned by MC88 (see [LICENSE](LICENSE)). Bug reports, ideas and feedback are always welcome. Code contributions are reviewed case by case and are accepted only after the contributor agrees that MC88 may use the contribution as part of Vela.

## Ways to help

| You want to | Do this |
| --- | --- |
| Report a bug | Open an issue with the **Bug report** form |
| Suggest a feature | Open an issue with the **Feature request** form |
| Ask a question | Open an issue and add the `question` label |
| Report a security problem | Follow [SECURITY.md](SECURITY.md). Do not open a public issue. |
| Send code | Open an issue first and describe the change. Wait for a reply before you start. |

## Before you open a bug report

1. Update to the [latest release](https://github.com/MC-MC88/Vela/releases/latest).
2. Search existing issues.
3. Note your Vela version (Settings, About), your Android version and your phone model.
4. Write the exact steps. A screenshot or a short screen recording helps a lot.

## Development setup

- JDK 17
- Android Studio Hedgehog or newer, or the GitHub Actions workflow described in [docs/BUILDING.md](docs/BUILDING.md)
- Android 9 (API 28) or newer device or emulator

```bash
git clone https://github.com/MC-MC88/Vela.git
cd Vela
./gradlew assembleDebug
```

## Project rules

These rules keep Vela consistent. Pull requests that break them are asked to change.

**Code**
- Kotlin and Jetpack Compose only. No XML layouts.
- No comments in source files. Name things so the code explains itself.
- No new dependencies without a discussion. Vela stays small.
- No internet permission, analytics, ads or trackers. Ever.
- Every string a user can see is English and short.
- Keep functions small. Prefer state in `SettingsStore` and the `ui` composables over new global objects.

**Design**
- Follow [docs/DESIGN.md](docs/DESIGN.md): the color tokens, spacing, radius scale and motion values.
- Icons are drawn in the `KIcons.kt` 24 unit grid with a 1.8 stroke and round caps.
- Touch targets are at least 44 dp. Senior mode targets are at least 60 dp.
- Everything that appears or changes should move. Use the shared spring and tween values.
- Every new screen must work in all six themes and in Senior mode.

**Git**
- Branch names: `feature/short-name`, `fix/short-name`, `docs/short-name`.
- Commit messages follow Conventional Commits: `feat: add folder rename`, `fix: keep dock order`, `docs: update guide`.
- One idea per pull request.

## Pull request checklist

- [ ] The app builds with `./gradlew assembleDebug`
- [ ] Tested on a real device
- [ ] Tested in at least two themes, and in Senior mode if the screen changed
- [ ] No comments, no unused code, no new warnings you introduced
- [ ] `CHANGELOG.md` has an entry under **Unreleased**
- [ ] Screenshots attached if the UI changed

## Code of conduct

Everyone taking part is expected to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
