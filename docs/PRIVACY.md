# Privacy

Vela is built so that your data never leaves your phone.

## In short

- **No ads.**
- **No trackers, no analytics, no crash reporting.**
- **No internet permission.** Vela cannot send anything anywhere.
- **No accounts.**

## What Vela stores

Vela keeps its settings in private app storage on your phone. Other apps cannot read it.

| Data | Why |
| --- | --- |
| Theme, font, layout and other preferences | To look the way you chose |
| Dock, favorites, folders and custom order | To remember your arrangement |
| Hidden app list | To keep them hidden |
| Vault PIN | Stored on your device so Vela can show it back to you. Never sent anywhere. |
| Quick note | The text you typed |

Clearing Vela's storage in Android settings deletes all of it.

## What Vela reads

| Source | When | Purpose |
| --- | --- | --- |
| Installed apps list | Always | To show your apps |
| Calendar | Only if you allow it | To show your next event. Read only. Nothing is saved. |
| Battery level | Always | The battery widget |
| Camera | Only while the Magnifier is open | To show the live view. Nothing is recorded or saved. |

## Permissions in detail

| Permission | Required | Notes |
| --- | --- | --- |
| Read calendar | Optional | Next event widget |
| Modify system settings | Optional | Brightness and auto-rotate |
| Accessibility service | Optional | Only performs two actions: lock screen and take screenshot. Vela does not read, store or analyze your screen. |
| Camera | Optional | Magnifier only |
| Request delete packages | Normal | Opens Android's uninstall screen |
| Wi-Fi state | Normal | Shows whether Wi-Fi is on |
| Vibrate | Normal | Haptic feedback |

## Questions

Open an issue on GitHub. For a security problem, read [SECURITY.md](../SECURITY.md).
