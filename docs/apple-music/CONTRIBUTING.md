# Contributing to the Apple Music patches

Apple Music's own classes mostly keep their names (`com.apple.android.music`), but much of the app, playback and its
DRM included, is native code. The patches leave that, the subscription and Apple's own usage data (which the app's
privacy settings control) alone. The upgrade offers in the app's code are for people without a subscription; what a
subscriber sees in Home, New and Radio comes from Apple's servers.

Google Play's signing key signs the app for Android 13 and newer, Apple's own key for older versions.

These patches also use code that several apps share:

- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.
- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py apple-music <apple-music.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also sign
in and play a few songs, a downloaded one too.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
