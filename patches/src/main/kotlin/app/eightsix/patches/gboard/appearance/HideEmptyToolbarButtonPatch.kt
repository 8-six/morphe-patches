package app.eightsix.patches.gboard.appearance

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused") // Morphe finds patches by reflection.
val hideEmptyToolbarButtonPatch = patch(
    name = "Hide empty toolbar button",
    description = "Gives the space of the microphone to the other buttons when voice typing is off. You can still " +
        "move a different button there.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        UpdateLastButtonFingerprint.let { fingerprint ->
            val isEditing = fingerprint.method.getInstruction(fingerprint.instructionMatches[1].index)
                .getReference<FieldReference>()

            fingerprint.method.addInstructions(
                0,
                """
                    iget-boolean v0, p0, $isEditing
                    invoke-static { p1, v0 }, $EXTENSION_PACKAGE/appearance/LastToolbarButton;->update(Landroid/view/View;Z)V
                """,
            )
        }
    }
}
