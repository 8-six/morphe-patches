package app.eightsix.patches.office.privacy

import app.eightsix.patches.office.shared.COMPATIBILITY_DOCS
import app.eightsix.patches.office.shared.COMPATIBILITY_SHEETS
import app.eightsix.patches.shared.reportPlayServicesMissing
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val disablePlayServicesPatch = patch(
    name = "Disable Play services",
    description = "Makes the app behave as if Google Play services were not installed.",
) {
    compatibleWith(COMPATIBILITY_DOCS, COMPATIBILITY_SHEETS)

    execute { reportPlayServicesMissing() }
}
