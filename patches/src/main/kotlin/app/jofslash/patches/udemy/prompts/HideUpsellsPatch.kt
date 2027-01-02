package app.jofslash.patches.udemy.prompts

import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.requireLocalRegisters
import app.jofslash.patches.shared.returnEarly
import app.jofslash.patches.udemy.shared.Constants.COMPATIBILITY_UDEMY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** Adds the rows of the home screen (Featured). */
private const val FEATURED_ROWS = "Lcom/udemy/android/featured/FeaturedRvController;"

/**
 * The rows that sell something instead of showing courses: the Personal Plan subscription (two kinds), Udemy
 * Business and certification exam vouchers.
 */
private val UPSELL_ROWS = listOf("buildSubsUpsell", "buildNativeSubUpsell", "buildUfbPromo", "buildVouchersPromo")

/** Opens the full screen "Top picks from Personal Plan" offer over the home screen. */
private const val PERSONAL_PLAN_POPUP = "Lcom/udemy/android/featured/FeaturedViewModel\$tryShowPersonalPlanLandingPopup\$2;"

@Suppress("unused")
val hideUpsellsPatch = bytecodePatch(
    name = "Hide upsells",
    description = "Hides the Personal Plan, Udemy Business and exam voucher offers between the courses on the home " +
            "screen, and the Personal Plan offer that opens over it on its own. Paid features stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_UDEMY)

    execute {
        UPSELL_ROWS.forEach { name ->
            val method = methodOf(FEATURED_ROWS, name)
            if (method.returnType != "V") throw PatchException("$FEATURED_ROWS->$name doesn't return void")
            method.returnEarly()
        }

        // The coroutine that shows the offer finishes at once. Kotlin's Unit has a shortened name here, so it is
        // read where the method itself reads it.
        methodOf(PERSONAL_PLAN_POPUP, "invokeSuspend").apply {
            val unit = implementation!!.instructions.firstNotNullOfOrNull { instruction ->
                if (instruction.opcode != Opcode.SGET_OBJECT) return@firstNotNullOfOrNull null
                ((instruction as ReferenceInstruction).reference as FieldReference).takeIf { it.type == "Lkotlin/Unit;" }
            } ?: throw PatchException("Couldn't find Kotlin's Unit in $PERSONAL_PLAN_POPUP")
            requireLocalRegisters(1)
            addInstructions(0, "sget-object v0, ${unit.definingClass}->${unit.name}:${unit.type}\nreturn-object v0")
        }
    }
}
