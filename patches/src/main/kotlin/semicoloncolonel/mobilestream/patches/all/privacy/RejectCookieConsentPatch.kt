package semicoloncolonel.mobilestream.patches.all.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.all.shared.applySdkHooks
import semicoloncolonel.mobilestream.patches.shared.privacy.rejectOneTrustConsent
import semicoloncolonel.mobilestream.patches.shared.privacy.rejectSourcepointConsent

// Universal: answers whichever consent SDK the app bundles with "Reject all"
// (see shared/privacy/RejectOneTrustConsent.kt and
// RejectSourcepointConsent.kt). An app with neither is left unchanged.
@Suppress("unused")
val rejectCookieConsentPatch = bytecodePatch(
    name = "Reject cookie consent",
    description = "Answers the cookie and privacy banner with \"Reject all\" before it is shown, in apps that " +
        "use OneTrust or Sourcepoint. Choices made later in the app's privacy settings are kept. " +
        "Apps without them are left unchanged.",
    default = false,
) {
    category("Privacy")
    extendWith("extensions/extension.mpe")

    execute {
        applySdkHooks(
            "Reject cookie consent",
            mapOf(
                "OneTrust" to { rejectOneTrustConsent() },
                "Sourcepoint" to { rejectSourcepointConsent() },
            ),
        )
    }
}
