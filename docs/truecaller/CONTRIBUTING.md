# Contributing to the Truecaller patches

"Hide ads" turns off the one check every ad asks before it loads (found by its strings `qaForceAds` and
`adsDisabledUntil`), the check Premium's "no ads" also goes through.

These patches use code that several apps share:

- `shared/AdSdks.kt` points the requests of Google's next generation ads SDK at the phone itself, so they fail.
- `shared/Trackers.kt` turns the trackers off, in the manifest where they have a setting for it.

They throw when what they look for is gone.

`python .github/scripts/check_app.py truecaller <truecaller.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also try
signing in, a call and the caller ID, and that the call log, the inbox and the screen after a call show no ads.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
