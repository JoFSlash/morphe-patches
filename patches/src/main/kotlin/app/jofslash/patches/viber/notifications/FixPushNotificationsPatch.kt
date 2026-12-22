package app.jofslash.patches.viber.notifications

import app.jofslash.patches.shared.sendOfficialCertToFirebase
import app.jofslash.patches.viber.shared.Constants.COMPATIBILITY_VIBER
import app.jofslash.patches.viber.shared.Constants.SIGNATURE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val fixPushNotificationsPatch = bytecodePatch(
    name = "Fix push notifications",
    description = "Makes messages and calls show up while Viber is closed. Viber's Firebase key only " +
            "accepts the official app's signature, so a patched app never gets a push token.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_VIBER)

    execute {
        if (sendOfficialCertToFirebase(SIGNATURE) == 0) throw PatchException("Firebase Installations not found")
    }
}
