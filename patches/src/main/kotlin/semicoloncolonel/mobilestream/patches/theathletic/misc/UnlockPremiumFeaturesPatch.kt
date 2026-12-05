package semicoloncolonel.mobilestream.patches.theathletic.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.theathletic.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Experimental. The Athletic shares the NYT platform entitlement object.
// Local article access reads isEntitledForTheAthletic on NYTEntitlement /
// NYTEntitlementDetail. Rewriting the getter to return true makes the local
// lock state pass.
//
// Article content is fetched separately. The Athletic also has its own
// MeterApi. Forcing the entitlement does not reset the meter, and the server
// may still withhold the full body. Marked experimental until confirmed on
// a device.
// ─────────────────────────────────────────────────────────────────────────────

internal object IsEntitledForTheAthleticFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/android/subauth/core/auth/network/response/NYTEntitlementDetail;",
    name = "isEntitledForTheAthletic",
    returnType = "Z",
    parameters = emptyList(),
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces the local isEntitledForTheAthletic " +
        "check to return true. The meter still counts free articles, and the " +
        "server may still withhold the full body.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        IsEntitledForTheAthleticFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
