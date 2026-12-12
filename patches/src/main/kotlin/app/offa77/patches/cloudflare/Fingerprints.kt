package app.offa77.patches.cloudflare

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Finds the callback that shows the pause dialog
 * ("How long would you like to disable 1.1.1.1 for?") when the main switch is
 * turned off.
 *
 * Verified against 1.1.1.1 6.38.12:
 *   MainControlFragment$initViewModel$8.invoke(Ljava/lang/Object;)Ljava/lang/Object;
 * loads the "PAUSE_DIALOG" tag and calls
 *   DialogFragmentUtilKt.a(DialogFragment, FragmentManager, String).
 */
internal object ShowPauseDialogFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("PAUSE_DIALOG"),
        methodCall(
            definingClass = "Lcom/cloudflare/app/presentation/general/DialogFragmentUtilKt;",
            name = "a",
            parameters = listOf(
                "Landroidx/fragment/app/DialogFragment;",
                "Landroidx/fragment/app/FragmentManager;",
                "Ljava/lang/String;"
            )
        )
    )
)

/**
 * Finds the `when` that chooses the bottom-drawer fragment when the 1.1.1.1 logo
 * is tapped. The free-WARP branch constructs [WarpDrawerFragment], whose entire
 * content is the WARP+ upgrade promotion.
 *
 * Verified against 1.1.1.1 6.38.12:
 *   MainActivity$observeDrawerSectionState$2.invoke(Ljava/lang/Object;)Ljava/lang/Object;
 */
internal object WarpDrawerSwitchFingerprint : Fingerprint(
    filters = listOf(
        string("MainActivity: bottom drawer state: "),
        methodCall(
            definingClass = "Lcom/cloudflare/app/presentation/warp/dashboarddrawer/WarpDrawerFragment;",
            name = "<init>",
            parameters = emptyList()
        )
    )
)
