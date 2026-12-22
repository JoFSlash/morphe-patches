# TradingView patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [TradingView](https://play.google.com/store/apps/details?id=com.tradingview.tradingviewapp) Android app, applied with
[Morphe](https://morphe.software).

Works with TradingView <!-- VERSIONS_START -->1.20.88.2.1002635<!-- VERSIONS_END --> on Android 12L or newer, without root.

## Before you install

- **Signing in with Google needs MicroG-RE.** Google only signs in the app signed by its maker, so the patched
  app signs in through [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases) instead of Google Play
  services (keep **GmsCore support** on). Install it and add your Google account to it (MicroG-RE settings >
  Accounts). The other ways to sign in work without it.
- **The patched app replaces the official one.** It is signed with a different key, so uninstall the official
  TradingView first. That deletes the data it only keeps on the phone.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of TradingView from [APKPure](https://apkpure.com/tradingview/com.tradingview.tradingviewapp), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). TradingView is a trademark of its owner. This project isn't affiliated with TradingView or Morphe.
