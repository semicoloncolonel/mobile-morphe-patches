package semicoloncolonel.mobilestream.patches.all.shared

import java.util.logging.Logger

private val logger = Logger.getLogger("MobileStreamPatches")

/**
 * Runs each SDK's hook in [hooks], keyed by the SDK's name, and logs which
 * SDKs the app bundles. A hook returns false when its SDK is absent. An app
 * with none of them is left unchanged, so selecting the patch for the wrong
 * app never stops the patch run.
 */
internal fun applySdkHooks(patch: String, hooks: Map<String, () -> Boolean>) {
    val applied = hooks.filter { (_, hook) -> hook() }.keys
    if (applied.isEmpty()) {
        logger.info("$patch: this app has none of ${hooks.keys.joinToString()}, so nothing was changed.")
    } else {
        logger.info("$patch: applied to ${applied.joinToString()}.")
    }
}
