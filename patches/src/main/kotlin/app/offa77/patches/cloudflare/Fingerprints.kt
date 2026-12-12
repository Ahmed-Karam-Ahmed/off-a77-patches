package app.offa77.patches.cloudflare

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.string

/**
 * Finds the method that shows the "For how long do you want to disable 1.1.1.1?"
 * bottom sheet when the toggle is switched off while connected.
 *
 * Verification (jadx / apktool on version 6.38.12):
 * 1. Open `resources.arsc` / `res/values/strings.xml` and find the string resource
 *    whose value is the sheet title (search for "For how long"). Note its name.
 * 2. Find code referencing that string id, then the `show(...)` call on the sheet.
 * 3. Update the candidate names below to the real resource name if needed.
 */
object ShowDisableDurationFingerprint : Fingerprint(
    filters = listOf(
        // Loads one of the candidate title string ids.
        // `exceptionIfResourceNotFound = false` makes a wrong candidate name simply
        // not match instead of failing the whole patch run.
        anyInstruction(
            resourceLiteral(
                ResourceType.STRING,
                "disable_duration_title",
                exceptionIfResourceNotFound = false
            ),
            resourceLiteral(
                ResourceType.STRING,
                "how_long_to_disable_title",
                exceptionIfResourceNotFound = false
            ),
            resourceLiteral(
                ResourceType.STRING,
                "pause_duration_title",
                exceptionIfResourceNotFound = false
            )
        ),

        // Shows the sheet. "DialogFragment" is a contains-match, so it matches both
        // DialogFragment and BottomSheetDialogFragment call sites.
        methodCall(
            definingClass = "DialogFragment",
            name = "show",
            parameters = listOf("Landroidx/fragment/app/FragmentManager;", "Ljava/lang/String;")
        )
    )
)

/**
 * Finds the routine that disables 1.1.1.1 indefinitely (the
 * "Until I turn it back on" option), in the same class that shows the sheet.
 *
 * Verification (jadx):
 * 1. Open the class matched by [ShowDisableDurationFingerprint].
 * 2. Find what the "Until I turn it back on" row ultimately calls
 *    (often via a ViewModel / a `disable(...)` helper in the same class).
 * 3. Replace the candidate strings below with a string from that method
 *    (a preference key or analytics tag), or anchor this fingerprint on the
 *    method signature instead.
 */
object DisableIndefinitelyFingerprint : Fingerprint(
    classFingerprint = ShowDisableDurationFingerprint,
    returnType = "V",
    filters = listOf(
        anyInstruction(
            string("disable_until"),
            string("paused_until"),
            string("disable_duration"),
            string("UNTIL_TURNED_ON"),
            string("until_turned_on"),
            string("indefinitely")
        )
    )
)

/**
 * Finds the code that shows/hides the WARP+ upgrade banner on the main screen:
 * the banner view id is loaded and then its visibility is set.
 *
 * Verification (jadx):
 * 1. Search `res/` for a layout/id mentioning "warp_plus" or "upsell"
 *    (e.g. `R.id.warp_plus_banner`) and note the exact id name.
 * 2. Find Xrefs to that id; the referencing method should be the one to patch.
 * 3. Update the candidate id names below. If the app uses ViewBinding instead of
 *    `findViewById`, anchor on the binding field access instead of the id literal.
 */
object WarpPlusBannerFingerprint : Fingerprint(
    filters = listOf(
        // Loads one of the candidate banner view ids.
        anyInstruction(
            resourceLiteral(
                ResourceType.ID,
                "warp_plus_banner",
                exceptionIfResourceNotFound = false
            ),
            resourceLiteral(
                ResourceType.ID,
                "warp_plus_upsell",
                exceptionIfResourceNotFound = false
            ),
            resourceLiteral(
                ResourceType.ID,
                "premium_banner",
                exceptionIfResourceNotFound = false
            )
        ),

        // Sets the banner visibility shortly after the view is looked up.
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setVisibility",
            parameters = listOf("I"),
            location = InstructionLocation.MatchAfterWithin(15)
        )
    )
)
