package semicoloncolonel.mobilestream.patches.substack.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.substack.shared.Constants

// Experimental. Forces local subscription / paywall flags so a full body that
// is already cached or downloaded is not hidden behind a local lock.
//
// Posts store both truncatedBodyText and the full bodyHtml/bodyJson. Flags
// such as hasAccess, isPaidPaywalled, and freeUnlockRequired decide which is
// shown. Forcing them may reveal cached full posts.
//
// Server-side withholding of the body still cannot be bypassed. Only concrete
// methods are forced.

private val HasAccessFingerprint = Fingerprint(
    name = "hasAccess",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsPaidPaywalledFingerprint = Fingerprint(
    name = "isPaidPaywalled",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val FreeUnlockRequiredFingerprint = Fingerprint(
    name = "freeUnlockRequired",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsPaidAvailableFingerprint = Fingerprint(
    name = "isPaidAvailable",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces local hasAccess / isPaidPaywalled / " +
        "freeUnlockRequired flags so a cached full body is not hidden. " +
        "Server-side withholding still applies.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        HasAccessFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        IsPaidAvailableFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        // Force paywalled / unlock-required to false.
        IsPaidPaywalledFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        FreeUnlockRequiredFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
