package app.jofslash.patches.weatherchannel.ads

import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnEarly
import app.jofslash.patches.weatherchannel.shared.Constants.COMPATIBILITY_WEATHER_CHANNEL
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val UI = "Lcom/weather/corgikit"

/**
 * The composables of the ad that stays at the bottom of a screen (the sticky ad): on the main pages, the
 * pages with tabs (two versions), the radar and under an expandable header. They keep room for the banner even
 * when no ad loads, which leaves a blank strip.
 */
private val STICKY_ADS = listOf(
    "$UI/sdui/rendernodes/MainExperienceModuleKt;" to "StickyAd",
    "$UI/sdui/rendernodes/dynamicsexperiencepage/DynamicExperienceModuleKt;" to "StickyAd",
    "$UI/sdui/rendernodes/newdynamicexperience/NewDynamicExperienceModuleKt;" to "StickyAd",
    "$UI/ui/impl/radar/RadarKt;" to "RadarStickyAd",
    "$UI/sdui/rendernodes/expandableheader/ExpandableHeaderKt;" to "StickyAdContainer",
)

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banners, native and full-screen ads from loading and removes the empty strip the " +
            "banner at the bottom of the screen left. Ads you start yourself for a reward still work. Paid " +
            "features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_WEATHER_CHANNEL)

    execute {
        blockAds(AdSdk.GOOGLE)

        // Each composable draws nothing, so the screen keeps no room for it.
        STICKY_ADS.forEach { (classType, name) ->
            val method = methodOf(classType, name)
            if (method.returnType != "V") throw PatchException("$classType->$name doesn't return void")
            method.returnEarly()
        }
    }
}
