package app.offa77.patches.cloudflare

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.offa77.patches.shared.Constants.COMPATIBILITY_1111
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val hideWarpPlusBannerPatch = patch(
    name = "Hide WARP+ upgrade banner",
    description = "Hides the WARP+ upgrade banner at the bottom of the main screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_1111)

    execute {
        // The `setVisibility(...)` call on the WARP+ banner (filter index 1).
        val visibilityMatch = WarpPlusBannerFingerprint.instructionMatches[1]
        val invoke = visibilityMatch.getInstruction<FiveRegisterInstruction>()

        // For `invoke-virtual {view, visibility}, View->setVisibility(I)V` the
        // visibility value is in the second operand register.
        val visibilityRegister = invoke.registerD

        // Force View.GONE (8) immediately before the call, whatever value
        // (VISIBLE/INVISIBLE) the original code computed.
        WarpPlusBannerFingerprint.method.addInstructions(
            visibilityMatch.index,
            "const/4 v$visibilityRegister, 0x8"
        )
    }
}
