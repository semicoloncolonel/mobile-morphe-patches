package semicoloncolonel.mobilestream.patches.zedge.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.fingerprint.MethodFingerprint
import app.morphe.patcher.util.returnEarly
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

private val DisableAdsToggleFingerprint = MethodFingerprint(
    definingClass = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;",
    name = "getDisableAdsToggleEnabled",
    returnType = "Z"
)

private val DisableAdsTogglePersistentFingerprint = MethodFingerprint(
    definingClass = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;",
    name = "getDisableAdsTogglePersistentEnabled",
    returnType = "Z"
)

@Suppress("unused")
val unlockZedgePlusPatch = bytecodePatch(
    name = "Unlock Zedge Plus",
    description = "Forces the local ad-free / Zedge Plus entitlement on-device.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        DisableAdsToggleFingerprint.method.returnEarly(true)
        DisableAdsTogglePersistentFingerprint.method.returnEarly(true)
    }
}