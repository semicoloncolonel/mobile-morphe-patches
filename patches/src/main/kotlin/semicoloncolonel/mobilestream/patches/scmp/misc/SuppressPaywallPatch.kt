package semicoloncolonel.mobilestream.patches.scmp.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.scmp.shared.Constants

// SCMP 7.2.9.
//
// The paywall bottom sheet is shown by ArticlesActivity.initDataBinding$lambda$1,
// which creates and shows PlusPaywallBSDFragment.
//
// Returning early from that method stops the fragment from being shown.
// Article loading is unchanged.

internal object ShowPaywallFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/scmp/scmpapp/article/view/activity/ArticlesActivity;",
    name = "initDataBinding\$lambda\$1",
    returnType = "Lkotlin/Unit;",
    parameters = listOf(
        "Lcom/scmp/scmpapp/article/view/activity/ArticlesActivity;",
        "LAc/A;",
    ),
)

@Suppress("unused")
val suppressPianoPaywallPatch = bytecodePatch(
    name = "Suppress Piano paywall",
    description = "Stops the paywall bottom sheet from being shown after the article body has loaded.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        ShowPaywallFragmentFingerprint.method.addInstructions(
            0,
            "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0",
        )
    }
}
