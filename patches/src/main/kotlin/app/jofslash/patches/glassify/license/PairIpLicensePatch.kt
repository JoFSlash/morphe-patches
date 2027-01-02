package app.jofslash.patches.glassify.license

import app.jofslash.patches.glassify.shared.Constants.COMPATIBILITY_GLASSIFY
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnEarly
import app.morphe.patcher.patch.bytecodePatch

// PairIP's Java-only license check: on every start LicenseClient.checkLicense(Context) asks Google Play
// whether the app was installed from it. A re-signed build isn't, so Play's "Get this app from Play"
// screen opens and the app closes. There is no native PairIP VM in Glassify.
private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

@Suppress("unused")
val pairIpLicensePatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Lets the patched app start. Without it the app sees it wasn't installed from the Play " +
            "Store, opens Google Play's \"Get this app from Play\" screen and closes. Keep it on.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_GLASSIFY)

    execute {
        methodOf(LICENSE_CLIENT, "checkLicense", listOf("Landroid/content/Context;")).returnEarly()
    }
}
