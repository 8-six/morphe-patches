package app.eightsix.patches.gboard.clipboard

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.HasClipButtonsFingerprint
import app.eightsix.patches.gboard.shared.ShowKeyboardWindowFingerprint
import app.eightsix.patches.gboard.shared.callFirst
import app.eightsix.patches.gboard.shared.settingsPagePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused") // Morphe finds patches by reflection.
val clipButtonsPatch = patch(
    name = "Buttons in the clipboard",
    description = "Adds a button for each link, email address and number in a text of the clipboard. " +
        "It writes only that part.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(settingsPagePatch)

    execute {
        ShowKeyboardWindowFingerprint.callFirst("clipboard/ClipButtons", "attach")

        BindClipFingerprint.let { fingerprint ->
            val listener = fingerprint.instructionMatches.last().index
            val card = fingerprint.method.getInstruction<FiveRegisterInstruction>(listener).registerC

            fingerprint.method.addInstruction(
                listener,
                "invoke-static { v$card }, $EXTENSION_PACKAGE/clipboard/ClipButtons;->bind(Landroid/view/View;)V",
            )
        }

        HasClipButtonsFingerprint.method.returnEarly(true)
    }
}
