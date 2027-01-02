# Contributing to the BlueMail patches

BlueMail is a React Native app. Its ads come from AdMob through react-native-google-mobile-ads, whose classes
(`io.invertase.googlemobileads`) keep their names, while AdMob's own classes are renamed. "Hide ads" works on the
library's classes, not on AdMob's. Its code in `assets/index.android.bundle` is Hermes bytecode 98, which
`shared/HermesBundle.kt` doesn't read, so the upgrade offers inside it aren't patched.

These patches also use code that several apps share:

- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.
- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py bluemail <bluemail.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also add a
mail account and open a few mails.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
