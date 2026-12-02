package semicoloncolonel.mobilestream.patches.bumble.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Bumble",
        packageName = "com.bumble.app",
        description = "The Bumble dating app for phones. Warning: the patched app is re-signed, " +
            "which Bumble's security checks can detect and which may get your account permanently " +
            "banned. These checks run on Bumble's servers and have not been tested, so the risk is " +
            "real and cannot be ruled out. Do not use an account you would mind losing.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC629,
        targets = listOf(
            AppTarget("5.495.0", versionCode = 4158),
        )
    )
}
