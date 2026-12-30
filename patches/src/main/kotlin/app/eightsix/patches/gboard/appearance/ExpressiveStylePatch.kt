package app.eightsix.patches.gboard.appearance

import app.eightsix.patches.gboard.flags.forceFlags
import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val expressiveStylePatch = patch(
    name = "Material 3 Expressive",
    description = "Turns on the rounded keys and the Material 3 Expressive theme that Gboard contains but does not use.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        forceFlags(
            "enable_rounded_key_by_default" to true,
            "gm3_expressive" to true,
            "more_pill_keys" to true,
        )
    }
}
