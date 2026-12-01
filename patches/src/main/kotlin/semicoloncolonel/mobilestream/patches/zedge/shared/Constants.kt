package semicoloncolonel.mobilestream.patches.zedge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Zedge (net.zedge.android), a wallpapers, ringtones, and notification-sound app.
object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Zedge",
        packageName = "net.zedge.android",
        description = "The Zedge wallpapers and ringtones app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00C2A8,
        targets = listOf(
            AppTarget(version = "9.46.1", isExperimental = true),
        ),
    )
}
