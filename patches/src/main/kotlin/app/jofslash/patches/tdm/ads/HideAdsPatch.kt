package app.jofslash.patches.tdm.ads

import app.jofslash.patches.shared.requireLocalRegisters
import app.jofslash.patches.shared.returnBoolean
import app.jofslash.patches.tdm.shared.Constants.COMPATIBILITY_TDM
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The app's helper for the native ads in its lists, the browser and the bottom sheets.
internal object NativeAdHelperConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("[NATIVE_INIT] NativeAdHelper initialized"),
)

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides the app's ads: the banner, the ads in the lists, the browser and the player, the ones " +
            "before and after a video and the one when the app opens. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_TDM)

    execute {
        // Every ad asks one check first: no paid plan and no ad-free time left from a reward. When it
        // says no, the app shows no ads, as for someone who paid. Whether you paid is a separate check
        // that the paid features ask, so they stay as they are.
        // The helper asks it whether a list row is an ad (isAdPosition(position, count)).
        val isAdPosition = NativeAdHelperConstructorFingerprint.classDef.methods.singleOrNull {
            it.returnType == "Z" && it.parameterTypes.map { p -> p.toString() } == listOf("I", "I")
        } ?: throw PatchException("Couldn't find where the ad helper decides if a row is an ad")
        val check = isAdPosition.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
            if (instruction.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOfOrNull null
            ((instruction as ReferenceInstruction).reference as MethodReference)
                .takeIf { it.returnType == "Z" && it.parameterTypes.isEmpty() }
        } ?: throw PatchException("Couldn't find the check whether ads show")

        val method = mutableClassDefBy(check.definingClass).methods.singleOrNull {
            it.name == check.name && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Couldn't find ${check.definingClass}->${check.name}")
        // The check compares the end of the ad-free time with the clock; make sure it's that one.
        val readsClock = method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == "Ljava/lang/System;" && it.name == "currentTimeMillis"
                    }
        } == true
        if (!readsClock) throw PatchException("${check.definingClass}->${check.name} isn't the check whether ads show")
        method.requireLocalRegisters(1)
        method.returnBoolean(false)
    }
}
