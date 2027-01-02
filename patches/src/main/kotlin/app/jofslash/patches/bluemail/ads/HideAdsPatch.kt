package app.jofslash.patches.bluemail.ads

import app.jofslash.patches.bluemail.shared.Constants.COMPATIBILITY_BLUEMAIL
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.requireLocalRegisters
import app.jofslash.patches.shared.returnEarly
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/** The app shows AdMob's ads through react-native-google-mobile-ads, whose classes keep their names. */
private const val ADS = "Lio/invertase/googlemobileads"
private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"
private const val READABLE_MAP = "Lcom/facebook/react/bridge/ReadableMap;"
private const val STRING = "Ljava/lang/String;"

/** Makes the method reject its promise, its last parameter, with [code] and [message] and return. */
private fun MutableMethod.reject(code: String, message: String) {
    if (parameterTypes.lastOrNull()?.toString() != PROMISE) throw PatchException("$definingClass->$name takes no promise")
    requireLocalRegisters(3)
    // The promise is the last register. It may be past v15, so it is copied first.
    val promise = implementation!!.registerCount - 1
    addInstructions(
        0,
        """
            move-object/from16 v0, v$promise
            const-string v1, "$code"
            const-string v2, "$message"
            invoke-static { v0, v1, v2 }, $ADS/common/ReactNativeModule;->rejectPromiseWithCodeAndMessage($PROMISE$STRING$STRING)V
            return-void
        """
    )
}

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banners, native ads, full-screen ads and ads on opening the app from loading. " +
            "Ads you start yourself for a reward still work. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_BLUEMAIL)

    execute {
        // Banners: the view asks for its ad when its properties are set, or when the app says "load".
        val banners = "$ADS/ReactNativeGoogleMobileAdsBannerAdViewManager;"
        methodOf(banners, "requestAd").returnEarly()
        methodOf(banners, "routeCommand").returnEarly()

        // Full-screen and app open ads: the ad never loads, so the app never has one to show.
        methodOf("$ADS/ReactNativeGoogleMobileAdsInterstitialModule;", "loadAd").returnEarly()
        methodOf("$ADS/ReactNativeGoogleMobileAdsAppOpenModule;", "loadAd").returnEarly()

        // Native ads and preloading answer the app's promise, as the library does when there is no ad.
        val native = "$ADS/ReactNativeGoogleMobileAdsNativeModule;"
        listOf("load", "loadCustomNative", "loadMultiFormat").forEach {
            methodOf(native, it, listOf(STRING, READABLE_MAP, PROMISE)).reject("no-fill", "No ad to show.")
        }
        methodOf("$ADS/ReactNativeGoogleMobileAdsPoolModule;", "poolStart")
            .reject("pool/format-preload-unsupported", "Preloading ads is turned off.")
    }
}
