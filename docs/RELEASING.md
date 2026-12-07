# Releasing Vela

A simple routine that keeps every version organized and every APK installable over the last one.

## Versioning

Vela uses [Semantic Versioning](https://semver.org/): `MAJOR.MINOR.PATCH`.

| Change | Bump | Example |
| --- | --- | --- |
| Bug fix, small polish | PATCH | 1.1.0 to 1.1.1 |
| New feature that does not break anything | MINOR | 1.1.1 to 1.2.0 |
| A redesign or a breaking change to saved settings | MAJOR | 1.2.0 to 2.0.0 |

**Version code** is calculated, never guessed: `MAJOR x 10000 + MINOR x 100 + PATCH`.

| Version | versionCode |
| --- | --- |
| 1.1.0 | 10100 |
| 1.1.1 | 10101 |
| 1.2.0 | 10200 |
| 2.0.0 | 20000 |

A higher version code is required for Android to accept an update.

## The routine

Follow these steps for every new version.

### 1. Build the update
Prepare the changed files, zip them with their folders as `Vela-update.zip`, upload it to the repository root and run **Apply Update and Build**.

### 2. Test the APK
Install the artifact over the previous version. Walk the checklist below.

### 3. Prepare the release files
In one commit:
- Bump `versionCode` and `versionName` in `app/build.gradle.kts`
- Move the **Unreleased** entries in `CHANGELOG.md` under a new heading `## [X.Y.Z] - YYYY-MM-DD`
- Refresh screenshots if the UI changed (see [SCREENSHOTS.md](SCREENSHOTS.md))

### 4. Publish
1. Open **Releases**, then **Draft a new release**.
2. **Choose a tag**, type `vX.Y.Z` and choose **Create new tag**.
3. Title: `Vela X.Y.Z`.
4. Paste the changelog entry as the description.
5. Press **Publish release**.

The **Release** workflow builds the app and attaches `Vela-vX.Y.Z.apk` to the release within a few minutes.

### 5. Clean up
Run the **Cleanup** workflow to delete old runs and artifacts.

## Release checklist

- [ ] Installs over the previous version without uninstalling
- [ ] Setup runs from the beginning
- [ ] Home: all three clocks, all widgets
- [ ] Drawer: search, A to Z rail, pull down to close
- [ ] Quick tools: torch, silent, brightness, screenshot, Magnifier
- [ ] Folder: create, rename, add, remove, dissolve
- [ ] Arrange: drag in all three tabs
- [ ] Vault: hide, open, show PIN, unhide, forgot PIN
- [ ] Senior mode: on, off, Quick tools button
- [ ] Two themes, one light and one dark
- [ ] Double tap to lock works with Accessibility on
- [ ] Press Home from every screen
- [ ] Rotate the phone does nothing strange (Vela is portrait only)

## Hotfixes

For an urgent bug: fix, bump PATCH, update the changelog, publish. Do not bundle new features into a hotfix.

## Commit messages

Use Conventional Commits so history reads like a changelog.

| Prefix | Meaning |
| --- | --- |
| `feat:` | New feature |
| `fix:` | Bug fix |
| `docs:` | Documentation only |
| `refactor:` | Code change with no behavior change |
| `chore:` | Build, workflows, housekeeping |

## Release notes template

```markdown
## Vela X.Y.Z

### Added
- 

### Changed
- 

### Fixed
- 

Install: download `Vela-vX.Y.Z.apk` below. Updates install over the previous version.
```

## Keeping Actions tidy

- The **Build** workflow keeps artifacts for 14 days.
- Run **Cleanup** after each release. It keeps the five newest runs and deletes the rest.
- Never edit the version in more than `app/build.gradle.kts`. Settings reads it from the installed app.
