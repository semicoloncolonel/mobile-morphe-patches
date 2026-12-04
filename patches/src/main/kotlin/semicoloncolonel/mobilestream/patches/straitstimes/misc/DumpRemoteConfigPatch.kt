package semicoloncolonel.mobilestream.patches.straitstimes.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.straitstimes.shared.Constants

// DIAGNOSTIC prototype, not for release. The Straits Times is a Flutter app; every Remote
// Config value the Dart side reads crosses the Pigeon bridge through
// FirebaseRemoteConfigPlugin.parseParameters(Map), whose argument is a
// Map<String, FirebaseRemoteConfigValue>. A call to the extension is injected at the start
// of that method so each key, value, and source is written to logcat under "STRCDUMP".
//
// The purpose is to answer two questions on-device:
//   1. Does a re-signed build still fetch live Remote Config? Every entry's source is
//      "remote" if the live fetch succeeded, or "default" if the app fell back to the
//      bundled assets/flutter_assets/assets/remote-config/prod/remote_config_defaults.xml.
//   2. Which key, if any, gates the "Subscribe" banner at the top of articles.
//
// The hook only reads the map; it changes nothing.

private const val FIREBASE_REMOTE_CONFIG_PLUGIN =
    "Lio/flutter/plugins/firebase/firebaseremoteconfig/FirebaseRemoteConfigPlugin;"
private const val PARSE_PARAMETERS = "parseParameters"
private const val REMOTE_CONFIG_GATE =
    "Lsemicoloncolonel/mobilestream/extension/straitstimes/RemoteConfigGate;"

@Suppress("unused")
val dumpRemoteConfigPatch = bytecodePatch(
    name = "Dump Remote Config (diagnostic)",
    description = "Logs every Remote Config key, value, and source to logcat under \"STRCDUMP\". Diagnostic only.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val hooked = forEachMatchingMethod(
            { classDef -> classDef.type == FIREBASE_REMOTE_CONFIG_PLUGIN },
            { method ->
                method.name == PARSE_PARAMETERS &&
                    method.returnType == "Ljava/util/Map;" &&
                    method.parameterTypes.map { it.toString() } == listOf("Ljava/util/Map;")
            },
        ) { method ->
            // parseParameters is a private instance method, so p0 is "this" and p1 is the
            // incoming Map<String, FirebaseRemoteConfigValue>.
            method.addInstructions(
                0,
                "invoke-static { p1 }, $REMOTE_CONFIG_GATE->process(Ljava/util/Map;)V",
            )
        }

        if (hooked == 0) {
            throw PatchException(
                "The Straits Times: FirebaseRemoteConfigPlugin.parseParameters not found",
            )
        }
    }
}
