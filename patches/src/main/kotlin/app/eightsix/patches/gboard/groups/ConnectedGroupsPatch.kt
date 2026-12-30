package app.eightsix.patches.gboard.groups

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.addSettingsPage
import app.eightsix.patches.gboard.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val connectedGroupsPatch = patch(
    name = "Connected groups",
    description = "Draws the keys, the toolbar, the clipboard and the emojis as connected groups. A page in the " +
        "settings of Gboard changes each part.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        ShowKeyboardWindowFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, " +
                "$EXTENSION_PACKAGE/groups/ConnectedGroups;->attach(Landroid/inputmethodservice/InputMethodService;)V",
        )

        addSettingsPage(
            "$EXTENSION_PACKAGE/groups/GroupsPage;",
            action = "app.eightsix.GROUPS",
            key = "eightsix_groups",
            title = "Connected groups",
        )
    }
}
