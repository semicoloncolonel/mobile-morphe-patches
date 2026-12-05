package semicoloncolonel.mobilestream.patches.nytcooking.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.nytcooking.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Experimental. Cooking shares the NYT platform entitlement object. Local
// recipe access reads isEntitledForCooking on NYTEntitlement /
// NYTEntitlementDetail. Rewriting the getter to return true makes the local
// lock state pass.
//
// Recipe content is fetched separately. The server may still withhold the
// full body. Marked experimental until confirmed on a device.
// ─────────────────────────────────────────────────────────────────────────────

internal object IsEntitledForCookingFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/android/subauth/core/auth/network/response/NYTEntitlementDetail;",
    name = "isEntitledForCooking",
    returnType = "Z",
    parameters = emptyList(),
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces the local isEntitledForCooking check " +
        "to return true. Recipe content may still be withheld by the server.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        IsEntitledForCookingFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
