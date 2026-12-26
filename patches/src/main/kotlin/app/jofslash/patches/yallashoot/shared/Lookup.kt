package app.jofslash.patches.yallashoot.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * From 6.0.20 R8 renames the app's Java side too (the Flutter plugins, Firebase and the Flutter
 * embedding), so classes are found by the strings in their code and by the shape of their methods.
 */

/** Whether the code of the method has the string [string]. */
internal fun Method.hasString(string: String): Boolean = implementation?.instructions?.any { insn ->
    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as ReferenceInstruction).reference as StringReference).string == string
} == true

/** The methods whose code has the string [string] and that [matches] picks. */
internal fun BytecodePatchContext.methodsWithString(
    string: String,
    matches: (Method) -> Boolean = { true },
): List<MutableMethod> {
    val types = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.methods.any { it.hasString(string) && matches(it) }) types += classDef.type
    }
    return types.flatMap { type -> mutableClassDefBy(type).methods.filter { it.hasString(string) && matches(it) } }
}

/** The one method whose code has the string [string] and that [matches] picks. */
internal fun BytecodePatchContext.methodWithString(
    string: String,
    what: String,
    matches: (Method) -> Boolean = { true },
): MutableMethod {
    val methods = methodsWithString(string, matches)
    if (methods.size != 1) throw PatchException("Expected one $what, found ${methods.size}")
    return methods.single()
}

/** The parameter types of the method as strings. */
internal fun Method.parameters(): List<String> = parameterTypes.map { it.toString() }

/** Whether the method is static. */
internal fun Method.isStatic(): Boolean = AccessFlags.STATIC.isSet(accessFlags)
