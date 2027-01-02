package app.jofslash.patches.applemusic.privacy

import app.jofslash.patches.applemusic.shared.Constants.COMPATIBILITY_APPLE_MUSIC
import app.jofslash.patches.shared.clearBooleanParameter
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.methodOf
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase and Crashlytics' crash reports. Apple's own usage data " +
            "follows the app's privacy settings, as before.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_APPLE_MUSIC)
    dependsOn(manifestPatch)

    execute {
        // The app turns Crashlytics on at start and when you change its analytics setting. Firebase's class
        // keeps its name.
        methodOf(CRASHLYTICS, "setCrashlyticsCollectionEnabled", listOf("Z")).clearBooleanParameter(0)
    }
}
