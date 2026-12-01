package semicoloncolonel.mobilestream.patches.zedge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Zedge Wallpapers & Ringtones",
        packageName = "net.zedge.android",
        description = "The Zedge wallpapers and ringtones app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1BC0A4,
        targets = listOf(
            AppTarget("9.46.1", versionCode = 94600100),
        ),
    )
}
