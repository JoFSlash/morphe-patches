package app.jofslash.patches.beelinguapp.ads

import app.jofslash.patches.beelinguapp.shared.Constants.COMPATIBILITY_BEELINGUAPP
import app.jofslash.patches.shared.methodsOf
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

/** The round button with a countdown in the story player that opens a Premium offer. */
private const val PROMO_BUTTON = "Lcom/david/android/languageswitch/ui/PromoFloatingActionButton;"

/** The main screens, with the orange Premium bar (and its countdown) above the bottom navigation. */
private val MAIN_LAYOUTS = listOf(
    "res/layout/activity_main.xml",
    "res/layout/activity_main_lp.xml",
    "res/layout/activity_main_tv.xml",
)
private const val PREMIUM_BAR = "premium_bar_and_shadow"

private const val MAIN_ACTIVITY = "Lcom/david/android/languageswitch/ui/MainActivity;"

/** Logged when the "Keep learning for free!" screen has to wait for another dialog. */
private const val KEEP_LEARNING_FREE = "KeepLearningFree: deferred, another dialog is up"

/** The place the full-screen "Unlock all features" offer says it was opened from. */
private const val MAIN_PAGE = "MainPage"

private fun Method.strings() = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}.orEmpty()

private fun Method.calls(definingClass: String, name: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
        ref.definingClass == definingClass && ref.name == name
    } == true
} == true

private val hidePremiumBarPatch = resourcePatch {
    execute {
        for (path in MAIN_LAYOUTS) {
            document(path).use { document ->
                val all = document.getElementsByTagName("*")
                val bars = (0 until all.length)
                    .map { all.item(it) as Element }
                    .filter { it.getAttribute("android:id").substringAfter('/') == PREMIUM_BAR }
                if (bars.isEmpty()) throw PatchException("Couldn't find the Premium bar in $path")
                // The app only switches the bar between shown and gone, so with no height it never takes room.
                bars.forEach { it.setAttribute("android:layout_height", "0dp") }
            }
        }
    }
}

@Suppress("unused")
val hidePremiumPromosPatch = bytecodePatch(
    name = "Hide Premium promos",
    description = "Hides the orange Premium bar with a countdown above the bottom menu and the round Premium " +
            "button with a countdown in the story player, and stops the \"Unlock all features\" offer and the " +
            "\"Keep learning for free!\" screen from opening on their own when the app starts. Premium still opens " +
            "from the app's own buttons. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_BEELINGUAPP)
    dependsOn(hidePremiumBarPatch)

    execute {
        val classDef = mutableClassDefBy(PROMO_BUTTON)
        if (classDef.methods.any { it.name == "setVisibility" && it.parameterTypes == listOf("I") }) {
            throw PatchException("$PROMO_BUTTON already has setVisibility")
        }
        // Whenever the app shows the button, it stays gone.
        classDef.methods.add(
            ImmutableMethod(
                PROMO_BUTTON,
                "setVisibility",
                listOf(ImmutableMethodParameter("I", null, null)),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                // One local register, then this and the visibility.
                MutableMethodImplementation(3),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        const/16 v0, 0x8
                        invoke-super { p0, v0 }, ${classDef.superclass}->setVisibility(I)V
                        return-void
                    """
                )
            }
        )
        // It starts out shown from the layout, so it is also hidden when it is made.
        val constructors = methodsOf(PROMO_BUTTON, "<init>")
        constructors.forEach { constructor ->
            val instructions = constructor.implementation!!.instructions.toList()
            val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (end < 0) throw PatchException("Couldn't find the end of a $PROMO_BUTTON constructor")
            // The parameters are free again at the end, so the first one after this holds the visibility.
            constructor.addInstructions(
                end,
                """
                    const/16 p1, 0x8
                    invoke-virtual { p0, p1 }, $PROMO_BUTTON->setVisibility(I)V
                """
            )
        }

        val main = mutableClassDefBy(MAIN_ACTIVITY)

        // Shows the full-screen "Unlock all features / Get Full Access Now" offer. Its first parameter is true when
        // you tap a Premium button and false when the app opens it on its own at start: only go on when tapped.
        val offers = main.methods.filter {
            it.returnType == "V" && it.parameterTypes == listOf("Z", "Z") &&
                    MAIN_PAGE in it.strings() && it.calls("Landroid/app/Dialog;", "show")
        }
        if (offers.size != 1) throw PatchException("Expected one method showing the Premium offer, found ${offers.size}")
        offers.single().apply {
            // p1 as a plain register: if-nez only reaches v0-v15.
            if (implementation!!.registerCount - 2 > 15) throw PatchException("The tapped flag is past v15")
            addInstructionsWithLabels(
                0,
                """
                    if-nez p1, :tapped
                    return-void
                """,
                ExternalLabel("tapped", getInstruction(0)),
            )
        }

        // Shows "Keep learning for free!" and answers whether it did: it never does, so the app goes on as if
        // it had been closed.
        val keepLearning = main.methods.filter { it.returnType == "Z" && KEEP_LEARNING_FREE in it.strings() }
        if (keepLearning.size != 1) {
            throw PatchException("Expected one method showing Keep learning for free, found ${keepLearning.size}")
        }
        keepLearning.single().apply {
            if (implementation!!.registerCount - parameterTypes.size - 1 < 1) throw PatchException("No free register")
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """
            )
        }
    }
}
