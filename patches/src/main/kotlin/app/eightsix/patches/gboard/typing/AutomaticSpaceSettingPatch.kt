package app.eightsix.patches.gboard.typing

import app.eightsix.patches.gboard.flags.forceFlags
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val automaticSpaceSettingPatch = patch(
    name = "Automatic space setting",
    description = "Shows the setting that stops the automatic space after a suggestion.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        forceFlags(
            "enable_auto_space_setting" to true,
        )
    }
}
