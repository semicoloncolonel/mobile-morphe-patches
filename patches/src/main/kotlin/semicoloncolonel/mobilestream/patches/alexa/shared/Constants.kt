package semicoloncolonel.mobilestream.patches.alexa.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Amazon Alexa",
        packageName = "com.amazon.dee.app",
        description = "Amazon Alexa companion app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0094D8,
        targets = listOf(
            AppTarget("2.2.736566.0", versionCode = 967256605),
        )
    )
}
