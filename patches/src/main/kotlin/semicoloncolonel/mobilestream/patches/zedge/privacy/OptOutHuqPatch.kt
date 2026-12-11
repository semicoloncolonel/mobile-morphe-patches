package semicoloncolonel.mobilestream.patches.zedge.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import semicoloncolonel.mobilestream.patches.zedge.pairip.disablePairipVmCheckPatch
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Opt out of Huq data collection (Zedge 9.46.1).
//
// Zedge bundles the Huq Industries SDK (io.huq.hsa), which collects device and
// network data for resale. Its remote onboarding config picks one of two
// Terms of Service steps (OnboardingConfig.TosType):
//   • TOS: the plain Terms of Service step. Ads consent resolves to "None",
//     and Huq is never asked for.
//   • HUQ_WITH_EXPLICIT_TOS: the "Allow Data Collection by Huq" screen with
//     Opt-Out and Opt-In buttons.
//
// This patch:
//   1. forces the onboarding step to TOS, so the Huq screen never appears,
//   2. saves every Huq consent answer as false (HUQ_COLLECT_STATISTICAL_DATA),
//      which covers installs that already answered the screen, and
//   3. turns the SDK's start call into its stop call, which also cancels a
//      collection job scheduled by an earlier opt-in.
//
// The Terms of Service agreement stays a step the user completes.
// ─────────────────────────────────────────────────────────────────────────────

private const val TOS_TYPE = "Lnet/zedge/config/onboarding/OnboardingConfig\$TosType;"

// The coroutine that resolves the onboarding TosType: it holds the remote value
// in a TosType field and falls back to TOS when the value is missing.
private val TosTypeResolverFingerprint = Fingerprint(
    name = "invokeSuspend",
    custom = { method, classDef ->
        classDef.fields.any { it.type == TOS_TYPE } &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                    ref.definingClass == TOS_TYPE && ref.name == "TOS"
                } == true
            } == true
    },
)

// Saves the Huq answer to the ads_consent DataStore.
private val SaveHuqConsentFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Z", "L"),
    strings = listOf("Failed to update huq consent"),
)

private val StartHuqFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Huq: Starting anonymous data collection"),
)

private val StopHuqFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Huq: Stopping anonymous data collection"),
)

@Suppress("unused")
val optOutHuqPatch = bytecodePatch(
    name = "Opt out of Huq data collection",
    description = "Skips the Huq data collection screen, answers it with an opt-out, and stops the Huq SDK.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    // The app cannot run without the Pairip bypass.
    dependsOn(disablePairipVmCheckPatch)

    execute {
        // 1. Always resolve the onboarding step to the plain TOS step.
        TosTypeResolverFingerprint.method.apply {
            val field = TosTypeResolverFingerprint.classDef.fields.first { it.type == TOS_TYPE }
            addInstructions(
                0,
                """
                    sget-object v0, $TOS_TYPE->TOS:$TOS_TYPE
                    iput-object v0, p0, ${field.definingClass}->${field.name}:$TOS_TYPE
                """,
            )
        }

        // 2. Store every Huq answer as "do not collect".
        SaveHuqConsentFingerprint.method.addInstructions(0, "const/4 p1, 0x0")

        // 3. Starting Huq stops it instead.
        val stop = StopHuqFingerprint.method
        StartHuqFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, ${stop.definingClass}->${stop.name}(Landroid/content/Context;)V
                return-void
            """,
        )
    }
}
