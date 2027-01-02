package app.jofslash.patches.app1dm.ads

import app.jofslash.patches.app1dm.shared.Constants.COMPATIBILITY_ONE_DM
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The setting the server turns on while 1DM+ is on sale. */
private const val SALE_KEY = "idmp_sale"

@Suppress("unused")
val hideSaleTitlePatch = bytecodePatch(
    name = "Hide 1DM+ sale title",
    description = "Stops the title of the main screen from turning into a \"1DM+ on sale\" offer that opens the store when tapped.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_ONE_DM)

    execute {
        // The settings loader reads the sale flag with getBoolean("idmp_sale", false): the main
        // screen then adds "1DM+ on sale" under its title and makes the toolbar open the offer.
        // The flag is now always read as false.
        val hits = mutableListOf<Triple<ClassDef, Method, Int>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.CONST_STRING) return@forEachIndexed
                    val string = ((instruction as ReferenceInstruction).reference as StringReference).string
                    if (string != SALE_KEY) return@forEachIndexed
                    val call = instructions.getOrNull(index + 1) ?: return@forEachIndexed
                    if (call.opcode != Opcode.INVOKE_VIRTUAL) return@forEachIndexed
                    val reference = (call as ReferenceInstruction).reference as MethodReference
                    if (reference.returnType != "Z" ||
                        reference.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Z")
                    ) return@forEachIndexed
                    if (instructions.getOrNull(index + 2)?.opcode != Opcode.MOVE_RESULT) return@forEachIndexed
                    hits += Triple(classDef, method, index + 2)
                }
            }
        }
        if (hits.isEmpty()) throw PatchException("Couldn't find where the 1DM+ sale setting is read")

        hits.forEach { (classDef, method, index) ->
            val mutableMethod = mutableClassDefBy(classDef).methods.first {
                it.name == method.name && it.parameterTypes == method.parameterTypes &&
                        it.returnType == method.returnType
            }
            val register = (mutableMethod.implementation!!.instructions[index] as OneRegisterInstruction).registerA
            mutableMethod.replaceInstruction(index, BuilderInstruction21s(Opcode.CONST_16, register, 0))
        }
    }
}
