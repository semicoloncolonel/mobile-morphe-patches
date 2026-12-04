package semicoloncolonel.mobilestream.patches.medscape.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.medscape.shared.Constants

// Medscape 13.5.0. Ads package is readable (not heavily obfuscated).
// AdsUtil.isPersonalizedAdsEnabled and AdInitializationHelper.initAdSDK are the main entry points.

internal object PersonalizedAdsEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/medscape/android/ads/AdsUtil;",
    name = "isPersonalizedAdsEnabled",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Landroid/content/Context;"),
)

internal object InitAdSdkFingerprint : Fingerprint(
    definingClass = "Lcom/medscape/android/ads/AdInitializationHelper;",
    name = "initAdSDK",
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Disables personalized ads and skips ad SDK initialization.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        PersonalizedAdsEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
        InitAdSdkFingerprint.method.addInstructions(0, "return-void")
    }
}
