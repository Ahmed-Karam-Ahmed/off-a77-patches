/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.cx.misc.theme
import app.morphe.patches.shared.compat.AppCompatibilities

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.cx.misc.premium.unlockPremiumPatch
import app.morphe.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.*

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/cx/theme/DarkTheme;"
private const val CONTEXT_CLASS = "Landroid/content/Context;"
private const val ACTIVITY_CLASS = "Landroid/app/Activity;"
private const val BUNDLE_CLASS = "Landroid/os/Bundle;"
private const val APP_CLASS_PREFIX = "Lcom/alphainventor/filemanager/"
private const val MAX_HIERARCHY_DEPTH = 16

private fun List<Instruction>.indexOfDroppedMoveResult(reference: MethodReference): Int {
    forEachIndexed { index, instruction ->
        if (instruction.opcode != Opcode.INVOKE_STATIC) return@forEachIndexed
        if ((instruction as ReferenceInstruction).reference != reference) return@forEachIndexed

        val consumer = getOrNull(index + 1) ?: return@forEachIndexed
        if (consumer.opcode != Opcode.INVOKE_STATIC) return@forEachIndexed

        val consumed = (consumer as ReferenceInstruction).reference
        if (consumed is MethodReference &&
            consumed.returnType == "V" &&
            consumed.parameterTypes.singleOrNull()?.toString() == "I"
        ) {
            return index
        }
    }

    return -1
}

private fun ClassDef.onCreateOrNull() = methods.firstOrNull {
    it.name == "onCreate" &&
        it.parameterTypes.map(CharSequence::toString) == listOf(BUNDLE_CLASS)
}

private fun extendsActivity(classDef: ClassDef) =
    generateSequence(classDef.superclass) { classDefByOrNull(it)?.superclass }
        .take(MAX_HIERARCHY_DEPTH)
        .any { it == ACTIVITY_CLASS }

// Fallback: the static (I)V call the settings screen makes to apply a chosen theme.
private fun findSetNightMode(settings: ClassDef): MethodReference? {
    val ordered = settings.methods.sortedBy { it.name != "onSharedPreferenceChanged" }

    for (method in ordered) {
        val instructions = method.implementation?.instructions ?: continue

        for (instruction in instructions) {
            if (instruction.opcode != Opcode.INVOKE_STATIC) continue

            val reference = (instruction as ReferenceInstruction).reference as? MethodReference ?: continue

            if (reference.returnType == "V" &&
                reference.parameterTypes.singleOrNull()?.toString() == "I" &&
                reference.definingClass != settings.type
            ) {
                return reference
            }
        }
    }

    return null
}

@Suppress("unused")
val darkThemePatch = patch(
    name = "Dark theme",
    description = "Renders the app's dark theme and adds it to the settings.",
) {
    dependsOn(cxDarkThemeExtensionPatch)
    compatibleWith(AppCompatibilities.CX_FILE_EXPLORER)

    dependsOn(unlockPremiumPatch, darkThemeResourcesPatch)

    execute {
        val (themePreference) = ThemePreferenceFingerprint.match().instructionMatches
        val nightMode = themePreference
            .getInstruction<ReferenceInstruction>()
            .reference as MethodReference

        themePreference.getMethodCalled().addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->nightMode($CONTEXT_CLASS)I
                move-result p0
                return p0
            """,
        )

        var setNightMode: MethodReference? = null

        classDefForEach { classDef ->
            val mutableClassDef by lazy { mutableClassDefBy(classDef) }

            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val index = instructions.indexOfDroppedMoveResult(nightMode)
                if (index < 0) return@forEach

                if (setNightMode == null) {
                    setNightMode = (instructions[index + 1] as ReferenceInstruction).reference as MethodReference
                }

                mutableClassDef.findMutableMethodOf(method).apply {
                    val register = getInstruction<FiveRegisterInstruction>(index + 1).registerC

                    addInstructions(index + 1, "move-result v$register")
                }
            }
        }

        // Apply the saved theme at every app start (the app itself does not do it reliably).
        val setMode = setNightMode
            ?: findSetNightMode(ThemePreferenceFingerprint.match().classDef)
            ?: throw PatchException("Could not find the app's night mode setter")

        val extensionClass = classDefByOrNull(EXTENSION_CLASS)
            ?: throw PatchException("DarkTheme extension class not found")

        mutableClassDefBy(extensionClass).methods.single { it.name == "applyNightMode" }.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->nightMode($CONTEXT_CLASS)I
                move-result p0
                invoke-static { p0 }, ${setMode.definingClass}->${setMode.name}(I)V
            """,
        )

        var hooked = 0

        classDefForEach { classDef ->
            if (!classDef.type.startsWith(APP_CLASS_PREFIX)) return@classDefForEach

            val onCreate = classDef.onCreateOrNull() ?: return@classDefForEach
            if (!extendsActivity(classDef)) return@classDefForEach

            mutableClassDefBy(classDef).findMutableMethodOf(onCreate).addInstructions(
                0,
                "invoke-static { p0 }, $EXTENSION_CLASS->applyNightMode($ACTIVITY_CLASS)V",
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Could not find any activity to apply the saved theme to")
        }
    }
}
