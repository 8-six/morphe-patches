package app.eightsix.patches.gboard.appearance

import app.eightsix.patches.gboard.flags.forceFlags
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val largerToolbarPatch = patch(
    name = "Larger toolbar",
    description = "Shows five buttons in the toolbar. You can drag a sixth one into it.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        forceFlags(
            // Without this value, the toolbar shows three buttons until the user moves one.
            "config_default_access_points_num_on_bar" to 5L,
            "config_max_access_points" to 6L,
        )
    }
}
