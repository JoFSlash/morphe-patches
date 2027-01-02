package app.jofslash.patches.applemusic.privacy

import app.jofslash.patches.applemusic.shared.Constants.COMPATIBILITY_APPLE_MUSIC
import app.jofslash.patches.shared.AD_PERMISSIONS
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.removePermissions
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val removeUnneededPermissionsPatch = resourcePatch(
    name = "Remove unneeded permissions",
    description = "Removes the permissions that only serve ads: the advertising ID and Android's ad services.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_APPLE_MUSIC)

    execute {
        editManifest { it.removePermissions(AD_PERMISSIONS) }
    }
}
