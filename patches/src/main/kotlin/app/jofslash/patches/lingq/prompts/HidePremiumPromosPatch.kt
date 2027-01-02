package app.jofslash.patches.lingq.prompts

import app.jofslash.patches.lingq.shared.Constants.COMPATIBILITY_LINGQ
import app.jofslash.patches.shared.returnEarly
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The text of the "👑 Try Premium" button at the top of the home screen. The app's R class keeps its fields. */
private const val TRY_PREMIUM = "home_try_premium"

// Works out the sale / offer banner state shown on the home screen and in the library ("NEW YEAR SALE 50% OFF"):
// new BannerState(canShowBanner, canShowClose, offer). Logged as "[Offers] PromoBanner userTier=...".
internal object PromoBannerStateFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("[Offers] PromoBanner userTier="),
)

// Iterable's in-app manager: goes through the marketing messages (the full-screen sale pop-up with an X) and
// shows the first one that is due. The in-app inbox and pushes are not touched.
internal object IterableProcessMessagesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("processMessages skipped: auto display is paused"),
)

@Suppress("unused")
val hidePremiumPromosPatch = bytecodePatch(
    name = "Hide Premium promos",
    description = "Hides the \"Try Premium\" button at the top of the home screen, the sale banner on the home " +
            "screen and in the library, and stops marketing pop-ups such as the sale offer from opening on their " +
            "own. Premium still opens from the settings. Paid features stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_LINGQ)

    execute {
        // The composable that draws the Try Premium button: the only one that reads the text and returns nothing.
        val owners = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.returnType != "V") return@forEach
                val reads = method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.SGET &&
                            ((instruction as ReferenceInstruction).reference as FieldReference).let {
                                it.name == TRY_PREMIUM && it.definingClass.endsWith("R\$string;")
                            }
                } == true
                if (reads) owners += classDef.type to method.name + method.parameterTypes.joinToString("")
            }
        }
        if (owners.size != 1) throw PatchException("Expected one composable showing the Try Premium button, found ${owners.size}")
        val (type, key) = owners.single()
        mutableClassDefBy(type).methods.single { it.name + it.parameterTypes.joinToString("") == key }.returnEarly()

        // Banner state: clear canShowBanner right before the state object is made. The offer itself stays, so the
        // upgrade screen still shows the current price.
        PromoBannerStateFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val index = instructions.indexOfLast { instruction ->
                instruction.opcode == Opcode.INVOKE_DIRECT &&
                        ((instruction as ReferenceInstruction).reference as MethodReference).let {
                            it.name == "<init>" && it.parameterTypes.size == 3 &&
                                    it.parameterTypes[0] == "Z" && it.parameterTypes[1] == "Z"
                        }
            }
            if (index < 0) throw PatchException("Could not find the promo banner state")
            val register = (instructions[index] as FiveRegisterInstruction).registerD
            if (register > 15) throw PatchException("Promo banner flag is in v$register")
            addInstruction(index, "const/4 v$register, 0x0")
        }

        IterableProcessMessagesFingerprint.method.returnEarly()
    }
}
