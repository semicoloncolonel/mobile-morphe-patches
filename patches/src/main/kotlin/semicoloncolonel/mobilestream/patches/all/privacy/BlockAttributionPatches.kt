package semicoloncolonel.mobilestream.patches.all.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.shared.privacy.AppsFlyerStartFingerprint
import semicoloncolonel.mobilestream.patches.shared.privacy.killAppsFlyer

// Universal patches that stop install-attribution SDKs from starting, in any
// app that bundles them. These SDKs report installs, sessions, and in-app
// events to ad networks. Stopping them does not affect sign-in or playback.
// Branch is left out on purpose: apps use it to open shared links.

private const val ADJUST = "Lcom/adjust/sdk/Adjust;"
private val ADJUST_METHODS = setOf(
    "onCreate", "initSdk", "onResume", "onPause", "trackEvent", "trackAdRevenue",
    "trackPlayStoreSubscription", "trackThirdPartySharing", "trackMeasurementConsent",
)

private const val KOCHAVA = "Lcom/kochava/tracker/Tracker;"
private const val KOCHAVA_MEASUREMENT = "Lcom/kochava/measurement/base/Measurement;"
private const val KOCHAVA_LEGACY = "Lcom/kochava/base/Tracker;"

/** Returns early from each void method of [type] that [match] picks. The number changed. */
private fun BytecodePatchContext.returnEarly(type: String, match: (name: String, params: List<String>, static: Boolean) -> Boolean): Int {
    val classDef = mutableClassDefByOrNull(type) ?: return 0
    var changed = 0
    classDef.methods.forEach { method ->
        if (method.returnType != "V" || method.implementation == null) return@forEach
        val static = AccessFlags.STATIC.isSet(method.accessFlags)
        if (!match(method.name, method.parameterTypes.map { it.toString() }, static)) return@forEach
        method.addInstructions(0, "return-void")
        changed++
    }
    return changed
}

@Suppress("unused")
val blockAppsFlyerPatch = bytecodePatch(
    name = "Block AppsFlyer",
    description = "Stops the AppsFlyer attribution SDK from starting or sending events, in any app that uses it.",
    default = false,
) {
    category("Privacy")

    execute {
        if (AppsFlyerStartFingerprint.methodOrNull == null) {
            throw PatchException("This app does not bundle AppsFlyer (com.appsflyer.AppsFlyerLib).")
        }
        killAppsFlyer()
    }
}

@Suppress("unused")
val blockAdjustPatch = bytecodePatch(
    name = "Block Adjust",
    description = "Stops the Adjust attribution SDK from starting or sending events, in any app that uses it.",
    default = false,
) {
    category("Privacy")

    execute {
        if (classDefByOrNull(ADJUST) == null) throw PatchException("This app does not bundle Adjust ($ADJUST).")
        // Adjust's entry points are public static methods. Deep-link methods
        // (processDeeplink, appWillOpenUrl) are not in the list, so links work.
        val changed = returnEarly(ADJUST) { name, _, static -> static && name in ADJUST_METHODS }
        if (changed == 0) throw PatchException("Adjust's start methods were not found; this Adjust version is not supported.")
    }
}

@Suppress("unused")
val blockKochavaPatch = bytecodePatch(
    name = "Block Kochava",
    description = "Stops the Kochava attribution SDK from starting, in any app that uses it.",
    default = false,
) {
    category("Privacy")

    execute {
        // Kochava Tracker 4 and later start with Tracker.startWithAppGuid(Context,
        // String), which R8 can rename (MGM+ 243.0 calls it a). Its signature is
        // the only (Context, String) void instance method on Tracker. Kochava's
        // newer Measurement SDK 7 (Paramount+ 17.5.0) starts the same way on
        // Measurement. Older SDKs start with the static Tracker.configure.
        val start: (String, List<String>, Boolean) -> Boolean = { _, params, static ->
            !static && params == listOf("Landroid/content/Context;", "Ljava/lang/String;")
        }
        val changed = returnEarly(KOCHAVA, start) + returnEarly(KOCHAVA_MEASUREMENT, start) +
            returnEarly(KOCHAVA_LEGACY) { name, _, static -> static && name == "configure" }
        if (changed == 0) {
            if (listOf(KOCHAVA, KOCHAVA_MEASUREMENT, KOCHAVA_LEGACY).all { classDefByOrNull(it) == null }) {
                throw PatchException("This app does not bundle Kochava ($KOCHAVA).")
            }
            throw PatchException("Kochava's start method was not found; this Kochava version is not supported.")
        }
    }
}
