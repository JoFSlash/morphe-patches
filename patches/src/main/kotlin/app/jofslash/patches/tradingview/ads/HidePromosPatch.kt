package app.jofslash.patches.tradingview.ads

import app.jofslash.patches.shared.hasClass
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.tradingview.shared.Constants.COMPATIBILITY_TRADINGVIEW
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val APP = "Lcom/tradingview/tradingviewapp"

/** Picks what the app opens on its own at start: a sale (Black Friday, Cyber Monday), an early bird or entry offer. */
private const val STARTUP_PROMOS = "$APP/gopro/impl/startuppromo/StartupPromoInteractorImpl;"

/** Picks the one banner at the top or bottom of the watchlist. */
private const val WATCHLIST_BANNERS = "$APP/watchlist/impl/module/symbols/interactor/WatchlistBannerInteractorImpl;"
private const val BANNER = "$APP/feature/banner/api/model/WatchlistBanner"

/** The watchlist banners that offer a paid plan or ask you to invite friends. The account deletion one stays. */
private val PROMO_BANNERS = listOf(
    "$BANNER\$PromoHeader;",
    "$BANNER\$PromoFooter;",
    "$BANNER\$EarlyBirdHeader;",
    "$BANNER\$BlackFridayTeaserHeader;",
    "$BANNER\$RafHeader;",
)

private const val FILTER = "morpheWithoutPromo"

@Suppress("unused")
val hidePromosPatch = bytecodePatch(
    name = "Hide promos",
    description = "Stops the offers for a paid plan that open on their own when the app starts (sales, early bird " +
            "and entry offers) and hides the offer and invite banners in the watchlist. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_TRADINGVIEW)

    execute {
        // Suspend methods: each answers at once that there's nothing to show. Some have no local registers, so
        // the answer goes in p1, the continuation, which isn't needed any more.
        listOf("getForcedPromoOrNull", "getEntryOfferSheetExperimentOrNull").forEach { name ->
            methodOf(STARTUP_PROMOS, name).apply {
                if (parameterTypes.size != 1) throw PatchException("$name takes other parameters")
                addInstructions(0, "const/4 p1, 0x0\nreturn-object p1")
            }
        }
        methodOf(STARTUP_PROMOS, "shouldShowEarlyBirdPromo").apply {
            if (parameterTypes.size != 1) throw PatchException("shouldShowEarlyBirdPromo takes other parameters")
            addInstructions(0, "sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object p1")
        }

        // The watchlist banner: a promo banner becomes no banner. The suspend method also returns the marker that
        // it is waiting, which isn't a banner and passes through.
        PROMO_BANNERS.forEach { if (!hasClass(it)) throw PatchException("Couldn't find the watchlist banner $it") }
        val classDef = mutableClassDefBy(WATCHLIST_BANNERS)
        val getBanner = methodOf(WATCHLIST_BANNERS, "getWatchlistBanner")
        classDef.methods.add(
            ImmutableMethod(
                WATCHLIST_BANNERS,
                FILTER,
                listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
                "Ljava/lang/Object;",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                // One local register, then the banner.
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(
                    0,
                    PROMO_BANNERS.joinToString("\n") { "instance-of v0, p0, $it\nif-nez v0, :drop" } +
                            """

                                return-object p0
                                :drop
                                const/4 p0, 0x0
                                return-object p0
                            """
                )
            }
        )
        val instructions = getBanner.implementation!!.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        if (returns.isEmpty()) throw PatchException("Couldn't find where the watchlist banner is returned")
        // The return itself becomes the call, so branches that jump to it still reach it.
        returns.reversed().forEach { index ->
            val register = (instructions[index] as OneRegisterInstruction).registerA
            val call = "$WATCHLIST_BANNERS->$FILTER(Ljava/lang/Object;)Ljava/lang/Object;"
            getBanner.replaceInstruction(
                index,
                if (register < 16) "invoke-static { v$register }, $call" else "invoke-static/range { v$register .. v$register }, $call"
            )
            getBanner.addInstructions(index + 1, "move-result-object v$register\nreturn-object v$register")
        }
    }
}
