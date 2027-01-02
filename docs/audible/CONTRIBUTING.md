# Contributing to the Audible patches

"Hide membership upsell" turns on Audible's own switch `DisableUpsellBottomSheetToggler`, which the home
screen asks before it opens the upsell sheet.

These patches use code that several apps share:

- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.

They throw when what they look for is gone.

`python .github/scripts/check_app.py audible <audible.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
the library and playing a book.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
