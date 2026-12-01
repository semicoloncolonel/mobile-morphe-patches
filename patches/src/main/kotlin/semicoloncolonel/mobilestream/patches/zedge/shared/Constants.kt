package semicoloncolonel.mobilestream.patches.zedge.shared

import app.morphe.patcher.patch.PackageName

internal object Constants {
    val COMPATIBILITY: PackageName.() -> Unit = {
        "net.zedge.android"(
            "9.46.1"
        )
    }
}