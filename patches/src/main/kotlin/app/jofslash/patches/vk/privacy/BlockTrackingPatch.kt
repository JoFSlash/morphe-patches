package app.jofslash.patches.vk.privacy

import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.vk.shared.Constants.COMPATIBILITY_VK
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase and Crashlytics' crash reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_VK)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
        }
    }
}
