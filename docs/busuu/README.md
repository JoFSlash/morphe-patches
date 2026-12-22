# Busuu patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Busuu](https://play.google.com/store/apps/details?id=com.busuu.android.enc) Android app, applied with
[Morphe](https://morphe.software).

Works with Busuu <!-- VERSIONS_START -->32.53.0(1835651)<!-- VERSIONS_END --> on Android 10 or newer, without root.

## Before you install

- **Signing in with Google needs MicroG-RE.** Google only signs in the app signed by its maker, so the patched
  app signs in through [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases) instead of Google Play
  services (keep **GmsCore support** on). Install it and add your Google account to it (MicroG-RE settings >
  Accounts). The other ways to sign in work without it.
- **The patched app replaces the official one.** It is signed with a different key, so uninstall the official
  Busuu first. That deletes the data it only keeps on the phone.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Busuu from [APKPure](https://apkpure.com/busuu/com.busuu.android.enc), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Busuu is a trademark of its owner. This project isn't affiliated with Busuu or Morphe.
