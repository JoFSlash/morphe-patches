package app.jofslash.patches.firefox.ai

import app.jofslash.patches.firefox.shared.Constants.COMPATIBILITY_FIREFOX
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnBoolean
import app.morphe.patcher.patch.bytecodePatch

private const val SETTINGS = "Lorg/mozilla/fenix/utils/Settings;"

@Suppress("unused")
val hidePageSummariesPatch = bytecodePatch(
    name = "Hide AI page summaries",
    description = "Removes \"Summarize page\" from the menu and the toolbar, with its tips and the shake to summarize " +
            "gesture, and its settings. Firefox's own AI controls stay in the settings, to turn the rest off.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_FIREFOX)

    execute {
        // Firefox's switch for the whole feature, which only its secret settings show. The menu, the toolbar,
        // the settings and the AI controls screen all ask it first, so the feature is as in a build without it.
        methodOf(SETTINGS, "getShakeToSummarizeFeatureFlagEnabled").returnBoolean(false)
    }
}
