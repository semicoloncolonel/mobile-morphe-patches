package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

// ─────────────────────────────────────────────────────────────────────────────
// AppsFlyer kill — belt-and-suspenders on top of the host blocklist.
//
// The shared TrackerBlocker already blocks appsflyer.com / appsflyersdk.com at
// the network layer, so AppsFlyer cannot upload. This also stops it STARTING, so
// it never begins its session / collection loop on device.
//
// AppsFlyerLib is an abstract class; the concrete singleton is an obfuscated
// subclass (e.g. com.appsflyer.internal.AFa1t/AFa1uSDK) whose name changes per
// build. Matching by superclass == Lcom/appsflyer/AppsFlyerLib; locates that
// subclass regardless of its obfuscated name. We neutralize only start() and
// start(listener) -> return-void; init(...) is left intact because callers chain
// on its returned instance. methodOrNull makes this a no-op if AppsFlyer is
// absent or refactored, so it never fails a build.
// ─────────────────────────────────────────────────────────────────────────────

private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"

internal object AppsFlyerStartFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.superclass == APPSFLYER_LIB &&
            method.name == "start" &&
            method.parameterTypes.size == 0
    }
)

internal object AppsFlyerStartWithListenerFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.superclass == APPSFLYER_LIB &&
            method.name == "start" &&
            method.parameterTypes.size == 1
    }
)

internal fun BytecodePatchContext.killAppsFlyer() {
    AppsFlyerStartFingerprint.methodOrNull?.addInstructions(0, "return-void")
    AppsFlyerStartWithListenerFingerprint.methodOrNull?.addInstructions(0, "return-void")
}
