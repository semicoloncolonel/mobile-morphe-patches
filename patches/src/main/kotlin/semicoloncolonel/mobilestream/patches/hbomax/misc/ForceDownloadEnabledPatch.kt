package semicoloncolonel.mobilestream.patches.hbomax.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.hbomax.shared.Constants

// Forces the local isDownloadable / videoDownloadEnabled checks to return true
// so the download button is not hidden by a client-side entitlement gate.
// The actual file transfer may still be refused by the server.
// Only concrete methods are forced.

private val IsDownloadableFingerprint = Fingerprint(
    name = "isDownloadable",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val VideoDownloadEnabledFingerprint = Fingerprint(
    name = "videoDownloadEnabled",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val forceDownloadEnabledPatch = bytecodePatch(
    default = false,
    name = "Force download button",
    description = "Forces the local download entitlement check to return true so the download button is not hidden.",
) {
    category("Playback")
    compatibleWith(Constants.STREAM_PHONE_COMPATIBILITY)

    execute {
        IsDownloadableFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        VideoDownloadEnabledFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
