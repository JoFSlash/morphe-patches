package app.jofslash.patches.line.privacy

import app.jofslash.patches.line.shared.Constants.COMPATIBILITY_LINE
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableSentry
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Crashlytics' crash reports and Sentry's error reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_LINE)

    execute {
        editManifest {
            it.disableCrashlytics()
            it.disableSentry()
        }
    }
}
