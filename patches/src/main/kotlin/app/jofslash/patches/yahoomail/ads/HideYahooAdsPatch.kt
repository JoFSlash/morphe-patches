package app.jofslash.patches.yahoomail.ads

import app.jofslash.patches.shared.requireLocalRegisters
import app.jofslash.patches.yahoomail.shared.Constants.COMPATIBILITY_YAHOO_MAIL
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

// The app's settings that its servers can change (FluxConfigName). Each is an enum constant named after its key.
internal object FluxConfigNameInitFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("FLURRY_ADS", "flurry_ads", "SMSDK_FETCH_PENCIL_ADS"),
)

/**
 * The settings that turn on an ad: the ads between the mails (pencil ads) and at the end of the list, in search,
 * in a mail, on top of a mail, in the calendar, and which networks may fill them (Yahoo's own, Google's ad
 * manager through Yahoo, Taboola, Flurry).
 */
private val AD_SWITCHES = listOf(
    "FLURRY_ADS",
    "SM_ADS",
    "SM_SPONSORED_MOMENT_ADS",
    "SM_LARGE_CARD_ADS",
    "SM_WATERFALL_ADS",
    "SM_GAM_ADS",
    "SM_GAM_SPOTLIGHT_ADS",
    "SM_GAM_PREMIUM_AD_MESSAGE_LIST",
    "SM_GAM_PREMIUM_AD_TOM",
    "SM_GAM_PLANNER_AD_GAMECAL",
    "SM_GAM_PREMIUM_AD_MESSAGE_READ_FULLSCREEN",
    "CUSTOM_NATIVE_TEMPLATE_AD",
    "SPONSORED_PLANNER_EVENT",
    "INFINITE_EMAIL_LIST_ADS",
    "SEARCH_ADS",
    "SHOW_CACHED_SEARCH_ADS",
    "SEARCH_AD_BACKFILL",
    "TOM_AD_BACKFILL",
    "GRAPHICAL_ADS",
    "SHOW_GRAPHICAL_LARGE_CARD_ADS",
    "SHOW_GRAPHICAL_LANDSCAPE_ADS",
    "ACP_PENCIL1_GAM",
    "ACP_PENCIL2_GAM",
    "SMSDK_RENDER_PENCIL_ADS",
    "SMSDK_FETCH_PENCIL_ADS",
    "SHOW_SECOND_PENCIL_AD",
    "TABOOLA_API_NATIVE_ADS",
)

/** The settings that turn an ad off: the ad that peeks in at the top of the inbox. */
private val AD_OFF_SWITCHES = listOf("DISABLE_PEEK_ADS", "DISABLE_GRAPHICAL_PEEK_ADS")

@Suppress("unused")
val hideYahooAdsPatch = bytecodePatch(
    name = "Hide Yahoo ads",
    description = "Turns off the ads from Yahoo's own ad servers and the networks it uses (Taboola, Flurry): the " +
            "sponsored mails in the inbox, the ads in search, in a mail and in the calendar. Paid features stay " +
            "as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_YAHOO_MAIL)

    execute {
        val settings = FluxConfigNameInitFingerprint.classDef
        val settingType = settings.type
        val names = settings.staticFields.filter { it.type == settingType }.map { it.name }.toSet()
        val off = AD_SWITCHES.filter { it in names }
        val on = AD_OFF_SWITCHES.filter { it in names }
        // A newer app may drop a setting; only the main ones have to be there.
        listOf("FLURRY_ADS", "SM_ADS", "SMSDK_FETCH_PENCIL_ADS").forEach {
            if (it !in names) throw PatchException("Couldn't find the setting $it")
        }

        // Every on/off setting is read through one method of the settings' companion: (setting, state, props) -> Z.
        val companionPrefix = settingType.removeSuffix(";") + "$"
        val readers = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith(companionPrefix)) return@classDefForEach
            classDef.methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Z" &&
                        it.parameterTypes.size == 3 && it.parameterTypes[0].toString() == settingType
            }.forEach { readers += classDef.type to it.name }
        }
        if (readers.size != 1) throw PatchException("Expected one reader of the on/off settings, found ${readers.size}")
        val (readerClass, readerName) = readers.single()
        val reader = mutableClassDefBy(readerClass).methods.single {
            it.name == readerName && it.returnType == "Z" && it.parameterTypes.size == 3 &&
                    it.parameterTypes[0].toString() == settingType
        }
        reader.requireLocalRegisters(2)

        fun checks(list: List<String>, label: String) = list.joinToString("\n") {
            "sget-object v0, $settingType->$it:$settingType\nif-eq v1, v0, :$label"
        }
        reader.addInstructionsWithLabels(
            0,
            // The setting is copied to v1 first: the method has many registers, and if-eq only reaches v0-v15.
            """
                move-object/from16 v1, p0
                ${checks(off, "off")}
                ${checks(on, "on")}
                goto :original
                :off
                const/4 v0, 0x0
                return v0
                :on
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("original", reader.getInstruction(0)),
        )
    }
}
