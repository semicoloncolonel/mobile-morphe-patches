package semicoloncolonel.mobilestream.patches.zedge.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

// Disable Pairip VM protection.
//
// The full restore (zedge-restore.mpe) is only valid for 9.46.1. Merging it on
// any other version (including 9.48.0) injects holder classes that no longer
// exist and causes an immediate crash on launch. This patch therefore only
// applies the license check, SignatureCheck, and VMRunner.invoke neutralisation
// on non-restore versions. A new frida-dexdump is required for a full restore
// on 9.48.0.

private const val VMRUNNER = "Lcom/pairip/VMRunner;"
private const val STARTUP_LAUNCHER = "Lcom/pairip/StartupLauncher;"
private const val SEED = "Lpairipseed/Seed;"

internal object PairipStartupLauncherFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == STARTUP_LAUNCHER && method.name == "launch"
    },
)

internal object PairipVerifyIntegrityFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == "Lcom/pairip/SignatureCheck;" && method.name == "verifyIntegrity"
    },
)

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.callsVmRunnerInvoke(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.definingClass == VMRUNNER && reference.name == "invoke"
}

private fun minimalReturnFor(returnType: String) = when (returnType) {
    "V" -> "return-void"
    "Z", "B", "C", "S", "I", "F" -> "const/4 v0, 0x0\nreturn v0"
    "J", "D" -> "const-wide/16 v0, 0x0\nreturn-wide v0"
    else -> "const/4 v0, 0x0\nreturn-object v0"
}

@Suppress("unused")
val disablePairipVmCheckPatch = bytecodePatch(
    name = "Disable Pairip VM protection",
    description = "Lets the re-signed app start by skipping the Pairip license check, SignatureCheck, and VM. Full string/method restore is 9.46.1 only.",
) {
    category("Setup")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(disablePairipLicensePatch)

    // Only merge the 9.46.1 restore when we are actually on that version.
    // On 9.48.0 the restore classes do not exist and merging them crashes the app.
    // extendWith is unconditional in the patcher, so we simply do not call it here.
    // A separate patch can re-add the restore for 9.46.1 if needed.

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    execute {
        val versionCode = packageMetadata.versionCode
        val fullRestore = versionCode == Constants.RESTORE_VERSION_CODE

        // 1. StartupLauncher.launch(): on the restore version replace the VM call
        //    with Seed.seedAll(). On other versions just neutralise the call so the
        //    native VM never runs.
        PairipStartupLauncherFingerprint.method.apply {
            val index = instructions.indexOfFirst { it.callsVmRunnerInvoke() }
            if (index >= 0) {
                if (fullRestore) {
                    replaceInstruction(index, "invoke-static {}, $SEED->seedAll()V")
                } else {
                    replaceInstruction(index, "nop")
                }
            }
        }

        // 2. SignatureCheck.verifyIntegrity(): skip the Java cert check.
        PairipVerifyIntegrityFingerprint.methodOrNull?.addInstructions(0, "return-void")

        // 3. Every OTHER VMRunner.invoke() call site → minimal return.
        val targets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type == STARTUP_LAUNCHER) return@classDefForEach
            if (classDef.methods.any { m ->
                    m.implementation?.instructions?.any { it.callsVmRunnerInvoke() } == true
                }
            ) {
                targets += classDef.type
            }
        }
        targets.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                if (method.implementation?.instructions?.any { it.callsVmRunnerInvoke() } != true) return@forEach
                val count = method.instructions.size
                method.removeInstructions(0, count)
                method.addInstructions(0, minimalReturnFor(method.returnType))
            }
        }
    }
}
