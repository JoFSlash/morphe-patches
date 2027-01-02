package app.jofslash.patches.hinge.privacy

import app.jofslash.patches.hinge.shared.Constants.COMPATIBILITY_HINGE
import app.jofslash.patches.shared.blockAppsFlyer
import app.jofslash.patches.shared.clearBooleanParameter
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.setMetaData
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
            // Firebase Performance Monitoring, which times screens and network requests. Off for good.
            it.setMetaData("firebase_performance_collection_deactivated", "true")
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports, Firebase Performance Monitoring " +
            "and AppsFlyer.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_HINGE)
    dependsOn(manifestPatch)

    execute {
        // The app turns Crashlytics on at start, whatever the manifest says. Firebase's class keeps its name.
        methodOf(CRASHLYTICS, "setCrashlyticsCollectionEnabled", listOf("Z")).clearBooleanParameter(0)
        blockAppsFlyer()
    }
}
