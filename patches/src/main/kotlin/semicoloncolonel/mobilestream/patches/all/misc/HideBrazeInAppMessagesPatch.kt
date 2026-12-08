package semicoloncolonel.mobilestream.patches.all.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.discardBrazeInAppMessages

// Universal: any app that bundles Braze's in-app message UI. See
// shared/misc/BrazeInAppMessages.kt for the hook. Push notifications and
// Content Cards come through other parts of Braze and are not affected.
@Suppress("unused")
val hideBrazeInAppMessagesPatch = bytecodePatch(
    name = "Hide Braze in-app messages",
    description = "Hides the marketing pop-ups that apps show through Braze, in any app that uses Braze. " +
        "Push notifications still arrive.",
    default = false,
) {
    category("Interface")
    extendWith("extensions/extension.mpe")

    execute { discardBrazeInAppMessages() }
}
