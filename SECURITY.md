# Security Policy

## Supported versions

| Version | Supported |
| --- | --- |
| Latest release | Yes |
| Older releases | No. Please update. |

## Reporting a vulnerability

Please do not open a public issue for a security problem.

1. Open the **Security** tab of this repository.
2. Choose **Report a vulnerability** and describe what you found.
3. Include your Vela version, Android version and the steps to reproduce.

You will receive a reply as soon as possible. Please give a reasonable time to fix the problem before you share it publicly.

## What is in scope

- Bypassing the hidden apps vault
- Anything that lets another app control Vela
- Data leaving the device
- Permissions used beyond what [docs/PRIVACY.md](docs/PRIVACY.md) describes

## Good to know

- Vela has no internet permission, so it cannot send data anywhere.
- The vault PIN is stored in Vela's private storage on your device so that Vela can show it back to you. It is never sent anywhere.
- Release builds are signed with one stable key. Install Vela only from the official [Releases](https://github.com/MC-MC88/Vela/releases) page.
