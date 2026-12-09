package semicoloncolonel.mobilestream.patches.cnbc.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.cnbc.shared.Constants

// Experimental. Forces the local CNBC Plus / pro checks to return true.
// Server-side article body or live stream entitlement may still be withheld.
//
// Matches methods named isProUser or hasPlusAccess that return boolean.
// No version targets.

private val IsProUserFingerprint = Fingerprint(
    name = "isProUser",
    returnType = "Z",
)

private val HasPlusAccessFingerprint = Fingerprint(
    name = "hasPlusAccess",
    returnType = "Z",
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces the local isProUser and hasPlusAccess " +
        "checks to return true. Server-side content may still be withheld.",
) {
    category("Interface")
    compatibleWith(Constants.UNLOCK_COMPATIBILITY)

    execute {
        IsProUserFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        HasPlusAccessFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
