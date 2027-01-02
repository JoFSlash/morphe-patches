package app.jofslash.patches.beelinguapp.ads

import app.jofslash.patches.beelinguapp.shared.Constants.COMPATIBILITY_BEELINGUAPP
import app.jofslash.patches.shared.methodsOf
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
            "button with a countdown in the story player. Paid features stay as they are.",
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
    }
}
