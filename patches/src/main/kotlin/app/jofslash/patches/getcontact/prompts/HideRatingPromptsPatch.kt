package app.jofslash.patches.getcontact.prompts

import app.jofslash.patches.getcontact.shared.Constants.COMPATIBILITY_GETCONTACT
import app.jofslash.patches.shared.requireLocalRegisters
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.ClassDef

/**
 * Where the app decides to show its own "rate us" sheet (after a search, when a screen closes and so on):
 * RateUsClient.showRateUsWhen(source, onReviewComplete, onConditionNotMet, condition), a suspend function.
 * Its name is kept; the class that has it is renamed.
 */
private const val SHOW_RATE_US_WHEN = "showRateUsWhen"

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops the app's own \"rate us\" sheet from opening after a search, a call check or when you close a screen.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_GETCONTACT)

    execute {
        val owners = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.name == SHOW_RATE_US_WHEN && it.implementation != null }) owners += classDef
        }
        if (owners.isEmpty()) throw PatchException("Couldn't find where the app shows its rate us sheet")

        owners.forEach { classDef ->
            mutableClassDefBy(classDef).methods.filter { it.name == SHOW_RATE_US_WHEN && it.implementation != null }
                .forEach { method ->
                    val parameters = method.parameterTypes.map { it.toString() }
                    if (parameters.size != 5 || parameters[0] != "Ljava/lang/String;" || method.returnType != "Ljava/lang/Object;") {
                        throw PatchException("$SHOW_RATE_US_WHEN has changed")
                    }
                    method.requireLocalRegisters(1)
                    // Answer as when the sheet's conditions aren't met: call onConditionNotMet, whose result is
                    // Unit, and finish with it, so whatever waits on the sheet goes on.
                    method.addInstructions(
                        0,
                        """
                            invoke-interface { p3 }, ${parameters[2]}->invoke()Ljava/lang/Object;
                            move-result-object v0
                            return-object v0
                        """
                    )
                }
        }
    }
}
