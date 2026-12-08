package semicoloncolonel.mobilestream.patches.all.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.disableAirshipInAppMessages

private const val AIRSHIP = "Lcom/urbanairship/UAirship;"

// Universal: any app that bundles Airship. The in-app module gets nothing to
// show (see AirshipInAppMessages.kt for the three Airship generations it
// handles). Push notifications use another part of Airship and still arrive.
@Suppress("unused")
val hideAirshipInAppMessagesPatch = bytecodePatch(
    name = "Hide Airship in-app messages",
    description = "Hides the marketing pop-ups that apps show through Airship, in any app that uses Airship. " +
        "Push notifications still arrive.",
    default = false,
) {
    category("Interface")

    execute {
        if (classDefByOrNull(AIRSHIP) == null) {
            throw PatchException("This app does not bundle Airship ($AIRSHIP).")
        }
        try {
            disableAirshipInAppMessages()
        } catch (e: PatchException) {
            throw PatchException(
                "Airship's in-app messages were not found. The app may use Airship only for push, " +
                    "or this Airship version is not supported.",
            )
        }
    }
}
