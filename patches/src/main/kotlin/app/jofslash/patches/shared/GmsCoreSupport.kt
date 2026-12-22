/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.jofslash.patches.shared

import app.jofslash.patches.shared.GmsCoreLists.ACTIONS
import app.jofslash.patches.shared.GmsCoreLists.AUTHORITIES
import app.jofslash.patches.shared.GmsCoreLists.PERMISSIONS
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.util.logging.Logger

/** Package prefix of MicroG-RE, the GmsCore build Morphe and ReVanced use. */
private const val VENDOR = "app.revanced"
private const val GMS_CORE_PACKAGE = "$VENDOR.android.gms"

/** A string only GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int) has. */
private const val AVAILABILITY_STRING = "The Google Play services resources were not found. " +
        "Check your project configuration to ensure that the resources are included."

/** Maps a Google Play services string to its MicroG-RE counterpart, or null to keep it. */
private fun gmsCoreString(value: String): String? {
    if (value == "com.google") return VENDOR
    if (value == "com.google.android.gms") return GMS_CORE_PACKAGE
    if (value in PERMISSIONS || value in ACTIONS || value in AUTHORITIES) {
        return value.replace("com.google", VENDOR)
    }
    if (value.startsWith("content://")) {
        AUTHORITIES.firstOrNull { value.startsWith("content://$it") }?.let {
            return value.replace("content://$it", "content://" + it.replace("com.google", VENDOR))
        }
    }
    return null
}

/**
 * Makes isGooglePlayServicesAvailable say yes. It checks that Play services is signed by Google,
 * and MicroG-RE has its own signature. Some apps strip the method; then there is nothing to do.
 */
private fun BytecodePatchContext.allowMicroG(): Int {
    val owners = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any(::isAvailabilityCheck)) owners += classDef
    }
    var changed = 0
    owners.forEach { classDef ->
        mutableClassDefBy(classDef).methods.filter(::isAvailabilityCheck).forEach {
            it.returnInt(0)
            changed++
        }
    }
    return changed
}

private fun isAvailabilityCheck(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "I") return false
    if (method.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;", "I")) return false
    return method.implementation?.instructions?.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == AVAILABILITY_STRING
    } == true
}

/**
 * A "GmsCore support" patch for an app that signs in with Google through Play services.
 * MicroG-RE answers Google with [packageName] and [signature] (SHA-1 of the maker's certificate),
 * which is what the app's Google sign-in client is registered for.
 */
internal fun microGSupportPatch(
    compatibility: Compatibility,
    packageName: String,
    signature: String,
): BytecodePatch {
    val resources = resourcePatch {
        execute {
            editManifest { document ->
                // Push messages and permissions come from MicroG-RE instead of Play services. The
                // advertising ID permission stays, so "Remove unneeded permissions" still finds it.
                val all = document.getElementsByTagName("*")
                for (i in 0 until all.length) {
                    val attributes = (all.item(i) as Element).attributes
                    for (j in 0 until attributes.length) {
                        val attribute = attributes.item(j)
                        val value = attribute.nodeValue
                        when {
                            value in AD_PERMISSIONS -> Unit
                            value.contains("com.google.android.c2dm") ->
                                attribute.nodeValue = value.replace("com.google.android.c2dm", "$VENDOR.android.c2dm")
                            value in PERMISSIONS ->
                                attribute.nodeValue = value.replace("com.google", VENDOR)
                        }
                    }
                }

                document.setMetaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME", packageName)
                document.setMetaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", signature)
                document.setMetaData("app.revanced.MICROG_PACKAGE_NAME", GMS_CORE_PACKAGE)

                // Android 11+ only lets the app see MicroG-RE when it is listed in <queries>.
                val manifest = document.documentElement
                val application = document.getElementsByTagName("application").item(0) as Element
                val queries = document.getElementsByTagName("queries").item(0) as Element?
                    ?: document.createElement("queries").also { manifest.insertBefore(it, application) }
                queries.appendChild(
                    document.createElement("package").apply { setAttribute("android:name", GMS_CORE_PACKAGE) }
                )
            }
        }
    }

    return bytecodePatch(
        name = "GmsCore support",
        description = "Makes signing in with Google and push notifications work through MicroG-RE instead of " +
                "Google Play services. A patched app can't sign in with Google through Play services, because " +
                "it is no longer signed by its maker. Needs MicroG-RE installed, with your Google account added " +
                "to it; without it, every other way to sign in still works.",
        default = true,
    ) {
        category("App")
        compatibleWith(compatibility)
        dependsOn(resources)

        execute {
            val log = Logger.getLogger("GmsCoreSupport")
            log.info("Moved ${replaceStrings(::gmsCoreString)} Play services strings to MicroG-RE")
            log.info("Changed ${allowMicroG()} Play services availability checks")
        }
    }
}
