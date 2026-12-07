# Design language

Vela is calm on purpose. This page is the source of truth for how it looks and moves.

## Principles

1. **Calm over loud.** One accent color per theme. No gradients on the interface, no shadows.
2. **Type leads.** The clock is the hero. Thin weights, generous size.
3. **Colorless by default.** App icons become one-color silhouettes so the home screen feels unified.
4. **Everything moves, gently.** Springs for touch, tweens for entrances. Nothing jumps.
5. **Simple first.** If a feature needs a manual, it is not ready.
6. **Everyone included.** Senior mode is a first class design, not an afterthought.

## Logo

A sail, a hull and a spark. The sail is the launcher: it catches what matters. The spark is the one accent.

| Part | Color |
| --- | --- |
| Tile | `#121212`, corner radius 28 percent |
| Sail and hull | `#F2F2F2` |
| Spark | `#C8F169` |

Keep clear space equal to the spark's diameter around the logo. Do not recolor, stretch or add effects. Files: `assets/logo.svg`, `branding/vela-logo.svg`.

## Color tokens

Every theme defines the same seven tokens.

| Token | Role |
| --- | --- |
| `bg` | Screen background |
| `surface` | Cards, tiles, dock |
| `surfaceHigh` | Raised or pressed surfaces, switches off |
| `ink` | Primary text and icons |
| `muted` | Secondary text |
| `accent` | The single highlight color |
| `onAccent` | Text and icons on the accent |

| Theme | bg | surface | surfaceHigh | ink | muted | accent |
| --- | --- | --- | --- | --- | --- | --- |
| Graphite | `#121212` | `#1C1C1C` | `#2A2A2A` | `#F2F2F2` | `#8E8E8E` | `#C8F169` |
| Paper | `#F2EFE9` | `#E8E4DB` | `#DCD7CB` | `#1C1C1C` | `#7A766D` | `#1C1C1C` |
| Midnight | `#0B1020` | `#141B30` | `#1F2843` | `#E8ECFA` | `#7F8AAD` | `#7C9CFF` |
| Ember | `#1A0F0D` | `#261815` | `#34221E` | `#F7E9E4` | `#A08A83` | `#FF7A59` |
| Mist | `#E3EAEC` | `#D5DEE1` | `#C6D2D6` | `#14262C` | `#5F7780` | `#2F5D6E` |
| Plum | `#17101C` | `#221828` | `#2F2237` | `#F1E8F7` | `#9A87A6` | `#D6A8FF` |

Theme changes fade over 450 ms. Surfaces on the home screen are slightly translucent so the wallpaper stays alive.

## Typography

Vela uses the fonts already on the phone, so there is nothing to download.

| Font | Android family |
| --- | --- |
| Sans | `sans-serif` |
| Condensed | `sans-serif-condensed` |
| Serif | `serif` |
| Mono | `monospace` |
| Casual | `casual` |
| Script | `cursive` |

Weights: Thin 200 for the clock, Light 300 for titles, Regular 400 for body, Medium 500 for labels and buttons.

| Use | Size |
| --- | --- |
| Clock, stack | 96 sp, thin |
| Clock, line | 80 sp, thin |
| Page title | 34 sp, light |
| Section title | 24 to 32 sp, light |
| Body | 16 sp |
| Secondary | 13 to 14 sp |
| App label | 12 sp |

Senior mode multiplies every size by 1.2.

## Shape

| Element | Radius |
| --- | --- |
| Search bar, buttons, chips | Fully rounded |
| Cards and tiles | 24 to 30 dp |
| Sheets and panels | 32 to 36 dp |
| Icon tiles | The user's icon shape |

Icon shapes: Circle, Squircle (a true superellipse), Rounded, Square, Leaf.

## Spacing

Screen margin is 18 to 24 dp. Gaps between cards are 10 to 14 dp. Rows are 56 to 68 dp tall. Touch targets are never smaller than 44 dp, and 60 dp in Senior mode.

## Motion

| Moment | Motion |
| --- | --- |
| Press | Scale to 0.94, spring damping 0.55, stiffness 600 |
| Drawer and Quick tools | Follow the finger, settle with spring damping 0.88, stiffness 380 |
| Home behind a sheet | Scales to 0.94 and fades while a sheet is open |
| Sheets and menus | Slide in with spring damping 0.82, stiffness 420 |
| Settings and Arrange | Slide in from the right, 380 ms, fast out slow in |
| Folders, vault, magnifier | Fade and scale from 0.92 to 1, 300 ms |
| Setup entrances | Rise 56 px and fade, 650 ms, staggered 90 ms |
| Theme change | Color fade, 450 ms |
| App launch | Grows from the icon |

Haptics: a light tick on long-press and on the A to Z rail. Users can turn them off.

## Iconography

- 24 unit grid, 1.8 stroke, round caps and joins
- One color. No fills except dots and the Contrast icon.
- Drawn in code (`KIcons.kt`) so they follow every theme

## Voice

English, short, kind. Say what happens: **Add to folder**, **Hide app**, **Reset your PIN?** No jargon, no exclamation marks.

## Accessibility

- Contrast: every theme keeps ink on background above 7 to 1
- Senior mode: 76 dp icons, 3 columns, names always visible, text plus 20 percent
- Touch: large, forgiving targets and no gesture is the only way to do something. Everything also has a button.
- Motion: gentle and never required to understand the interface
