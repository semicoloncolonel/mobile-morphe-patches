package semicoloncolonel.mobilestream.patches.betamaniac.shared

import app.morphe.patcher.util.Compatibility
import app.morphe.patcher.util.ApkFileType
import app.morphe.patcher.util.AppTarget

val COMPATIBILITY = Compatibility(
    name = "Beta Maniac",
    packageName = "it.mirko.beta",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xFF5722,
    targets = listOf(AppTarget(version = "0.17.0", versionCode = 161))
)
