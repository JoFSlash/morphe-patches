package app.jofslash.patches.busuu.prompts

import app.jofslash.patches.busuu.shared.Constants.COMPATIBILITY_BUSUU
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// toString() of the step after a lesson that opens the streak screen. Its siblings are the other steps: the
// Premium paywall ("Paywall(eCommerceOrigin="), the Purchasely paywall, the specialty course upsell, the two ad
// screens ("InternalAd(adType=", "IntersitialAd(adType=") and going back to the course.
internal object NavToStreaksToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("NavToStreaks(firstLessonRewardOrigin="),
)

private const val FILTER = "morpheSkipUpsell"

@Suppress("unused")
val hideUpsellsPatch = bytecodePatch(
    name = "Hide upsells",
    description = "After a lesson, goes straight back to the course instead of opening a Premium offer or an ad " +
            "screen. The streak screen still shows. Paid features stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_BUSUU)

    execute {
        val streaks = NavToStreaksToStringFingerprint.classDef.type
        val step = NavToStreaksToStringFingerprint.classDef.superclass
            ?: throw PatchException("The streak step has no superclass")

        // The view model's method that picks the step after a lesson: the only one returning a step.
        val pickers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.returnType == step && it.parameterTypes.size == 1 && it.implementation != null }) {
                pickers += classDef.type
            }
        }
        if (pickers.size != 1) throw PatchException("Expected one class picking the step after a lesson, found ${pickers.size}")
        val classDef = mutableClassDefBy(pickers.single())
        val picker = classDef.methods.single { it.returnType == step && it.parameterTypes.size == 1 }

        // Its last step, when nothing else is due, is going back to the course: a singleton it reads before returning.
        val instructions = picker.implementation!!.instructions.toList()
        val lastReturn = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val back = instructions.getOrNull(lastReturn - 1)
            ?.takeIf { it.opcode == Opcode.SGET_OBJECT }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?: throw PatchException("Couldn't find the step that goes back to the course")

        // A helper that keeps the streak screen and turns every other step into going back to the course.
        classDef.methods.add(
            ImmutableMethod(
                classDef.type,
                FILTER,
                listOf(ImmutableMethodParameter(step, null, null)),
                step,
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                // One local register, then the step.
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        instance-of v0, p0, $streaks
                        if-nez v0, :keep
                        sget-object p0, ${back.definingClass}->${back.name}:${back.type}
                        :keep
                        return-object p0
                    """
                )
            }
        )

        // Every return of the picker goes through the helper. The return itself becomes the call, so branches
        // that jump to it still reach it.
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        returns.reversed().forEach { index ->
            val register = (instructions[index] as OneRegisterInstruction).registerA
            val call = "${classDef.type}->$FILTER($step)$step"
            picker.replaceInstruction(
                index,
                if (register < 16) "invoke-static { v$register }, $call" else "invoke-static/range { v$register .. v$register }, $call"
            )
            picker.addInstructions(index + 1, "move-result-object v$register\nreturn-object v$register")
        }
    }
}
