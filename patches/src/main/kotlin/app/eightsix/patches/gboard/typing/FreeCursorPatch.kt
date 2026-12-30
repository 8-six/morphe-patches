package app.eightsix.patches.gboard.typing

import app.eightsix.patches.gboard.flags.forceFlags
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val freeCursorPatch = patch(
    name = "Free cursor",
    description = "Moves the cursor in all directions when you hold the space bar and drag.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        // Without `free_cursor_trackpadlike`, because a quick swipe on the space bar then does not move the cursor.
        forceFlags(
            "free_cursor" to true,
            "free_cursor_lock_mode" to true,
        )
    }
}
