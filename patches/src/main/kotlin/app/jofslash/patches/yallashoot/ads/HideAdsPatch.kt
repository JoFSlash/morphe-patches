package app.jofslash.patches.yallashoot.ads

import app.jofslash.patches.yallashoot.shared.Constants.COMPATIBILITY_YALLA_SHOOT
import app.jofslash.patches.yallashoot.shared.editManifest
import app.jofslash.patches.yallashoot.shared.hasString
import app.jofslash.patches.yallashoot.shared.isStatic
import app.jofslash.patches.yallashoot.shared.methodWithString
import app.jofslash.patches.yallashoot.shared.parameters
import app.jofslash.patches.yallashoot.shared.removeNamed
import app.jofslash.patches.shared.requireLocalRegisters
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// The google_mobile_ads Flutter plugin. Dart asks it for every ad over one method channel, and
// onMethodCall(MethodCall, Result) answers: "MobileAds#initialize" starts the Google Mobile Ads SDK
// and with it every mediation network, "loadBannerAd", "loadNativeAd", "loadInterstitialAd" and
// "loadRewardedAd" (the ones the app uses) build and load an ad. Up to 6.0.15 every class kept its
// name (GoogleMobileAdsPlugin, AdInstanceManager, FlutterAd$FlutterLoadAdError, MethodCall,
// MethodChannel$Result); from 6.0.20 R8 renames them, so they are found by their strings and shape.
private const val INITIALIZE = "MobileAds#initialize"

// AdInstanceManager.onAdFailedToLoad(adId, FlutterLoadAdError) sends Dart this event.
private const val FAILED_TO_LOAD = "onAdFailedToLoad"

/** The classes and members of the plugin that the patch calls. */
private class AdsPlugin(
    val plugin: String,
    val methodCall: String,
    val result: String,
    val methodName: String,
    val argument: String,
    val error: String,
    val success: String,
    val instanceManagerField: String,
    val instanceManager: String,
    val failedToLoad: String,
    val loadAdError: String,
    val responseInfo: String,
)

