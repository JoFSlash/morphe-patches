package app.jofslash.patches.app1dm.ads

import app.jofslash.patches.app1dm.shared.Constants.COMPATIBILITY_ONE_DM
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

// The main screen's strip under the tabs. Shown, it is one of the app's offers: "Install Shoppers
// Search" (tag "2"), the Telegram support group (tag "1") or "VPN not connected, click here to
// Install <VPN>" (tag "0"). Its one parameter says to hide the strip.
internal object PromoStripFingerprint : Fingerprint(
    definingClass = "Lidm/internet/download/manager/MainActivity\$a;",
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("0", "1", "2"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            (it as? ReferenceInstruction)?.reference?.toString() == "Landroid/text/Html;->fromHtml(Ljava/lang/String;)Landroid/text/Spanned;"
        } == true
    },
)

@Suppress("unused")
val hidePromoStripPatch = bytecodePatch(
    name = "Hide promo strip",
    description = "Hides the strip under the tabs of the main screen that offers a VPN app, the Shoppers Search app " +
            "or the Telegram support group.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_ONE_DM)

    execute {
        // The method is always asked to hide the strip.
        PromoStripFingerprint.method.addInstruction(0, "const/4 p1, 0x1")
    }
}
