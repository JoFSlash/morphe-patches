package app.jofslash.patches.yallashoot.tracking

import app.jofslash.patches.yallashoot.shared.Constants.COMPATIBILITY_YALLA_SHOOT
import app.jofslash.patches.yallashoot.shared.editManifest
import app.jofslash.patches.shared.methodsWhere
import app.jofslash.patches.yallashoot.shared.isStatic
import app.jofslash.patches.yallashoot.shared.methodWithString
import app.jofslash.patches.yallashoot.shared.parameters
import app.jofslash.patches.shared.returnEarly
import app.jofslash.patches.yallashoot.shared.setApplicationMetaData
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

// FirebaseCrashlytics.getInstance() throws with this message when the component is missing. It is
// how the class is found: from 6.0.20 R8 renames it (6.0.15 kept com.google.firebase.crashlytics
// .FirebaseCrashlytics).
private const val GET_INSTANCE_ERROR = "FirebaseCrashlytics component is not present."

private val blockTrackingResourcePatch = resourcePatch {
    execute {
        editManifest { document ->
            // The app ships Firebase Analytics and Crashlytics off and switches them on from Dart
            // (setAnalyticsCollectionEnabled / setCrashlyticsCollectionEnabled). "deactivated" turns
            // Analytics off for good: the runtime switch can't turn it back on.
            document.setApplicationMetaData("firebase_analytics_collection_deactivated", "true")
            document.setApplicationMetaData("firebase_analytics_collection_enabled", "false")
            document.setApplicationMetaData("google_analytics_adid_collection_enabled", "false")
            document.setApplicationMetaData("firebase_crashlytics_collection_enabled", "false")
            document.setApplicationMetaData("firebase_sessions_enabled", "false")
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Keeps Firebase Analytics and Crashlytics off for good: the app ships them off and turns " +
            "them on by itself after it starts. Scores, news and notifications aren't touched.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_YALLA_SHOOT)

    dependsOn(blockTrackingResourcePatch)

    execute {
        // setCrashlyticsCollectionEnabled does nothing, so the collection stays at the manifest's
        // "off". Crash reports then stay on the phone. 6.0.15 has two overloads (boolean and
        // Boolean), 6.0.20 only the Boolean one: every instance void method with one boolean.
        val crashlytics = methodWithString(GET_INSTANCE_ERROR, "FirebaseCrashlytics.getInstance") {
            it.isStatic() && it.parameterTypes.isEmpty() && it.returnType == it.definingClass
        }.definingClass
        val switches = methodsWhere(crashlytics, "setCrashlyticsCollectionEnabled") { method ->
            !method.isStatic() && method.returnType == "V" &&
                    method.parameters().let { it == listOf("Z") || it == listOf("Ljava/lang/Boolean;") }
        }
        switches.forEach { it.returnEarly() }
    }
}
