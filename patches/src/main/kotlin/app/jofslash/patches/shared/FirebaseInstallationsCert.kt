package app.jofslash.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CERT_HEADER = "X-Android-Cert"
private const val FIS_ERROR = "Firebase Installations Service is unavailable. Please try again later."

private fun Method.strings() = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}.orEmpty()

private fun isFisConnection(method: Method) = method.strings().let { CERT_HEADER in it && FIS_ERROR in it }

/**
 * Firebase Installations sends the app's certificate with the app's API key, and the key often only
 * accepts the official certificate. A re-signed app then gets 403, no Firebase installation and so no
 * push token. This makes the request send the official certificate's SHA-1 ([signature]) instead.
 * Works where R8 has inlined the certificate lookup into the method that opens the connection.
 *
 * Returns the number of requests changed.
 */
internal fun BytecodePatchContext.sendOfficialCertToFirebase(signature: String): Int {
    val owners = mutableListOf<ClassDef>()
    classDefForEach { classDef -> if (classDef.methods.any(::isFisConnection)) owners += classDef }
    var changed = 0
    owners.forEach { classDef ->
        mutableClassDefBy(classDef).methods.filter(::isFisConnection).forEach { method ->
            val instructions = method.implementation!!.instructions.toList()
            // const-string vN, "X-Android-Cert" ... invoke-virtual {conn, vN, value}, addRequestProperty
            val headerIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == CERT_HEADER
            }
            val headerRegister = (instructions[headerIndex] as OneRegisterInstruction).registerA
            val callIndex = (headerIndex + 1 until instructions.size).first { i ->
                val insn = instructions[i]
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as MethodReference).name == "addRequestProperty" &&
                    (insn as FiveRegisterInstruction).registerD == headerRegister
            }
            val valueRegister = (instructions[callIndex] as FiveRegisterInstruction).registerE
            if (valueRegister == headerRegister) throw PatchException("Unexpected $CERT_HEADER call")
            method.addInstruction(callIndex, "const-string v$valueRegister, \"${signature.uppercase()}\"")
            changed++
        }
    }
    return changed
}
