# Screenshots

Every image in the README already has a placeholder with the final file name. To add a real screenshot, upload your file with **exactly the same name** into the same folder. It replaces the placeholder.

## Rules for every shot

- One phone, portrait, the same one for every image. Use the full native size.
- One calm wallpaper for all main shots. A dark, quiet photo you own or a public domain one. No faces, no brands.
- Clean status bar: full signal, battery above 60 percent, no notification icons. Turn on Do not disturb.
- No personal data. Use a test calendar event, for example **Design review**, and a neutral note such as **Call Sara at 6**.
- The same set of apps in every shot: Phone, Messages, Chrome, Camera in the dock. Gallery, Maps, Clock and Settings as favorites.
- PNG, under 1 MB each. Compress at squoosh.app if needed.
- Do not edit or add frames. The README adds the layout.

## The shot list

Take these 10 first. They tell the whole story in a good order, so a reader never sees two similar images.

| # | File | Scene | Set it up like this | Theme |
| --- | --- | --- | --- | --- |
| 1 | `01-home.png` | The hero. Home screen. | Stack clock. Next event, battery and note visible. Four favorites. Dock full. | Midnight |
| 2 | `02-quick-tools.png` | Quick tools open | Swipe down and let it open fully. Turn Torch and Wi-Fi on so two tiles are lit. | Graphite |
| 3 | `03-drawer.png` | Drawer with the A to Z rail | Open the drawer, scroll to the middle, show the rail on the right. | Graphite |
| 4 | `04-folders.png` | An open folder | Create a folder named **Social** with four apps. Open it. | Plum |
| 5 | `05-vault.png` | Hidden apps | Open the vault. Show two hidden apps and the PIN card with the dots hidden. | Graphite |
| 6 | `06-settings.png` | Settings, top | Scroll to the top so the theme carousel and the mode card show. | Paper |
| 7 | `07-senior-home.png` | Senior mode home | Senior mode on. Line clock. Three big apps. Quick tools button visible. | Paper |
| 8 | `08-senior-tools.png` | Senior Quick tools | The large tiles with the default eight tools. | Paper |
| 9 | `09-magnifier.png` | Magnifier | Point at a printed page or a medicine label. Zoom in. Light off. | Any |
| 10 | `10-setup.png` | Setup, welcome | The first step after the logo animation finishes. | Graphite |

## Optional: one phone per theme

Six more images show each theme on the same home screen. Same wallpaper, same apps.

`themes/graphite.png`, `themes/paper.png`, `themes/midnight.png`, `themes/ember.png`, `themes/mist.png`, `themes/plum.png`

Use the Line clock and the same widgets for all six so the only thing that changes is the theme.

## Tips for hard shots

| Shot | Trick |
| --- | --- |
| Quick tools is open and the screenshot button closes it | Use the phone's own screenshot buttons, not the tool |
| The A to Z rail needs a finger on it | Record the screen, then pause on the frame and take a screenshot of it |
| Magnifier | Place the phone on a table so it stays still |
| Vault | Never show a real PIN. Use a test PIN and keep the eye closed. |

## Optional: short videos

Three clips of 6 to 8 seconds make the page feel alive. Record the screen, then convert to a GIF or WebP under 5 MB.

| Clip | What to show |
| --- | --- |
| `swipe-up.gif` | Swipe up to the drawer, type two letters, open an app |
| `quick-tools.gif` | Swipe down, toggle the torch, change brightness |
| `themes.gif` | Settings, tap through all six themes |

Put them in `screenshots/` and add them to the README with `<img src="screenshots/swipe-up.gif" width="220">`.

## When to retake

Retake a screenshot whenever the screen it shows changes in a release. Add that to the release checklist in [RELEASING.md](RELEASING.md).
