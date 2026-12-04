package semicoloncolonel.mobilestream.patches.alexa.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.alexa.shared.Constants

// Alexa 2.2.736566.0 uses Bugsnag for crash reporting.
// Early-return the integration entry points so reports are not sent.

internal object BugsnagIntegrationFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/alexa/crashreporting/BugsnagIntegration;",
    returnType = "V",
    custom = { method, _ ->
        method.name.contains("init", ignoreCase = true) ||
            method.name.contains("start", ignoreCase = true) ||
            method.name.contains("enable", ignoreCase = true)
    }
)

@Suppress("unused")
val disableBugsnagPatch = bytecodePatch(
    name = "Disable Bugsnag",
    description = "Prevents Bugsnag crash reports from being sent.",
    default = false,
) {
    category("Misc")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        BugsnagIntegrationFingerprint.matchAll().forEach { match ->
            match.method.addInstructions(0, "return-void")
        }
    }
}
