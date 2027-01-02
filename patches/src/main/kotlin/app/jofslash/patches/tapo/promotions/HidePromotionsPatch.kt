package app.jofslash.patches.tapo.promotions

import app.jofslash.patches.shared.isStatic
import app.jofslash.patches.tapo.shared.Constants.COMPATIBILITY_TAPO
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * TP-Link's in-app messaging: the promotions on the splash screen, the banners on the home screen, the pop-ups
 * and the "rate us" cards, all loaded from TP-Link's marketing server.
 */
private const val IAM_REPOSITORY = "Lcom/tplink/libtpinappmessaging/core/repository/IAMRepository;"

/** Each request first learns whether the server's address is known; when it isn't, it fails with this. */
private const val NOT_PREPARED = "IAC server url is not prepared!!"

@Suppress("unused")
val hidePromotionsPatch = bytecodePatch(
    name = "Hide promotions",
    description = "Stops TP-Link's in-app promotions from loading: the offers when the app opens, the banners on the " +
            "home screen, the pop-ups (such as Tapo Care trials) and the requests to rate the app. Your devices, " +
            "their alerts and Tapo Care stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_TAPO)

    execute {
        // The steps that go on once the address is known: each gets it as a Boolean and fails when it's
        // not true. They now always get false, so no message is requested and nothing is shown.
        val steps = mutableClassDefBy(IAM_REPOSITORY).methods.filter { method ->
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == NOT_PREPARED
            } == true
        }
        if (steps.isEmpty()) throw PatchException("Couldn't find where the in-app messages are requested")

        steps.forEach { method ->
            val parameters = method.parameterTypes.map { it.toString() }
            if (parameters.last() != "Ljava/lang/Boolean;") {
                throw PatchException("${method.name} doesn't take whether the address is known last")
            }
            // The registers of the parameters come last; p0 is this in an instance method.
            val register = parameters.dropLast(1).sumOf { if (it == "J" || it == "D") 2 else 1 } +
                    if (method.isStatic()) 0 else 1
            method.addInstructions(0, "sget-object p$register, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
        }
    }
}
