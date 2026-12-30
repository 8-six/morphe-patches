package app.eightsix.patches.dialer.privacy

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.shared.reportPlayServicesMissing
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val disablePlayServicesPatch = patch(
    name = "Disable Play services",
    description = "Makes Phone behave as if Google Play services were not installed.",
) {
    compatibleWith(COMPATIBILITY_DIALER)

    execute { reportPlayServicesMissing() }
}
