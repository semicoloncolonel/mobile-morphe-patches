package semicoloncolonel.mobilestream.patches.zedge.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

private object DisableAdsToggleFingerprint : Fingerprint(
    definingClass = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;",
    name = "getDisableAdsToggleEnabled",
    returnType = "Z",
)

private object DisableAdsTogglePersistentFingerprint : Fingerprint(
    definingClass = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;",
    name = "getDisableAdsTogglePersistentEnabled",
    returnType = "Z",
)

@Suppress("unused")
val unlockZedgePlusPatch = bytecodePatch(
    name = "Unlock Zedge Plus",
    description = "Forces the local ad-free / Zedge Plus entitlement on-device.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        DisableAdsToggleFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")
        DisableAdsTogglePersistentFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")
    }
}
