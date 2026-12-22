# Contributing to the AdGuard Mail patches

These patches use code that several apps share:

- `shared/RatingPrompts.kt` makes Google Play's review library answer as on a phone without the Play Store.

They throw when what they look for is gone.

`python .github/scripts/check_app.py adguard-mail <adguard-mail.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
the aliases and the temporary mailbox.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
