/*
 * "Spoof signature" — a universal patch (applies to any app).
 *
 * Adapted from Morphe's Reddit "Spoof signature" patch (GPL-3.0):
 * https://github.com/MorpheApp/morphe-patches
 * which adapts ApkSignatureKillerEx by L-JINBIN (Apache-2.0,
 * https://github.com/L-JINBIN/ApkSignatureKillerEx), itself from MT Manager's
 * bin.mt.signature.KillerApplication. ALL CREDIT FOR THE DESIGN GOES TO THEM.
 *
 * Morphe's own universal `all/misc/signature` patch keeps the capture-and-hook
 * logic in its closed morphe-patches-library, so this is an independent
 * implementation of the same idea: capture the input APK's original signing
 * certificate at build time and make the app report it to its own signature
 * checks. See SpoofSignature in the extension for the runtime side.
 *
 * Scope: this only answers the app's queries about its OWN signature, so a self
 * tamper/integrity check that expects the stock certificate passes. It does NOT
 * change the app's identity to Google, FCM, or any server (those still see the
 * re-signed certificate, or the original one through "GmsCore support"), so it
 * does not by itself restore push notifications on a de-Googled phone.
 */

package semicoloncolonel.mobilestream.patches.all.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.privacy.smaliEscaped
import java.util.Base64

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/shared/misc/SpoofSignature;"
private const val EXTENSION_DOTTED = "semicoloncolonel.mobilestream.extension.shared.misc.SpoofSignature"
private const val APPLICATION = "Landroid/app/Application;"

// The app's own Application class, read from the manifest by the setup patch
// below and consumed by the main patch. Null when the app declares no custom
// Application class (the extension is set as the Application instead).
private var applicationClass: String? = null

// Sets up how the extension's static block reaches app start: either by naming
// the extension as the app's Application class (when there is none), or by
// recording the existing one so the main patch can slot the extension into its
// superclass chain.
private val spoofSignatureSetupPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val declared = application.getAttribute("android:name")
            if (declared.isNullOrBlank()) {
                application.setAttribute("android:name", EXTENSION_DOTTED)
                applicationClass = null
            } else {
                // A leading dot is shorthand for the app's package.
                val fqn = if (declared.startsWith(".")) packageMetadata.packageName + declared else declared
                applicationClass = "L" + fqn.replace('.', '/') + ";"
            }
        }
    }
}

@Suppress("unused")
val spoofSignaturePatch = bytecodePatch(
    name = "Spoof signature",
    description = "Reports the app's original signing certificate to its own signature checks, so a self " +
        "tamper check that expects the stock certificate still passes. It does not change the app's identity " +
        "to Google or any server, so on its own it does not restore push on a de-Googled phone.",
    default = false,
) {
    category("Setup")

    dependsOn(spoofSignatureSetupPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // The original signing certificate, captured from the input APK before
        // it is re-signed, and the app's package name.
        val certificate = packageMetadata.signingCertificates.values
            .firstOrNull { it.isNotEmpty() }
            ?.first()
            ?: throw PatchException("The input APK has no signing certificate to spoof.")
        val certificateBase64 = Base64.getEncoder().encodeToString(certificate.encoded)
        val packageName = packageMetadata.packageName

        // Bake the captured values into the extension's stub methods.
        forEachMatchingMethod(
            { it.type == EXTENSION },
            { it.name == "targetPackageName" },
        ) { it.addInstructions(0, "const-string v0, \"${packageName.smaliEscaped()}\"\nreturn-object v0") }
        forEachMatchingMethod(
            { it.type == EXTENSION },
            { it.name == "certificateBase64" },
        ) { it.addInstructions(0, "const-string v0, \"${certificateBase64.smaliEscaped()}\"\nreturn-object v0") }

        // Slot the extension into the app's Application class so its static
        // block runs at app start. The extension extends android.app.Application;
        // keep the app's original superclass chain by pointing the extension at
        // it (preserving, for example, MultiDexApplication). One app is patched
        // per run, so setting the shared extension's superclass here is safe.
        val appClass = applicationClass ?: return@execute
        val mutableApp = mutableClassDefByOrNull(appClass)
            ?: throw PatchException(
                "The app's Application class ($appClass) is not in this input, so the signature spoof " +
                    "cannot be installed. Patch the full bundle or the installed app rather than a base.apk.",
            )
        val originalSuperclass = mutableApp.superclass
        if (originalSuperclass != null && originalSuperclass != EXTENSION) {
            if (originalSuperclass != APPLICATION) {
                mutableClassDefBy(EXTENSION).setSuperClass(originalSuperclass)
            }
            mutableApp.setSuperClass(EXTENSION)
        }
    }
}
