package app.offa77.patches.cloudflare

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.offa77.patches.shared.Constants.COMPATIBILITY_1111
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val hideWarpPlusBannerPatch = patch(
    name = "Hide WARP+ upgrade promotion",
    description = "Removes the WARP+ upsell drawer that opens when the 1.1.1.1 logo is tapped.",
    default = true
) {
    compatibleWith(COMPATIBILITY_1111)

    execute {
        val method = WarpDrawerSwitchFingerprint.method

        // The `WarpDrawerFragment.<init>()` call in the drawer switch.
        val initMatch = WarpDrawerSwitchFingerprint.instructionMatches[1]
        val drawerRegister = initMatch.getInstruction<FiveRegisterInstruction>().registerC

        // The free-WARP branch is nothing but the WARP+ promotion, so make it
        // produce null instead of the fragment. The caller then hides the
        // bottom sheet. `new-instance` -> `const/4 0`, constructor call -> nop.
        method.replaceInstruction(initMatch.index - 1, "const/4 v$drawerRegister, 0x0")
        method.replaceInstruction(initMatch.index, "nop")
    }
}
