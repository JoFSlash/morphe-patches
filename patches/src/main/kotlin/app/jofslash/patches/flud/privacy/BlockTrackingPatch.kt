package app.jofslash.patches.flud.privacy

import app.jofslash.patches.flud.shared.Constants.COMPATIBILITY_FLUD
import app.jofslash.patches.shared.clearBooleanParameter
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnEarly
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val ANALYTICS = "Lcom/delphicoder/flud/analytics/FludAnalytics;"
private const val CRASHLYTICS = "Lcom/delphicoder/flud/crashlytics/FludCrashlytics;"
private const val STRING = "Ljava/lang/String;"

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
    description = "Turns off Google Analytics for Firebase and Crashlytics' crash reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_FLUD)
    dependsOn(manifestPatch)

    execute {
        // The app's own wrappers turn both on at start, after the consent dialog. They keep their names.
        methodOf(ANALYTICS, "setAnalyticsCollectionEnabled", listOf("Z")).clearBooleanParameter(0)
        methodOf(ANALYTICS, "logEvent", listOf(STRING, "Landroid/os/Bundle;")).returnEarly()
        methodOf(ANALYTICS, "setCurrentScreen", listOf(STRING, STRING)).returnEarly()
        methodOf(CRASHLYTICS, "setCrashlyticsCollectionEnabled", listOf("Z")).clearBooleanParameter(0)
    }
}
