# Contributing to the Flud patches

Flud is renamed by R8, apart from its activities and its own wrappers around Firebase Analytics and Crashlytics
(`com.delphicoder.flud.analytics` and `.crashlytics`), which "Block tracking" works on. Its ads come from Google's
"next generation" ads SDK, which mediates AppLovin and others. One ad controller in the main screen loads the
banner under the torrent list and shows the full-screen ads. Before either, it asks whether the ads SDK is set up.
"Hide ads" finds that method by the name of the field it reads, `mAdInitializer`, and makes it answer no.

These patches also use code that several apps share:

- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.
- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py flud <flud.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also add
a torrent and let it download for a while.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