private fun BytecodePatchContext.adsPlugin(): AdsPlugin {
    val onMethodCall = methodWithString(INITIALIZE, "ads plugin onMethodCall") {
        it.name == "onMethodCall" && it.parameterTypes.size == 2 && it.returnType == "V"
    }
    val plugin = onMethodCall.definingClass
    val (methodCall, result) = onMethodCall.parameters()

    fun Method.signature() = parameters().joinToString("", "(", ")") + returnType
    fun only(what: String, methods: List<Method>): Method =
        methods.singleOrNull() ?: throw PatchException("Expected one $what, found ${methods.size}")

    val methodCallClass = mutableClassDefBy(methodCall)
    // MethodCall keeps the method's name in its only String field, and argument(key) is its only
    // (String) -> Object method.
    val methodName = methodCallClass.fields.filter { it.type == "Ljava/lang/String;" && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .singleOrNull()?.name ?: throw PatchException("Couldn't find the method name of $methodCall")
    val argument = only("MethodCall.argument", methodCallClass.methods.filter {
        !it.isStatic() && it.parameters() == listOf("Ljava/lang/String;") && it.returnType == "Ljava/lang/Object;"
    })
    val resultClass = mutableClassDefBy(result)
    val error = only("Result.error", resultClass.methods.filter {
        it.signature() == "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V"
    })
    val success = only("Result.success", resultClass.methods.filter { it.signature() == "(Ljava/lang/Object;)V" })

    // AdInstanceManager: the class of the first field onMethodCall reads from the plugin whose class
    // sends "onAdFailedToLoad" from a (adId, error) method.
    val failedToLoad = { method: Method ->
        !method.isStatic() && method.returnType == "V" && method.parameterTypes.size == 2 &&
                method.parameters()[0] == "I" && method.hasString(FAILED_TO_LOAD)
    }
    val managerField = onMethodCall.implementation!!.instructions.asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { it.definingClass == plugin }
        .firstOrNull { field ->
            field.type.startsWith("L") && mutableClassDefByOrNull(field.type)?.methods?.any(failedToLoad) == true
        } ?: throw PatchException("Couldn't find the ad instance manager of $plugin")
    val instanceManager = managerField.type
    val failed = only("onAdFailedToLoad", mutableClassDefBy(instanceManager).methods.filter(failedToLoad))
    val loadAdError = failed.parameters()[1]
    // FlutterLoadAdError(code, domain, message, responseInfo).
    val constructor = only("FlutterLoadAdError constructor", mutableClassDefBy(loadAdError).methods.filter {
        it.name == "<init>" && it.parameterTypes.size == 4 &&
                it.parameters().take(3) == listOf("I", "Ljava/lang/String;", "Ljava/lang/String;")
    })

    return AdsPlugin(
        plugin = plugin,
        methodCall = methodCall,
        result = result,
        methodName = methodName,
        argument = argument.name,
        error = error.name,
        success = success.name,
        instanceManagerField = managerField.name,
        instanceManager = instanceManager,
        failedToLoad = failed.name,
        loadAdError = loadAdError,
        responseInfo = constructor.parameters()[3],
    ).also { onMethodCall.requireLocalRegisters(10) }
}

private val hideAdsResourcePatch = resourcePatch {
    execute {
        editManifest {
            // Content providers the ad networks use to start themselves with the app, before any ad
            // is asked for: AppLovin's, Liftoff's (Vungle) and Meta Audience Network's, which loads
            // the network's own code from assets/audience_network. They only serve ads.
            it.removeNamed(
                "provider",
                setOf(
                    "com.applovin.sdk.AppLovinInitProvider",
                    "com.vungle.ads.VungleProvider",
                    "com.facebook.ads.AudienceNetworkContentProvider",
                )
            )
        }
    }
}

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides the banners, the native ads, the full-screen ads and the rewarded video ads, and " +
            "never starts the ad networks (Google AdMob with AppLovin, Meta, Pangle, Liftoff and DT Exchange). " +
            "The subscription and any paid feature aren't touched.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_YALLA_SHOOT)

    dependsOn(hideAdsResourcePatch)

    execute {
        // MobileAds#initialize fails: the app logs "Mobile Ads init failed" and skips every banner,
        // native, interstitial and rewarded ad load from then on, as it does when the SDK can't
        // start, so nothing of the SDK or the mediation networks is started. Should an ad be asked
        // for anyway (a "load...Ad" call), it is never built: Dart gets the call answered and the
        // ad's "failed to load" event with AdMob's "no fill" (code 3), as for an empty ad slot.
        // The method has many locals (25 in 6.0.15), so p0-p2 are high registers: they are copied to
        // low ones first, as iget-object and invoke-* (non-range) only take v0-v15.
        val ads = adsPlugin()
        val onMethodCall = methodWithString(INITIALIZE, "ads plugin onMethodCall") {
            it.name == "onMethodCall" && it.definingClass == ads.plugin
        }
        val call = ads.methodCall
        val result = ads.result
        onMethodCall.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v7, p0
                move-object/from16 v8, p1
                move-object/from16 v9, p2
                iget-object v0, v8, $call->${ads.methodName}:Ljava/lang/String;
                if-eqz v0, :original

                const-string v1, "$INITIALIZE"
                invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :load
                const-string v0, "AdsRemoved"
                const-string v1, "Ads are removed by a Morphe patch"
                const/4 v2, 0x0
                invoke-interface { v9, v0, v1, v2 }, $result->${ads.error}(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V
                return-void

                :load
                const-string v1, "load"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :original
                iget-object v1, v7, ${ads.plugin}->${ads.instanceManagerField}:${ads.instanceManager}
                if-eqz v1, :original
                const-string v0, "adId"
                invoke-virtual { v8, v0 }, $call->${ads.argument}(Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                instance-of v2, v0, Ljava/lang/Integer;
                if-eqz v2, :answer
                check-cast v0, Ljava/lang/Integer;
                invoke-virtual { v0 }, Ljava/lang/Integer;->intValue()I
                move-result v0
                new-instance v2, ${ads.loadAdError}
                const/4 v3, 0x3
                const-string v4, "com.google.android.gms.ads"
                const-string v5, "No fill."
                const/4 v6, 0x0
                invoke-direct { v2, v3, v4, v5, v6 }, ${ads.loadAdError}-><init>(ILjava/lang/String;Ljava/lang/String;${ads.responseInfo})V
                invoke-virtual { v1, v0, v2 }, ${ads.instanceManager}->${ads.failedToLoad}(I${ads.loadAdError})V
                :answer
                const/4 v0, 0x0
                invoke-interface { v9, v0 }, $result->${ads.success}(Ljava/lang/Object;)V
                return-void

                :original
                nop
            """
        )
    }
}
