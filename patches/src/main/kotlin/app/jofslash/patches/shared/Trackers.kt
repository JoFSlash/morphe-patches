package app.jofslash.patches.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document

private const val APPS_FLYER = "Lcom/appsflyer/AppsFlyerLib;"
private const val ANALYTICS_SERVICE = "com.google.android.gms.measurement.AppMeasurementService"
private const val ADJUST = "Lcom/adjust/sdk/Adjust;"

/** The permissions that only serve ads and measuring them. */
internal val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
)

/** Turns Google Analytics for Firebase off for good. The app can't turn it back on. */
internal fun Document.disableFirebaseAnalytics() {
    if (elements("service").none { it.getAttribute("android:name") == ANALYTICS_SERVICE }) {
        throw PatchException("The app no longer has Google Analytics for Firebase")
    }
    setMetaData("firebase_analytics_collection_deactivated", "true")
    setMetaData("google_analytics_adid_collection_enabled", "false")
    setMetaData("google_analytics_default_allow_ad_personalization_signals", "false")
}

/** Keeps Firebase Crashlytics from sending crash reports, unless the app itself turns it on again. */
internal fun Document.disableCrashlytics() = setMetaData("firebase_crashlytics_collection_enabled", "false")

/** Turns Sentry's error and performance reports off. */
internal fun Document.disableSentry() {
    setMetaData("io.sentry.auto-init", "false")
    setMetaData("io.sentry.enabled", "false")
}

/** Turns off the events the Facebook SDK sends by itself, and its use of the advertising ID. Signing in still works. */
internal fun Document.disableFacebookEvents() {
    setMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
    setMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")
}

/** Stops AppsFlyer, which tells advertisers which ad an install came from: it never starts and logs nothing. */
internal fun BytecodePatchContext.blockAppsFlyer() {
    // AppsFlyerLib is abstract; the class that extends it has a shortened name.
    val implementations = mutableListOf<ClassDef>()
    classDefForEach { if (it.superclass == APPS_FLYER) implementations += it }
    val methods = implementations.flatMap { mutableClassDefBy(it).methods }.filter {
        it.returnType == "V" && it.implementation != null && it.name in setOf("start", "logEvent", "logSession", "logAdRevenue")
    }
    if (methods.none { it.name == "start" }) throw PatchException("Couldn't find how AppsFlyer starts")
    methods.forEach { it.returnEarly() }
}

/** Stops Adjust, which does the same as AppsFlyer. */
internal fun BytecodePatchContext.blockAdjust() {
    methodsWhere(ADJUST, "onCreate / initSdk") {
        it.returnType == "V" && it.name in setOf("onCreate", "initSdk", "trackEvent", "trackAdRevenue")
    }.forEach { it.returnEarly() }
}

/** A string only MixpanelAPI itself has, even when R8 renamed the SDK. */
private const val MIXPANEL_IDENTIFY_ERROR = "Can't identify with null distinct_id."

/**
 * Opts Mixpanel out of tracking, as MixpanelAPI.optOutTracking() would: its hasOptedOutTracking()
 * now always says yes, so track, identify and people updates are dropped before they are queued.
 * Finds the SDK by its strings, so it works when R8 renamed it.
 */
internal fun BytecodePatchContext.blockMixpanel() {
    fun strings(method: com.android.tools.smali.dexlib2.iface.Method) =
        (method.implementation?.instructions ?: emptyList()).mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
        }

    val apis = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any { MIXPANEL_IDENTIFY_ERROR in strings(it) }) apis += classDef
    }
    val api = apis.singleOrNull() ?: throw PatchException("Expected one MixpanelAPI, found ${apis.size}")

    // track(String, JSONObject) starts with "if (hasOptedOutTracking()) return".
    val optedOut = api.methods.filter {
        it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Lorg/json/JSONObject;")
    }.mapNotNull { method ->
        val first = method.implementation?.instructions?.firstOrNull() ?: return@mapNotNull null
        if (first.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
        val called = (first as ReferenceInstruction).reference as MethodReference
        called.takeIf { it.definingClass == api.type && it.returnType == "Z" && it.parameterTypes.isEmpty() }
    }.distinctBy { it.name }.singleOrNull()
        ?: throw PatchException("Couldn't find MixpanelAPI.hasOptedOutTracking")

    methodOf(api.type, optedOut.name, emptyList()).returnBoolean(true)
}

/** Google's data transport backend ("cct") that sends Clearcut (Firelog) logs to Google. */
private const val CCT_BACKEND = "backend:com.google.android.datatransport.cct.CctBackendFactory"

/**
 * Stops the Clearcut (Firelog) logs that Google's data transport sends, such as push delivery
 * and crash events: without its "cct" backend the transport drops whatever is queued for it.
 */
internal fun Document.blockClearcut() {
    val backends = elements("meta-data").filter { it.getAttribute("android:name") == CCT_BACKEND }
    if (backends.isEmpty()) throw PatchException("Couldn't find $CCT_BACKEND in the manifest")
    backends.forEach { it.parentNode.removeChild(it) }
}
