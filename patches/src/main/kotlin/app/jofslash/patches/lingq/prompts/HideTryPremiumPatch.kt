package app.jofslash.patches.lingq.prompts

import app.jofslash.patches.lingq.shared.Constants.COMPATIBILITY_LINGQ
import app.jofslash.patches.shared.returnEarly
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** The text of the "👑 Try Premium" button at the top of the home screen. The app's R class keeps its fields. */
private const val TRY_PREMIUM = "home_try_premium"

@Suppress("unused")
val hideTryPremiumPatch = bytecodePatch(
    name = "Hide Try Premium button",
    description = "Hides the \"Try Premium\" button with a crown at the top of the home screen. Paid features stay " +
            "as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_LINGQ)

    execute {
        // The composable that draws the button: the only one that reads the text and returns nothing.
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
    }
}
