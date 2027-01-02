# Contributing to the Bumble patches

Bumble's own classes are renamed with every release. Its ads, the cards between profiles, come from Google Ad Manager
through Google's "next generation" ads SDK (`ads_mobile_sdk`), whose classes are renamed too; "Hide ads" points the
SDK's requests at the phone, as `shared/AdSdks.kt` does for other apps. The texts, upgrade offers and most screens come
from Bumble's servers, so they aren't patched.

These patches also use code that several apps share:

- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.
- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py bumble <bumble.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also sign
in, swipe through a few dozen profiles and open Chats.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
