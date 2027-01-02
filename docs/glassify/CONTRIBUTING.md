# Contributing to the Glassify patches

Glassify is renamed by R8, apart from its activities, its models and PairIP's license check. It starts only after
"Disable PairIP license check", which turns off the Java-only check (there is no native PairIP VM).

Its only ad is AdMob's full-screen ad before a widget is applied. One gate, in a Compose lambda, decides: the first
apply of a session goes through at once, later ones show the ad first, and when no ad loads twice the "Ad not
available" screen offers a few free applies a day. "Hide ads" stops AdMob from loading ads and finds the gate by its
call to `InterstitialAd.show(Activity)`. The gate counts the applies in a static int of the app's ad class (the class of
the static field that holds the loaded ad), and the patch makes it read that count as 0, so every apply is the first.

The file on APKPure only has 32-bit ARM code (armeabi-v7a). The app's own native code is tiny (`libassetkey.so` returns
the keys of its encrypted assets and checks nothing).

These patches also use code that several apps share:

- `shared/AdSdks.kt` stops AdMob's ads from loading.
- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.
- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py glassify <glassify.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also add a
widget to the home screen and apply a few widgets in the app.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
