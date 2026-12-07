# Architecture

Vela is a single Android module written in Kotlin with Jetpack Compose. There are no XML layouts and no Material components. Every control is custom.

## At a glance

| | |
| --- | --- |
| Language | Kotlin 1.9 |
| UI | Jetpack Compose, compiler 1.5.8, BOM 2024.02 |
| Min SDK | 28 (Android 9) |
| Target and compile SDK | 34 |
| Build | Gradle 8.7, AGP 8.2, JDK 17 |
| Extra libraries | CameraX 1.3.1, for the Magnifier only |

## Source map

```text
app/src/main/java/com/mc88/vela/
├── MainActivity.kt           Activity, Home intent handling, resume tick
├── data/
│   ├── AppInfo.kt            AppInfo, app loading, default dock apps, sorting
│   ├── IconStore.kt          Monochrome masks and original-color icon bitmaps
│   ├── LauncherViewModel.kt  App list, package change receiver
│   ├── SettingsStore.kt      Every preference as Compose state, folders
│   └── ToolCatalog.kt        The 14 Quick tools and their defaults
├── system/
│   ├── QuickToolsController.kt   Torch, radios, brightness, system panels
│   ├── SystemActions.kt          Launching, permissions, calendar, PIN hash
│   └── VelaAccessibilityService.kt   Lock screen and screenshot
└── ui/
    ├── VelaRoot.kt           Providers, theme, fonts, senior scale, setup or launcher
    ├── LauncherRoot.kt       Layers, gestures, back handling
    ├── theme/Theme.kt        Themes, fonts, CompositionLocals
    ├── components/           Text, controls, icons, app glyphs, previews
    ├── home/                 Home layout, clocks, widgets
    ├── drawer/               Drawer and A to Z rail
    ├── tools/                Quick tools panel, Magnifier
    ├── menu/                 App menu and folder picker
    ├── folders/              Folder overlay
    ├── arrange/              Drag to reorder
    ├── vault/                PIN pad and hidden apps
    ├── settings/             Settings
    └── setup/                First launch
```

## How it fits together

```text
MainActivity
   └── VelaRoot ── provides theme, fonts, settings, time, density
          ├── SetupScreen        (until setup is done)
          └── LauncherRoot       (layers, back to front)
                 ├── Home
                 ├── Drawer
                 ├── Quick tools
                 ├── Folder
                 ├── App menu and Folder picker
                 ├── Settings, Arrange
                 ├── Vault
                 └── Magnifier
```

`LauncherRoot` is one `Box`. Each screen is a layer that is shown or hidden. This keeps transitions fluid and lets the home screen stay alive behind sheets.

## State

- **Preferences.** `SettingsStore` wraps `SharedPreferences`. Each setting is a delegated property backed by Compose state, so changing a value updates the screen and saves it in one step.
- **Folders** are stored as a small JSON string and parsed on read.
- **Derived values.** Senior mode never overwrites your Standard settings. The UI reads `uiIconSize`, `uiColumns` and `uiLabels`, which return the Senior values when Senior mode is on.
- **Apps.** `LauncherViewModel` loads launchable apps and refreshes when packages are installed, removed or changed.

## Gestures and motion

The drawer and Quick tools panel are driven by two `Animatable` progress values from 0 to 1. A vertical drag on the home layer moves one of them. Releasing settles with a spring. The drawer also uses nested scrolling, so pulling down at the top of the list closes it.

Rendering reads the progress values inside `graphicsLayer`, so dragging does not recompose the screen.

## Icons

`IconStore` builds two things per app, both cached:

1. **A mask** for the colorless look. It uses the Android 13 themed icon when available, otherwise the foreground layer. If the foreground is a solid square, it falls back to luminance. The mask is white with alpha, and Compose tints it with the theme color at draw time, so changing theme costs nothing.
2. **A color bitmap** for Original app colors.

## Senior mode

One flag changes the experience without forking the UI:

- `VelaRoot` multiplies the font scale by 1.2 through `LocalDensity`
- `SettingsStore` exposes `ui*` values for icon size, columns and labels
- The home screen hides the note widget and shows the Quick tools button
- Quick tools uses large tiles and a separate tool list

## System integration

| Need | How |
| --- | --- |
| Be the home app | `HOME` intent filter and the role request |
| Wallpaper | Window theme with `windowShowWallpaper` |
| Lock and screenshot | Accessibility service performing global actions |
| Torch | `CameraManager.setTorchMode` and a torch callback |
| Brightness, rotation | `Settings.System`, with the write settings permission |
| Wi-Fi, data, Hotspot | Opens the right system screen |
| Magnifier | CameraX preview with linear zoom and torch |

## Testing

There are no automated UI tests yet. Before a release, walk through the checklist in [RELEASING.md](RELEASING.md).
