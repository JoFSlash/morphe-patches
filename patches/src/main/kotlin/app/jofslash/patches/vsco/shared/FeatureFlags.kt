package app.jofslash.patches.vsco.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** VSCO's list of remote feature flags (GrowthBook). The class name is kept, its fields are renamed. */
private const val FEATURE_FLAG = "Lcom/vsco/cam/featureflags/FeatureFlag;"

private const val GROWTHBOOK = "Lcom/sdk/growthbook/GrowthBookSDK;"

/**
 * Makes every place that asks GrowthBook whether the remote feature flag [id] (such as
 * "android-global-menu-vsco-one-banner") is on get "off". Throws when the flag or every such place
 * is gone.
 */
internal fun BytecodePatchContext.turnOffFeatureFlag(id: String) {
    // The enum's static block builds each flag from its id and stores it in a field: the first
    // field stored after the flag's id holds the flag.
    val flagField = mutableClassDefByOrNull(FEATURE_FLAG)
        ?.methods?.firstOrNull { it.name == "<clinit>" }
        ?.implementation?.instructions?.toList()
        ?.let { instructions ->
            val start = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == id
            }
            if (start < 0) return@let null
            instructions.drop(start).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
                ?.let { ((it as ReferenceInstruction).reference as FieldReference).name }
        } ?: throw PatchException("Couldn't find the feature flag $id")

    fun isFlagRead(instruction: Instruction): Boolean {
        if (instruction.opcode != Opcode.SGET_OBJECT) return false
        val field = (instruction as ReferenceInstruction).reference as? FieldReference ?: return false
        return field.definingClass == FEATURE_FLAG && field.name == flagField
    }

    val readers = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type == FEATURE_FLAG) return@classDefForEach
        if (classDef.methods.any { m -> m.implementation?.instructions?.any { isFlagRead(it) } == true }) {
            readers += classDef
        }
    }

    // Where the app asks GrowthBook whether the flag is on, the answer becomes "off".
    var changed = 0
    readers.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            val read = instructions.indexOfFirst { isFlagRead(it) }
            if (read < 0) return@forEach
            // The check follows the read within a few instructions (getClass, the provider, the id).
            val isOn = (read until minOf(read + 12, instructions.size)).firstOrNull { i ->
                val reference = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == GROWTHBOOK && reference.name == "isOn"
            } ?: return@forEach
            val result = instructions.getOrNull(isOn + 1)
            if (result?.opcode != Opcode.MOVE_RESULT) return@forEach
            method.addInstruction(isOn + 2, "const/4 v${(result as OneRegisterInstruction).registerA}, 0x0")
            changed++
        }
    }
    if (changed == 0) throw PatchException("Couldn't find where the feature flag $id is read")
}
