# Releasing

1. Put the changed files in `Vela-update.zip`, keeping their folder paths.
2. Optional: add `RELEASE_NOTES.md` to the zip. To remove files, add a `.delete` file with one path per line.
3. Upload the zip to the root of the repository.
4. Open Actions, choose **Release**, pick patch, minor or major, and run it once.

The workflow applies the zip, raises the version, builds a signed APK, publishes the release and updates the website.

Workflow files cannot be changed through the zip. Edit them on GitHub.

The signing key lives only in the repository secrets `KEYSTORE_BASE64` and `KEY_PASSWORD`. Keep a private backup and never commit it.
