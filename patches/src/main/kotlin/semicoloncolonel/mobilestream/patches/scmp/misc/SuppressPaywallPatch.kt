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
// Three methods apply the template:
//  - o8/i0.J  → [piano-composer-Metering] show template
//  - o8/i0.N  → [piano-composer-Paywall] show template
//  - SCMPApplication.u2 → [piano-composer] show template to UI
//
// Returning early from all three stops the template from being applied.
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
    description = "Stops Piano from applying the metering and paywall templates after the article body has loaded.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        listOf(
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
