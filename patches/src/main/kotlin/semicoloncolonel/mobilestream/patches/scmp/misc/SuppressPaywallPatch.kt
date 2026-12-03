package semicoloncolonel.mobilestream.patches.scmp.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.scmp.shared.Constants

// SCMP 7.2.9.
//
// Two paths show the paywall:
// 1. ArticlesActivity.initDataBinding$lambda$1 shows PlusPaywallBSDFragment (native sheet).
// 2. o8/i0.J, o8/i0.N, and SCMPApplication.u2 apply the Piano web template.
//
// Returning early from all four stops both.

private const val PIANO_HANDLER = "Lo8/i0;"

internal object ShowPaywallFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/scmp/scmpapp/article/view/activity/ArticlesActivity;",
    name = "initDataBinding\$lambda\$1",
    returnType = "Lkotlin/Unit;",
    parameters = listOf(
        "Lcom/scmp/scmpapp/article/view/activity/ArticlesActivity;",
        "LAc/A;",
    ),
)

internal object PianoMeteringTemplateFingerprint : Fingerprint(
    definingClass = PIANO_HANDLER,
    name = "J",
    returnType = "Lkotlin/Unit;",
    parameters = listOf("Lo8/M;", "Z", "Lid/d;"),
)

internal object PianoPaywallTemplateFingerprint : Fingerprint(
    definingClass = PIANO_HANDLER,
    name = "N",
    returnType = "Lkotlin/Unit;",
    parameters = listOf("Lo8/M;", "Lid/d;"),
)

internal object PianoApplicationTemplateFingerprint : Fingerprint(
    definingClass = "Lcom/scmp/scmpapp/common/application/SCMPApplication;",
    name = "u2",
    returnType = "Lkotlin/Unit;",
    parameters = listOf(
        "Lcom/scmp/scmpapp/common/application/SCMPApplication;",
        "Lid/d;",
    ),
)

@Suppress("unused")
val suppressPianoPaywallPatch = bytecodePatch(
    name = "Suppress Piano paywall",
    description = "Stops the paywall bottom sheet and Piano web template from being shown after the article body has loaded.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        listOf(
            ShowPaywallFragmentFingerprint,
            PianoMeteringTemplateFingerprint,
            PianoPaywallTemplateFingerprint,
            PianoApplicationTemplateFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0",
            )
        }
    }
}
