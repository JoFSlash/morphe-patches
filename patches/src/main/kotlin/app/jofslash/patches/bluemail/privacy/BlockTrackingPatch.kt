package app.jofslash.patches.bluemail.privacy

import app.jofslash.patches.bluemail.shared.Constants.COMPATIBILITY_BLUEMAIL
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnBoolean
import app.jofslash.patches.shared.setMetaData
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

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
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports and Firebase Performance Monitoring.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_BLUEMAIL)
    dependsOn(manifestPatch)

    execute {
        // React Native Firebase turns Crashlytics on at start, whatever the manifest says, when this is true.
        methodOf(
            "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsInitProvider;",
            "isCrashlyticsCollectionEnabled",
        ).returnBoolean(false)
    }
}
