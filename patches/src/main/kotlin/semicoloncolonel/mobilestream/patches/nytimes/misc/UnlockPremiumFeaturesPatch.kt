package semicoloncolonel.mobilestream.patches.nytimes.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.nytimes.shared.Constants

// Experimental. The app decides local access from booleans on the shared
// NYT entitlement object. Every isEntitledForNews check reads that field.
// Rewriting the getter to return true makes the local lock state pass.
//
// The meter service is a separate system that still counts free page views.
// Forcing the entitlement does not reset the meter, and the server may still
// withhold the full article body.
//
// The fingerprint has no top-level name constraint. The custom matcher accepts
// either the exact method name or any boolean method that references the
// string "isEntitledForNews". This lets a renamed getter still match as long
// as the string remains. Parameters are not constrained. UNLOCK_COMPATIBILITY
// has no version targets.

internal object IsEntitledForNewsFingerprint : Fingerprint(
    returnType = "Z",
    custom = { method, _ ->
        method.name == "isEntitledForNews" ||
            method.implementation?.instructions?.any { instruction ->
                instruction.opcode == Opcode.CONST_STRING &&
                    (instruction as? ReferenceInstruction)?.reference is StringReference &&
                    ((instruction as ReferenceInstruction).reference as StringReference)
                        .string.contains("isEntitledForNews")
            } == true
    },
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces the local isEntitledForNews check to " +
        "return true on any version. The meter still counts free page views, " +
        "and the server may still withhold the full article body.",
) {
    category("Interface")
    compatibleWith(Constants.UNLOCK_COMPATIBILITY)

    execute {
        IsEntitledForNewsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
