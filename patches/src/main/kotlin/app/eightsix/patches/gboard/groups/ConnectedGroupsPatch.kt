package app.eightsix.patches.gboard.groups

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.HasConnectedGroupsFingerprint
import app.eightsix.patches.gboard.shared.settingsPagePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused") // Morphe finds patches by reflection.
val connectedGroupsPatch = patch(
    name = "Connected groups",
    description = "Draws the keys, the toolbar, the clipboard and the emojis as connected groups. The page " +
        "\"Patch settings\" changes each part.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(settingsPagePatch)

    execute {
        ShowKeyboardWindowFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, " +
                "$EXTENSION_PACKAGE/groups/ConnectedGroups;->attach(Landroid/inputmethodservice/InputMethodService;)V",
        )

        HasConnectedGroupsFingerprint.method.returnEarly(true)
    }
}
