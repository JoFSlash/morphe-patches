# Contributing to the Hinge patches

Hinge is a Kotlin app whose own classes are renamed with every release. The patches only use what keeps its name:
Firebase's and AppsFlyer's classes, the manifest and Google Play's review library.

Its AI features (Convo Starters tips, Smart Photos and Tailored Profiles) are settings of the account, kept on
Hinge's servers, and the tips come from there. Turn them off in the app's settings; a patch could only make the
switch look off.

These patches also use code that several apps share:

- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.
- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py hinge <hinge.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also sign
in and open Discover, Likes You and a chat.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
