package app.jofslash.patches.audible.upsells

import app.jofslash.patches.audible.shared.Constants.COMPATIBILITY_AUDIBLE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/**
 * Audible's own switch for the membership upsell sheet on the home screen. Audible turns it on from its servers
 * per marketplace; while it's on, the home screen skips the sheet and shows nothing in its place.
 */
private const val DISABLE_UPSELL_SHEET_TOGGLER = "Lcom/audible/application/debug/DisableUpsellBottomSheetToggler;"

@Suppress("unused")
val hideUpsellSheetPatch = bytecodePatch(
    name = "Hide membership upsell",
    description = "Stops the sheet that asks you to start or upgrade a membership from opening on the home screen. " +
            "Your membership, credits and paid features stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_AUDIBLE)

    execute {
        val toggler = mutableClassDefBy(DISABLE_UPSELL_SHEET_TOGGLER)
        val base = mutableClassDefBy(toggler.superclass ?: throw PatchException("The upsell switch has no superclass"))

        // isEnabled() asks a second method, which the home screen also asks directly; both now say "on".
        val isEnabled = base.methods.singleOrNull { it.name == "isEnabled" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            ?: throw PatchException("Couldn't find the feature switch's isEnabled")
        val evaluate = isEnabled.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            ((instruction as ReferenceInstruction).reference as MethodReference)
                .takeIf { it.definingClass == base.type && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        } ?: throw PatchException("Couldn't find what the feature switch's isEnabled asks")

        for (name in listOf("isEnabled", evaluate.name)) {
            val overridden = base.methods.single { it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            if (AccessFlags.FINAL.isSet(overridden.accessFlags)) throw PatchException("${base.type}->$name is final")
            if (toggler.methods.any { it.name == name && it.parameterTypes.isEmpty() }) {
                throw PatchException("$DISABLE_UPSELL_SHEET_TOGGLER already has $name")
            }
            toggler.methods.add(
                ImmutableMethod(
                    toggler.type,
                    name,
                    listOf(),
                    "Z",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    // One local register, then this.
                    MutableMethodImplementation(2),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            const/4 v0, 0x1
                            return v0
                        """
                    )
                }
            )
        }
    }
}
