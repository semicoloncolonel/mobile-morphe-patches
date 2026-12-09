package semicoloncolonel.mobilestream.patches.zedge.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

// Forces the local Zedge+ / ad-free state on-device.
//
// The original patch only forced two feature-flag getters. Upsells still
// appeared because the core subscription state (SubscriptionStateCode) and
// other hasActive* checks were left alone. This version also forces those.
//
// Server-side premium item checks and credit balances are untouched.

private val DisableAdsToggleFingerprint = Fingerprint(
    definingClass = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;",
    name = "getDisableAdsToggleEnabled",
    returnType = "Z",
)

private val DisableAdsTogglePersistentFingerprint = Fingerprint(
    definingClass = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;",
    name = "getDisableAdsTogglePersistentEnabled",
    returnType = "Z",
)

private val SubscriptionStateCodeFingerprint = Fingerprint(
    name = "getSubscriptionStateCode",
    returnType = "Lnet/zedge/subscriptions/SubscriptionStateCode;",
)

private val HasActiveSubscriptionFingerprint = Fingerprint(
    name = "hasActiveSubscription",
    returnType = "Z",
)

@Suppress("unused")
val forceLocalEntitlementPatch = bytecodePatch(
    default = false,
    name = "Force local entitlement",
    description = "Forces the local Zedge Plus / ad-free state on-device. " +
        "Also forces SubscriptionStateCode to ACTIVE. Server-side checks remain.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        DisableAdsToggleFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        DisableAdsTogglePersistentFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        // Force ACTIVE subscription state if the method exists.
        SubscriptionStateCodeFingerprint.methodOrNull?.addInstructions(
            0,
            """
                sget-object v0, Lnet/zedge/subscriptions/SubscriptionStateCode;->ACTIVE:Lnet/zedge/subscriptions/SubscriptionStateCode;
                return-object v0
            """,
        )

        HasActiveSubscriptionFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
