package app.jofslash.patches.app9gag.update

import app.jofslash.patches.app9gag.shared.Constants.COMPATIBILITY_NINE_GAG
import app.jofslash.patches.shared.returnEarly
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** "9GAG Update: You're running a version of 9GAG that is no longer supported", with a "Later (n)" countdown. */
private const val CHECK_UPGRADE_DIALOG = "Lcom/ninegag/android/app/ui/base/dialog/CheckUpgradeDialog;"

@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable update prompts",
    description = "Stops the \"9GAG Update\" window that says this version is no longer supported and, " +
        "after a few \"Later\" taps, can't be closed any more.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_NINE_GAG)

    execute {
        // The window is made and shown in one method without parameters; it now does nothing.
        val shows = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (classDef.type == CHECK_UPGRADE_DIALOG) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.returnType != "V" || method.parameterTypes.isNotEmpty()) return@forEach
                val creates = method.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        ((it as ReferenceInstruction).reference as TypeReference).type == CHECK_UPGRADE_DIALOG
                } ?: false
                if (creates) shows += classDef to method
            }
        }
        val (classDef, method) = shows.singleOrNull()
            ?: throw PatchException("Expected one place that shows the update window, found ${shows.size}")

        mutableClassDefBy(classDef).methods.first {
            it.name == method.name && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.returnEarly()
    }
}
