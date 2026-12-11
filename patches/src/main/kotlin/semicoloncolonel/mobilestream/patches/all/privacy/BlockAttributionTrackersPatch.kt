package semicoloncolonel.mobilestream.patches.all.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.all.shared.applySdkHooks
import semicoloncolonel.mobilestream.patches.shared.privacy.blockAdjust
import semicoloncolonel.mobilestream.patches.shared.privacy.blockAppsFlyer
import semicoloncolonel.mobilestream.patches.shared.privacy.blockKochava

// Universal: stops whichever install-attribution SDKs the app bundles (see
// shared/privacy/AttributionSdks.kt). An app with none is left unchanged.
@Suppress("unused")
val blockAttributionTrackersPatch = bytecodePatch(
    name = "Block attribution trackers",
    description = "Stops the SDKs that tell ad networks which ad led to an install (AppsFlyer, Adjust, and " +
        "Kochava). Apps without them are left unchanged.",
    default = false,
) {
    category("Privacy")

    execute {
        applySdkHooks(
            "Block attribution trackers",
            mapOf(
                "AppsFlyer" to { blockAppsFlyer() },
                "Adjust" to { blockAdjust() },
                "Kochava" to { blockKochava() },
            ),
        )
    }
}
