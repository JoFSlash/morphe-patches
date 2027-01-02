# Contributing to the Firefox patches

Firefox (Fenix) is renamed by R8, but its settings class `org.mozilla.fenix.utils.Settings` keeps its name and its
getters. "Hide AI page summaries" makes the feature's own switch, `getShakeToSummarizeFeatureFlagEnabled()`, which
only Firefox's secret settings show, answer false. The menu, the toolbar, the settings and the AI controls screen ask it
before they show page summaries. The other features on the AI controls screen (translations, voice search, listen to
page) run on the phone or are plain speech, so they stay, with Firefox's own switch to block them.

`python .github/scripts/check_app.py firefox <firefox.apks> --cli <morphe-cli.jar> --install --expect-screen`
patches the app and starts it, as the emulator test does. That only reaches the first screen, so on a phone also open
a long article and look at the menu.

See the [general guide](../../CONTRIBUTING.md) for building, pull requests and where things are.
