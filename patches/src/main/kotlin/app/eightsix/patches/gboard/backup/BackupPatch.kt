package app.eightsix.patches.gboard.backup

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.HasBackupFingerprint
import app.eightsix.patches.gboard.shared.settingsPagePatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused") // Morphe finds patches by reflection.
val backupPatch = patch(
    name = "Backup",
    description = "Saves the settings, the clipboard and the words that you added in one file, with or without a " +
        "password. The page \"Patch settings\" saves and restores the file.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(settingsPagePatch)

    execute {
        HasBackupFingerprint.method.returnEarly(true)
    }
}
