package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

// ─────────────────────────────────────────────────────────────────────────────
// AppsFlyer kill, on top of the host blocklist.
//
// The shared TrackerBlocker already blocks appsflyer.com / appsflyersdk.com at
// the network layer, so AppsFlyer cannot upload. This also stops it starting, so
// it never begins its session / collection loop on device.
//
// AppsFlyerLib is an abstract class; the concrete singleton is an obfuscated
// subclass (e.g. com.appsflyer.internal.AFa1uSDK / AFb1vSDK) whose name changes
// per build, so it is matched by superclass. Every start overload returns
// early: start(Context), start(Context, String), and start(Context, String,
// AppsFlyerRequestListener). Bumble and Bumble For Friends call only
// start(Context) today; covering all three keeps a later build that switches
// overloads from slipping through. init(...) is left intact because callers
// chain on its returned instance. A missing AppsFlyer is a no-op, so this never
// fails a build.
// ─────────────────────────────────────────────────────────────────────────────

private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"

internal object AppsFlyerStartFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.superclass == APPSFLYER_LIB &&
            method.name == "start" &&
            method.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;"
    }
)

internal fun BytecodePatchContext.killAppsFlyer() {
    if (AppsFlyerStartFingerprint.methodOrNull == null) return
    AppsFlyerStartFingerprint.classDef.methods
        .filter { it.name == "start" && it.returnType == "V" && it.implementation != null }
        .forEach { it.addInstructions(0, "return-void") }
}
