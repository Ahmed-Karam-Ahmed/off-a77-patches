package app.offa77.patches.cloudflare

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.offa77.patches.shared.Constants.COMPATIBILITY_1111
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val skipDisableDurationPatch = patch(
    name = "Always disable until turned back on",
    description = "Skips the \"For how long do you want to disable 1.1.1.1?\" popup and disables indefinitely instead.",
    default = true
) {
    compatibleWith(COMPATIBILITY_1111)

    execute {
        // The instruction that shows the duration sheet (filter index 1 of the fingerprint).
        val showMatch = ShowDisableDurationFingerprint.instructionMatches[1]
        val showInvoke = showMatch.getInstruction<FiveRegisterInstruction>()

        // The method that disables 1.1.1.1 indefinitely, as matched above.
        val disableMethod = DisableIndefinitelyFingerprint.originalMethod
        val disableClass = DisableIndefinitelyFingerprint.originalClassDef.type

        if (disableMethod.parameters.isNotEmpty()) {
            error(
                "DisableIndefinitelyFingerprint matched a method that takes parameters " +
                    "(${disableMethod.parameters}). Marshal the \"until turned back on\" " +
                    "arguments in SkipDisableDurationPatch before the invoke."
            )
        }

        val signature = "$disableClass->${disableMethod.name}()${disableMethod.returnType}"
        val isStatic = disableMethod.accessFlags and AccessFlags.STATIC.value != 0

        // Replace the sheet `show(...)` call with the indefinite-disable call, so the
        // popup never appears and 1.1.1.1 turns off until it is turned back on.
        // For an instance method the receiver is the sheet object the `show` call
        // was made on; if the real disable routine lives on another object
        // (e.g. a ViewModel field), load that object into a register here instead.
        val replacement = if (isStatic) {
            "invoke-static {}, $signature"
        } else {
            "invoke-virtual {v${showInvoke.registerC}}, $signature"
        }

        ShowDisableDurationFingerprint.method.replaceInstruction(showMatch.index, replacement)
    }
}
