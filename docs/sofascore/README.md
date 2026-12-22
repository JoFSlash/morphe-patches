# Sofascore patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Sofascore](https://play.google.com/store/apps/details?id=com.sofascore.results) Android app, applied with
[Morphe](https://morphe.software).

Works with Sofascore <!-- VERSIONS_START -->26.12.14<!-- VERSIONS_END --> on Android 12L or newer, without root.

## Before you install

- **Signing in with Google needs MicroG-RE.** Google only signs in the app signed by its maker, so the patched
  app signs in through [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases) instead of Google Play
  services (keep **GmsCore support** on). Install it and add your Google account to it (MicroG-RE settings >
  Accounts). The other ways to sign in work without it.
- **The patched app replaces the official one.** It is signed with a different key, so uninstall the official
  Sofascore first. That deletes the data it only keeps on the phone.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Sofascore from [APKPure](https://apkpure.com/sofascore/com.sofascore.results), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Sofascore is a trademark of its owner. This project isn't affiliated with Sofascore or Morphe.
