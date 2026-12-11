package semicoloncolonel.mobilestream.patches.all.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.all.shared.applySdkHooks
import semicoloncolonel.mobilestream.patches.shared.misc.blockPlayReviewSheet
import semicoloncolonel.mobilestream.patches.shared.misc.countBlockedPlayReviewCalls

// Universal version of the per-app "Hide rating prompt": every call to Google
// Play's ReviewManager.launchReviewFlow gets a task that has already finished,
// as when Play decides not to show the sheet (see HideRatingPromptPatch.kt).
// An app with no such call, including one that renames Play's review classes,
// is left unchanged. Calls an app-specific rating patch already replaced are
// left as they are.
@Suppress("unused")
val hidePlayRatingPromptPatch = bytecodePatch(
    name = "Hide Google Play rating prompt",
    description = "Stops Google Play's rate-this-app sheet in any app that asks for a rating through Google Play. " +
        "Apps that do not are left unchanged.",
    default = false,
) {
    category("Interface")
    extendWith("extensions/extension.mpe")

    execute {
        applySdkHooks(
            "Hide Google Play rating prompt",
            mapOf("Google Play review" to { blockPlayReviewSheet() > 0 || countBlockedPlayReviewCalls() > 0 }),
        )
    }
}
