package semicoloncolonel.mobilestream.patches.scmp.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.scmp.shared.Constants

// SCMP 7.2.9.
//
// Piano Composer injects the metering / paywall template after the GraphQL
// response has already delivered the full article body.
//
// The two methods that apply the template live in o8/i0 (file i0.1.smali):
//  - J(Lo8/M;ZLid/d;)Lkotlin/Unit;   → [piano-composer-Metering] show template
//  - N(Lo8/M;Lid/d;)Lkotlin/Unit;     → [piano-composer-Paywall] show template
//
// Returning early from both stops the template from being applied.
// Article loading is unchanged.

private const val PIANO_HANDLER = "Lo8/i0;"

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

@Suppress("unused")
val suppressPianoPaywallPatch = bytecodePatch(
    name = "Suppress Piano paywall",
    description = "Stops Piano from applying the metering and paywall templates after the article body has loaded.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        PianoMeteringTemplateFingerprint.method.addInstructions(
            0,
            "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0",
        )
        PianoPaywallTemplateFingerprint.method.addInstructions(
            0,
            "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0",
        )
    }
}
