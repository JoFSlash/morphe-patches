# Google Drive patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/JoFSlash/morphe-patches/total)](https://github.com/JoFSlash/morphe-patches/releases)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for [Google Drive](https://play.google.com/store/apps/details?id=com.google.android.apps.docs), applied with
[Morphe](https://morphe.software). The patched app is installed next to the official Drive and signs in through
MicroG-RE.

Works with Google Drive <!-- VERSIONS_START -->2.26.492.0.all.alldpi<!-- VERSIONS_END --> on Android 12L or newer.
No root needed.

- **Opens on your files:** always the Files tab, or another one you choose.
- **Black theme:** a pure black background in the dark theme (off by default).
- **App lock:** asks for your fingerprint or the phone's PIN (off by default).
- **Fewer promos:** no Google One banners, Get more storage button or pop-ups; Gemini can be hidden too.
- **Tidier:** the scan button and the tabs you don't use can be hidden.

More storage and paid Google One or Gemini features are not part of these patches: Google's servers decide about
those.

## Before you install

- **Install MicroG-RE first.** Get [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) (`app.revanced.android.gms`) and
  add your Google account in it. The patched Drive uses the accounts in MicroG-RE, not the phone's.
- **The official Drive stays.** It is a system app on most phones and can't be replaced, so the patched app has its
  own package name and is called Drive Clone.
- **Both apps work on the same files.** What you delete in one is gone in the other too.
- **Links open in the official app.** Android opens `drive.google.com` links in the official Drive.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software), and MicroG-RE with your account.
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone, or add
   `https://github.com/JoFSlash/morphe-patches` under sources in Morphe Manager.
3. Download a supported version as an APKM file from
   [APKMirror](https://www.apkmirror.com/apk/google-inc/drive/), pick it in Morphe Manager, then pick the patches.
4. Tap Install. Android asks you to allow Morphe Manager to install unknown apps.

## Patches

<!-- PATCHES_START -->
<!-- PATCHES_END -->

## FAQ

**What works?**
Tried on a phone: signing in, the file list, image preview, upload, download, offline files and the bin. Scanning,
sharing, notifications and opening files in Docs, Sheets and Slides aren't tried yet.

**Something doesn't work.**
Please [open an issue](https://github.com/JoFSlash/morphe-patches/issues/new?template=bug_report.yml) with the
app's version, and leave out your name, file names and any personal details.

## License

[GPLv3](../../LICENSE). Google Drive is a trademark of Google LLC. This project isn't affiliated with Google or
Morphe.
