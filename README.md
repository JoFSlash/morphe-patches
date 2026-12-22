# Patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/JoFSlash/morphe-patches/total)](https://github.com/JoFSlash/morphe-patches/releases)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](LICENSE)
[![Support: Buy Me a Coffee](https://img.shields.io/badge/support-Buy%20Me%20a%20Coffee-ffdd00?logo=buymeacoffee&logoColor=white)](https://buymeacoffee.com/jofslash)

Patches for Android apps, applied with [Morphe](https://morphe.software). One patch source for all of them: add it
once in Morphe Manager and pick the app you want to patch. No root needed.

<!-- APPS_START -->
<table>
<tr>
  <td align="center" width="120"><a href="docs/booking/README.md"><img src="docs/booking/icon.png" width="64" height="64" alt=""><br>Booking.com</a></td>
  <td align="center" width="120"><a href="docs/google-drive/README.md"><img src="docs/google-drive/icon.png" width="64" height="64" alt=""><br>Google Drive</a></td>
  <td align="center" width="120"><a href="docs/google-health/README.md"><img src="docs/google-health/icon.png" width="64" height="64" alt=""><br>Google Health</a></td>
  <td align="center" width="120"><a href="docs/imdb/README.md"><img src="docs/imdb/icon.png" width="64" height="64" alt=""><br>IMDb</a></td>
  <td align="center" width="120"><a href="docs/kaloricke-tabulky/README.md"><img src="docs/kaloricke-tabulky/icon.png" width="64" height="64" alt=""><br>Kalorické Tabulky</a></td>
  <td align="center" width="120"><a href="docs/listonic/README.md"><img src="docs/listonic/icon.png" width="64" height="64" alt=""><br>Listonic</a></td>
</tr>
<tr>
  <td align="center" width="120"><a href="docs/quora/README.md"><img src="docs/quora/icon.png" width="64" height="64" alt=""><br>Quora</a></td>
  <td align="center" width="120"><a href="docs/speedtest/README.md"><img src="docs/speedtest/icon.png" width="64" height="64" alt=""><br>Speedtest</a></td>
  <td align="center" width="120"><a href="docs/steam/README.md"><img src="docs/steam/icon.png" width="64" height="64" alt=""><br>Steam</a></td>
  <td align="center" width="120"><a href="docs/thecryptoapp/README.md"><img src="docs/thecryptoapp/icon.png" width="64" height="64" alt=""><br>The Crypto App</a></td>
  <td align="center" width="120"><a href="docs/wikipedia/README.md"><img src="docs/wikipedia/icon.png" width="64" height="64" alt=""><br>Wikipedia</a></td>
  <td align="center" width="120"><a href="docs/yalla-shoot/README.md"><img src="docs/yalla-shoot/icon.png" width="64" height="64" alt=""><br>Yalla Shoot</a></td>
</tr>
<tr>
  <td align="center" width="120"><a href="docs/youtubekids/README.md"><img src="docs/youtubekids/icon.png" width="64" height="64" alt=""><br>YouTube Kids</a></td>
</tr>
</table>
<!-- APPS_END -->

Each app's page lists its patches, the supported app versions and what to know before you install.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone, or add
   `https://github.com/JoFSlash/morphe-patches` under sources in Morphe Manager. The patches are also listed in
   the community [Morphe patch index](https://morphe-patches.software/).
3. Download a supported version of the app as an APKM file from APKMirror (the app's page links the right one;
   Kalorické Tabulky and Listonic aren't there, their pages say where to get them), pick it in Morphe Manager, then pick the
   patches you want.
4. Uninstall the Play Store version before installing the patched one, unless you patch a clone. The patched app
   is signed with a different key, so Android won't install it over the original.

## Updating

- **New patches:** a new version of these patches comes out every Saturday when something changed. An urgent fix
  can come out sooner. There are no pre-releases: "Pre-release patches" in Morphe Manager gets the same versions.
  Morphe Manager then marks the patched app with an Update badge: patch the same app file again and install it over the patched app.
  No need to uninstall, and your settings stay.
- **New app version:** a patched app doesn't update from the Play Store. Wait until a release of these patches
  lists the new version as supported, then patch that version the same way.
- **The app stops accepting your version** (Quora shows "Upgrade Needed"): patch the newest supported version and
  install it over the old one.

## Moved here

Until November 2026 each app had its own repository: `JoFSlash/quora-patches` (now this one, renamed),
`JoFSlash/booking-patches` and `JoFSlash/google-health-patches`. Their history, issues and patches are here now.

- **Quora:** nothing to do. The old address leads here and Morphe Manager keeps updating the patches.
- **Booking.com and Google Health:** the old repositories are deleted, so Morphe Manager shows an error for the
  old source. Remove the old source and add this one (step 2 above).
  Then patch the app again with this source and install it over the patched app; you stay signed in and keep
  your settings, including Booking.com's watched prices.

## Building

You need JDK 21 and a GitHub token with `read:packages`
(see the [Morphe docs](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/1_setup.md)).

```bash
./gradlew :patches:buildAndroid
```

The bundle ends up in `patches/build/libs/patches-*.mpp`. Each app has its own patches in
`patches/src/main/kotlin/app/jofslash/patches/<app>/` and its own extension in `extensions/<app>/`, so a patched
app only gets its own code. See [CONTRIBUTING.md](CONTRIBUTING.md).

## Support

The patches are free and stay free. If you want to support my open-source work, you can
[buy me a coffee](https://buymeacoffee.com/jofslash).

## License

<!-- OWNERS_START -->
[GPL-3.0](LICENSE), see also [NOTICE](NOTICE). Not affiliated with Amazon, Booking.com, Fitbit, Google, IMDb, Kalorické Tabulky, Listonic, Ookla, Quora, TrustSwap, Valve, Wikimedia Foundation, Yalla Group or YouTube, or with the Morphe project.
<!-- OWNERS_END -->
