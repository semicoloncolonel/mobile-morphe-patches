package semicoloncolonel.mobilestream.patches.athletic.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "The Athletic",
        packageName = "com.theathletic",
        description = "The Athletic sports news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        // No version targets: apply to any build.
    )
}
