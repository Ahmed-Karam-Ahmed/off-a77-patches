package app.offa77.patches.cloudflare

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.offa77.patches.shared.Constants.COMPATIBILITY_1111

private const val FRAGMENT_CLASS =
    "Lcom/cloudflare/app/presentation/main/maincontrol/MainControlFragment;"
private const val VIEW_MODEL_CLASS =
    "Lcom/cloudflare/app/presentation/main/maincontrol/MainControlViewModel;"
private const val MEDIATOR_CLASS = "Lcom/cloudflare/app/vpnservice/VpnServiceMediator;"

@Suppress("unused")
val skipDisableDurationPatch = patch(
    name = "Always disable until turned back on",
    description = "Skips the \"How long would you like to disable 1.1.1.1 for?\" popup " +
        "and disables 1.1.1.1 until you turn it back on.",
    default = true
) {
    compatibleWith(COMPATIBILITY_1111)

    execute {
        val method = ShowPauseDialogFingerprint.method
        val lambdaClass = ShowPauseDialogFingerprint.originalClassDef.type

        // The `DialogFragmentUtilKt.a(...)` call (2nd filter of the fingerprint).
        val showMatch = ShowPauseDialogFingerprint.instructionMatches[1]

        // In `invoke(Ljava/lang/Object;)` the lambda instance (`this`) is v2.
        // Load the captured fragment -> its view model -> the VPN service
        // mediator, then stop the service. That is exactly what the
        // "Until I turn it back on" option does.
        method.addInstructions(
            showMatch.index,
            """
                iget-object v0, v2, $lambdaClass->a:$FRAGMENT_CLASS
                iget-object v0, v0, $FRAGMENT_CLASS->q:Lkotlin/Lazy;
                invoke-interface {v0}, Lkotlin/Lazy;->getValue()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $VIEW_MODEL_CLASS
                iget-object v0, v0, $VIEW_MODEL_CLASS->i:$MEDIATOR_CLASS
                invoke-virtual {v0}, $MEDIATOR_CLASS->e()V
            """.trimIndent()
        )

        // Drop the original dialog show call so the popup never appears.
        method.replaceInstruction(showMatch.index + 7, "nop")
    }
}
