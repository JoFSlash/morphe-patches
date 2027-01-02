package app.jofslash.patches.deepl.privacy

import app.jofslash.patches.deepl.shared.Constants.COMPATIBILITY_DEEPL
import app.jofslash.patches.shared.requireLocalRegisters
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The gRPC call that sends DeepL's client events (CETA). */
private const val CLIENT_EVENT_PUSH = "/deepl.pb.tracking.client_event.ClientEventService/Push"

/** The log tag both senders write each event to before sending it. */
private const val STATISTICS_LOG = "StatisticsLog"

private fun Method.strings() = (implementation?.instructions ?: emptyList()).mapNotNull {
    if (it.opcode != Opcode.CONST_STRING && it.opcode != Opcode.CONST_STRING_JUMBO) null
    else ((it as ReferenceInstruction).reference as StringReference).string
}

/** The Unit object a suspend method returns at its end: sget-object Unit.INSTANCE, return-object. */
private fun Method.unitReturned(): FieldReference? {
    val instructions = implementation?.instructions?.toList() ?: return null
    for (index in instructions.indices.reversed()) {
        if (instructions[index].opcode != Opcode.RETURN_OBJECT) continue
        val read = instructions.getOrNull(index - 1) ?: continue
        if (read.opcode != Opcode.SGET_OBJECT) continue
        val field = (read as ReferenceInstruction).reference as FieldReference
        if (field.definingClass == field.type) return field
    }
    return null
}

@Suppress("unused")
val blockUsageStatisticsPatch = bytecodePatch(
    name = "Block usage statistics",
    description = "Stops the app from sending DeepL what you do in it (screens, taps, experiments). Translating is not affected.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_DEEPL)

    execute {
        // One class sends both kinds of statistics: client events through CLIENT_EVENT_PUSH and
        // app statistics through the statistics service (s.deepl.com). Each sender is a suspend
        // method that logs the event under STATISTICS_LOG first; they now finish at once.
        val senders = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            val methods = classDef.methods.map { it to it.strings() }
            if (methods.none { (_, strings) -> CLIENT_EVENT_PUSH in strings }) return@classDefForEach
            methods.filter { (_, strings) -> STATISTICS_LOG in strings }
                .forEach { (method, _) -> senders += classDef to method }
        }
        if (senders.size != 2) throw PatchException("Expected 2 statistics senders, found ${senders.size}")

        senders.forEach { (classDef, method) ->
            val unit = method.unitReturned()
                ?: throw PatchException("${classDef.type}->${method.name} doesn't return Unit")
            val mutableMethod = mutableClassDefBy(classDef).methods.first {
                it.name == method.name && it.parameterTypes == method.parameterTypes &&
                        it.returnType == method.returnType
            }
            mutableMethod.requireLocalRegisters(1)
            mutableMethod.addInstructions(
                0,
                """
                    sget-object v0, ${unit.definingClass}->${unit.name}:${unit.type}
                    return-object v0
                """
            )
        }
    }
}
