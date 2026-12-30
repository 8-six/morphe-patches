package app.eightsix.patches.gboard.privacy

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/** `ConnectionResult.SERVICE_MISSING` */
private const val SERVICE_MISSING = 1

@Suppress("unused") // Morphe finds patches by reflection.
val disablePlayServicesPatch = patch(
    name = "Disable Play services",
    description = "Makes Gboard behave as if Google Play services were not installed.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        GetPlayServicesStatusFingerprint.method.returnEarly(SERVICE_MISSING)
        CanUsePlayServicesFingerprint.method.returnEarly(false)
        // It asks to install Play services.
        ShowPlayServicesNotificationFingerprint.method.returnEarly()
    }
}
