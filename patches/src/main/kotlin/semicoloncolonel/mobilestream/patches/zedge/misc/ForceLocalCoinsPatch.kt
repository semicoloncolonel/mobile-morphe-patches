package semicoloncolonel.mobilestream.patches.zedge.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

// Experimental. Forces the local coin/credit balance checks to return a high
// number so premium items appear usable without watching ads.
//
// Matches methods named getCoins, getZedgeCredits, or that return the wallet
// balance. Server-side credit issuance and offerwall rewards are untouched.
// The Pairip restore is still locked to 9.46.1; this patch does not depend on it.

private val GetCoinsFingerprint = Fingerprint(
    name = "getCoins",
    returnType = "I",
)

private val GetZedgeCreditsFingerprint = Fingerprint(
    name = "getZedgeCredits",
    returnType = "I",
)

private val GetCoinsSumFingerprint = Fingerprint(
    name = "getCoinsSum",
    returnType = "I",
)

@Suppress("unused")
val forceLocalCoinsPatch = bytecodePatch(
    default = false,
    name = "Force local coins",
    description = "Experimental. Forces the local coin balance to a high number " +
        "so premium items can be used without ads. Server-side checks remain.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val high = "const v0, 0x75bcd15\nreturn v0" // 123456789

        GetCoinsFingerprint.methodOrNull?.addInstructions(0, high)
        GetZedgeCreditsFingerprint.methodOrNull?.addInstructions(0, high)
        GetCoinsSumFingerprint.methodOrNull?.addInstructions(0, high)
    }
}
