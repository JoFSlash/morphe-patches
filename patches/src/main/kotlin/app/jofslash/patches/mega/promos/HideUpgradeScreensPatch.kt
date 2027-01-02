package app.jofslash.patches.mega.promos

import app.jofslash.patches.mega.shared.Constants.COMPATIBILITY_MEGA
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.requireLocalRegisters
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * The checks, run after you sign in, that decide whether MEGA opens the Upgrade screen (for a
 * free account that was just created) and the screen with a special offer. Their names are kept.
 */
private val AUTO_OPEN_CHECKS = listOf(
    "Lmega/privacy/android/domain/usecase/account/ShouldShowUpgradeAccountUseCase;",
    "Lmega/privacy/android/domain/usecase/billing/ShouldShowSubscriptionOfferUseCase;",
)

@Suppress("unused")
val hideUpgradeScreensPatch = bytecodePatch(
    name = "Hide upgrade screens",
    description = "Stops MEGA from opening the Upgrade screen and its special offers by itself after you sign in. " +
            "You can still upgrade from the menu. Paid features stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_MEGA)

    execute {
        // Each is a suspend function a(continuation): answer "no" at once.
        AUTO_OPEN_CHECKS.forEach { classType ->
            methodOf(classType, "a", listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;")).apply {
                requireLocalRegisters(1)
                addInstructions(
                    0,
                    """
                        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                        return-object v0
                    """,
                )
            }
        }
    }
}
