package semicoloncolonel.mobilestream.patches.foxone.misc

import semicoloncolonel.mobilestream.patches.foxone.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.fixedRotationLockPatch

// Fox One 1.28: the full-screen button sets landscape or portrait, and the
// player fragment's OrientationEventListener then asks for
// SCREEN_ORIENTATION_SENSOR once the phone is turned to match, without
// checking the auto-rotate setting. From then on the player turns with the
// phone even when rotation is locked. The shared patch drops SENSOR requests
// while auto-rotate is off, so the orientation the button set stays in place.

@Suppress("unused")
val respectRotationLockPatch = fixedRotationLockPatch(
    Constants.COMPATIBILITY,
    description = "Keeps the player in the orientation you chose when auto-rotate is off. " +
        "Experimental and not yet confirmed on a device.",
)
