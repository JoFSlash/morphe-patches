package app.jofslash.patches.glassify.ads

import app.jofslash.patches.glassify.shared.Constants.COMPATIBILITY_GLASSIFY
import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val INTERSTITIAL = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;"

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference

/** The app's call that shows its full-screen ad: InterstitialAd.show(Activity). */
private fun Instruction.showsInterstitial(): Boolean {
    val called = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return opcode == Opcode.INVOKE_VIRTUAL && called.definingClass == INTERSTITIAL && called.name == "show"
}

/**
 * Whether the method shows a full-screen ad that it reads from a static field: the app keeps its loaded ad there.
 * The ads SDK's own code that shows one (for its test screens) has it in a local or instance field.
 */
private fun Method.showsStaticInterstitial(): Boolean {
    val instructions = implementation?.instructions ?: return false
    return instructions.any { it.showsInterstitial() } &&
            instructions.any { it.opcode == Opcode.SGET_OBJECT && it.field()?.type == INTERSTITIAL }
}

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Removes the full-screen ad before a widget is applied, and the \"Ad not available\" screen " +
            "with its daily limit of free applies that shows when no ad loads. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_GLASSIFY)

    execute {
        // No ad is ever asked for.
        blockAds(AdSdk.GOOGLE)

        // Applying a widget goes through one gate. It counts the applies in a static int of the app's ad
        // class: the first one of a session goes through at once, later ones show the full-screen ad first,
        // or, when no ad loads, the "Ad not available" screen. The count is read as 0, so every apply is the
        // first one and goes through.
        val gates = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/google/") && classDef.methods.any { it.showsStaticInterstitial() }) {
                gates += classDef
            }
        }
        if (gates.size != 1) throw PatchException("Expected one class that shows the full-screen ad, found ${gates.size}")
        val gate = mutableClassDefBy(gates.single()).methods.singleOrNull { it.showsStaticInterstitial() }
            ?: throw PatchException("Expected one method that shows the full-screen ad")
        val instructions = gate.implementation!!.instructions.toList()
        val show = instructions.indexOfFirst { it.showsInterstitial() }

        // The app's ad class keeps the loaded ad in a static field.
        val adClass = (show downTo 0).firstNotNullOfOrNull { index ->
            instructions[index].takeIf { it.opcode == Opcode.SGET_OBJECT }?.field()
                ?.takeIf { it.type == INTERSTITIAL }?.definingClass
        } ?: throw PatchException("Couldn't find the app's ad class")

        // sget vX, count; ...; add-int/2addr vX, vY; sput vX, count; if-ne vX, vY
        val read = (show downTo 0).firstOrNull { index ->
            val sget = instructions[index]
            val count = sget.field()
            if (sget.opcode != Opcode.SGET || count?.definingClass != adClass || count.type != "I") return@firstOrNull false
            val register = (sget as OneRegisterInstruction).registerA
            val next = instructions.subList(index + 1, minOf(index + 12, show))
            val add = next.indexOfFirst {
                it.opcode == Opcode.ADD_INT_2ADDR && (it as OneRegisterInstruction).registerA == register
            }
            add >= 0 && next.getOrNull(add + 1)?.let { put ->
                put.opcode == Opcode.SPUT && put.field() == count && (put as OneRegisterInstruction).registerA == register
            } == true && next.getOrNull(add + 2)?.opcode == Opcode.IF_NE
        } ?: throw PatchException("Couldn't find how the app counts the applies before it shows an ad")
        val register = (instructions[read] as OneRegisterInstruction).registerA
        if (register > 255) throw PatchException("The apply count is kept in register v$register")
        gate.replaceInstruction(read, "const/16 v$register, 0x0")
    }
}
