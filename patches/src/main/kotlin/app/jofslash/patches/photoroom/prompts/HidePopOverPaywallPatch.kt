package app.jofslash.patches.photoroom.prompts

import app.jofslash.patches.photoroom.shared.Constants.COMPATIBILITY_PHOTOROOM
import app.jofslash.patches.shared.requireLocalRegisters
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Decides whether the Pro offer pops up over the app on its own: after a number of exports ("export_count"), at
// most every "popover_frequency" days and only some days after the install ("days_since_install"). A suspend
// method that answers a Boolean.
internal object ShouldShowPopOverPaywallFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("export_count", "popover_frequency", "days_since_install"),
)

@Suppress("unused")
val hidePopOverPaywallPatch = bytecodePatch(
    name = "Hide Pro pop-up",
    description = "Stops the Pro offer from popping up on its own after you export a few pictures. It still opens " +
            "when you tap a Pro feature. Paid features stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_PHOTOROOM)

    execute {
        ShouldShowPopOverPaywallFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object v0
                """
            )
        }
    }
}
