package app.offa77.patches.cloudflare

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.offa77.patches.shared.Constants.COMPATIBILITY_1111
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val MAIN_CONTROL_LAYOUT = "res/layout/fragment_main_control.xml"
private const val TALL_MAIN_CONTROL_LAYOUT = "res/layout-h800dp-v13/fragment_main_control.xml"

@Suppress("unused")
val hideWarpPlusBannerPatch = patch(
    name = "Hide WARP+ upgrade promotion",
    description = "Removes the WARP+ upsell drawer that opens when the 1.1.1.1 logo is tapped, " +
        "and centers the main screen content in the space it leaves empty.",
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

        // Removing the drawer leaves the area under the main block empty. The
        // block (WARP logo, switch, status and post-quantum pill) is the root of
        // this layout, so let the root fill the space below the toolbar and
        // center its children vertically. Horizontal centering is unchanged.
        resourceXml(MAIN_CONTROL_LAYOUT).use { layout ->
            layout.root.setAttribute("android:layout_height", "match_parent")
            layout.root.setAttribute("android:gravity", "center")
        }

        // Tall portrait screens (h800dp-v13) use a separate ConstraintLayout
        // variant. Vertically center the inner block and attach the bottom pill
        // container directly below that block instead of bottom-anchoring it.
        resourceXml(TALL_MAIN_CONTROL_LAYOUT).use { layout ->
            val topLevelBlocks = layout.root.children.filter { it.tag == "LinearLayout" }

            val mainBlock = topLevelBlocks.firstOrNull { block ->
                block.elements().any { it.tag.endsWith("CometSwitch") }
            } ?: throw PatchException("Could not find the tall-layout main block")

            val pillContainer = topLevelBlocks.firstOrNull { block ->
                block != mainBlock && block.elements("Button").any()
            } ?: throw PatchException("Could not find the tall-layout pill container")

            // ConstraintLayout can only target its direct children, and the inner
            // block has no id of its own. Give it one so the pill can anchor to it;
            // anchoring to a nested TextView id was ignored and left the pill at top.
            mainBlock.setAttribute("android:id", "@+id/offa77MainControlBlock")

            // Keep the existing top constraint and add the bottom one; for a
            // wrap-height view, ConstraintLayout then centers it vertically.
            mainBlock.setAttribute("app:layout_constraintBottom_toBottomOf", "parent")

            // Attach the pill directly below the centered block, nudged up a few
            // millimetres into the block's bottom margin, and drop the spacer that
            // previously pushed it toward the bottom of the screen.
            pillContainer.removeAttribute("app:layout_constraintBottom_toBottomOf")
            pillContainer.setAttribute("android:layout_height", "wrap_content")
            pillContainer.setAttribute("app:layout_constraintTop_toBottomOf", "@id/offa77MainControlBlock")
            pillContainer.setAttribute("android:layout_marginTop", "-8dp")
            pillContainer.children.firstOrNull { it.tag == "Space" }?.remove()
        }
    }
}
