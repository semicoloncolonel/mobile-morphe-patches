package semicoloncolonel.mobilestream.patches.theathletic.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.theathletic.shared.Constants

// Experimental. Forces local content-access flags so a body that is already
// on-device is not hidden behind a paywall overlay.
//
// ContentAccessResponse carries hitPaywall. BillingConfigState carries
// isSubscribed. Forcing these may reveal cached content. Server-side
// withholding of the body still cannot be bypassed.
// Only concrete methods are forced.

private val HitPaywallFingerprint = Fingerprint(
    name = "hitPaywall",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsSubscribedFingerprint = Fingerprint(
    name = "isSubscribed",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val GetAllowContentAccessFingerprint = Fingerprint(
    name = "getAllowContentAccess",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces local hitPaywall false and isSubscribed " +
        "true so cached content is not hidden. Server-side withholding still applies.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        HitPaywallFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        IsSubscribedFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        GetAllowContentAccessFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
