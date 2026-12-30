package app.eightsix.patches.gboard.groups

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.HasConnectedGroupsFingerprint
import app.eightsix.patches.gboard.shared.ShowKeyboardWindowFingerprint
import app.eightsix.patches.gboard.shared.callFirst
import app.eightsix.patches.gboard.shared.settingsPagePatch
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
        ShowKeyboardWindowFingerprint.callFirst("groups/ConnectedGroups", "attach")
        HasConnectedGroupsFingerprint.method.returnEarly(true)
    }
}
