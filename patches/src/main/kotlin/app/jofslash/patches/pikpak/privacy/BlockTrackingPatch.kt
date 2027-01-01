package app.jofslash.patches.pikpak.privacy

import app.jofslash.patches.pikpak.shared.Constants.COMPATIBILITY_PIKPAK
import app.jofslash.patches.shared.blockAdjust
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnEarly
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val HUBBLE_AGENT = "Lcom/hubble/analytics/HubbleAgent;"

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
            it.disableFacebookEvents()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports, the Facebook SDK's automatic events, Adjust " +
            "and PikPak's own Hubble analytics, which reports the screens you open and what you do in the app.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_PIKPAK)
    dependsOn(manifestPatch)

    execute {
        blockAdjust()

        // Hubble is the analytics SDK of PikPak's maker. Every event and screen view the app reports
        // goes through these methods of HubbleAgent, whose name is kept.
        listOf(
            "onEvent" to listOf("Ljava/lang/String;", "Ljava/util/HashMap;"),
            "onPageStart" to listOf("Ljava/lang/String;"),
            "onPageEnd" to listOf("Ljava/lang/String;"),
            "onResume" to listOf("Landroid/content/Context;"),
            "onPause" to listOf("Landroid/content/Context;"),
        ).forEach { (name, parameters) -> methodOf(HUBBLE_AGENT, name, parameters).returnEarly() }
    }
}
