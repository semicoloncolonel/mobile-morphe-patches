package semicoloncolonel.mobilestream.patches.primevideo.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.primevideo.shared.Constants

// Forces the local DownloadEligibility.canDownload check to return true so
// the download button is not hidden by a client-side gate. The actual file
// transfer may still be refused by the server. Only concrete methods are forced.

private val CanDownloadFingerprint = Fingerprint(
    name = "canDownload",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val forceDownloadEnabledPatch = bytecodePatch(
    default = false,
    name = "Force download button",
    description = "Forces the local canDownload check to return true so the download button is not hidden.",
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        CanDownloadFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
