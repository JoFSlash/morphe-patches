package app.jofslash.patches.sofascore.ads

import app.jofslash.patches.shared.returnBoolean
import app.jofslash.patches.sofascore.shared.Constants.COMPATIBILITY_SOFASCORE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The setting "Odds and ads": the age group the user gave, or "under_18" to hide odds. */
private val AGE_CHECK_STRINGS = setOf("PREF_MANAGE_ODDS_ADDS_V2", "under_18")

private fun Method.strings() = (implementation?.instructions ?: emptyList()).mapNotNull {
    if (it.opcode != Opcode.CONST_STRING && it.opcode != Opcode.CONST_STRING_JUMBO) null
    else ((it as ReferenceInstruction).reference as StringReference).string
}.toSet()

@Suppress("unused")
val hideBettingOddsPatch = bytecodePatch(
    name = "Hide betting odds",
    description = "Hides the betting odds and bookmaker cards and ads (such as bet365's on the match page), " +
        "as the app's own \"Hide odds, limit ads\" setting does.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_SOFASCORE)

    execute {
        // One static check (Context) -> boolean decides everywhere whether betting content may show:
        // odds, bookmaker branding, betting ads ("show_betting_ads"). It reads only the age group
        // from "Odds and ads"; it now always says no, as it does for "Hide odds, limit ads".
        val checks = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z") return@forEach
                if (method.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;")) return@forEach
                if (method.strings() == AGE_CHECK_STRINGS) checks += classDef to method
            }
        }
        val (classDef, method) = checks.singleOrNull()
            ?: throw PatchException("Expected one betting content check, found ${checks.size}")

        mutableClassDefBy(classDef).methods.first {
            it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == "Z"
        }.returnBoolean(false)
    }
}
