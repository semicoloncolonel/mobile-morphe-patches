package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.prependGate

// Rejects Sourcepoint consent in any app that bundles Sourcepoint's Android
// SDK (com.sourcepoint.cmplibrary), as Reject OneTrust consent does for
// OneTrust. The SDK's classes keep their names because it is a library.
//
// The SDK queues the consent messages due for the user and draws them one at
// a time. The hook goes where it takes the next one from the queue, so each
// queued message is answered with the SDK's public rejectAll(campaign) and
// none is drawn. The privacy manager the user opens from the app's settings
// is loaded another way and still opens.
//
//   - SpConsentLibMobileCore.renderNextMessageIfAny() (7.x on mobile-core;
//     Bumble 5.495.0)
//   - SpConsentLibImpl.moveToNextCampaign(Queue, ...) (older 7.x; Bumble For
//     Friends 5.439.0)
//
// Untested on a device: Sourcepoint only sends a message to users in a
// region its campaigns cover (GDPR in the EU and UK, US state laws in the
// US). Bumble also has its own consent screen, which is not touched.

private const val MOBILE_CORE = "Lcom/sourcepoint/cmplibrary/SpConsentLibMobileCore;"
private const val LEGACY = "Lcom/sourcepoint/cmplibrary/SpConsentLibImpl;"
private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/shared/privacy/SourcepointConsent;"

/** Hooks Sourcepoint in the app, or throws when the app does not bundle it. */
internal fun BytecodePatchContext.rejectSourcepointConsent() {
    var hooks = 0

    mutableClassDefByOrNull(MOBILE_CORE)?.methods?.firstOrNull {
        it.name == "renderNextMessageIfAny" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }?.let { method ->
        method.prependGate(
            """
                invoke-static { p0 }, $EXTENSION->rejectQueuedMessages(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :msp_orig
                return-void
            """,
        )
        hooks++
    }

    mutableClassDefByOrNull(LEGACY)?.methods?.firstOrNull {
        it.name == "moveToNextCampaign" && it.returnType == "V" &&
            it.parameterTypes.firstOrNull()?.toString() == "Ljava/util/Queue;"
    }?.let { method ->
        method.prependGate(
            """
                invoke-static { p0, p1 }, $EXTENSION->rejectQueuedCampaigns(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :msp_orig
                return-void
            """,
        )
        hooks++
    }

    if (hooks == 0) {
        throw PatchException("This app does not bundle a known Sourcepoint SDK ($MOBILE_CORE or $LEGACY).")
    }
}

@Suppress("unused")
val rejectSourcepointConsentPatch = bytecodePatch(
    name = "Reject Sourcepoint consent",
    description = "Answers the Sourcepoint cookie and privacy message with \"Reject all\" before it is shown, in " +
        "any app that uses Sourcepoint. Choices made later in the app's privacy settings are kept.",
    default = false,
) {
    category("Privacy")
    extendWith("extensions/extension.mpe")

    execute { rejectSourcepointConsent() }
}
