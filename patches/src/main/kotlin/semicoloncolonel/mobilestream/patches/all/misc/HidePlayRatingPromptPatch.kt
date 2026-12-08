package semicoloncolonel.mobilestream.patches.all.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.blockPlayReviewSheet
import semicoloncolonel.mobilestream.patches.shared.misc.countBlockedPlayReviewCalls

// Universal version of the per-app "Hide rating prompt": every call to Google
// Play's ReviewManager.launchReviewFlow gets a task that has already finished,
// as when Play decides not to show the sheet (see HideRatingPromptPatch.kt).
// It refuses an app with no such call, which includes apps that rename Play's
// review classes, rather than applying and doing nothing. Calls an app-specific
// rating patch already replaced count, so selecting both does not fail.
@Suppress("unused")
val hidePlayRatingPromptPatch = bytecodePatch(
    name = "Hide Google Play rating prompt",
    description = "Stops Google Play's rate-this-app sheet in any app that asks for a rating through Google Play.",
    default = false,
) {
    category("Interface")
    extendWith("extensions/extension.mpe")

    execute {
        if (blockPlayReviewSheet() == 0 && countBlockedPlayReviewCalls() == 0) {
            throw PatchException("This app does not open Google Play's rating sheet, or renames its classes.")
        }
    }
}
