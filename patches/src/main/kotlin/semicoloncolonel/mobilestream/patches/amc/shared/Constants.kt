package semicoloncolonel.mobilestream.patches.amc.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    // The generic patches (Block analytics, Disable auto-updates, Hide device
    // identifiers, Hide rating prompt) still apply to 3.10.0.
    val COMPATIBILITY = Compatibility(
        name = "AMC+",
        packageName = "com.amcplus.amcfullepisodes",
        description = "The AMC+ phone app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x081424,
        targets = listOf(AppTarget("1.8.62.1"), devTarget("3.10.0", versionCode = 200000306))
    )

    // Skip ads and Skip launch video target the native com.amcn.microapp build.
    // 3.10.0 is a React Native / DICE-platform rewrite with no native launch
    // video and server-side (SSAI) ads driven by a Hermes JS bundle, so neither
    // patch can apply there. They stay pinned to the last native build.
    val LEGACY_COMPATIBILITY = Compatibility(
        name = "AMC+",
        packageName = "com.amcplus.amcfullepisodes",
        description = "The AMC+ phone app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x081424,
        targets = listOf(AppTarget("1.8.62.1"))
    )
}
