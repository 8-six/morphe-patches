package app.eightsix.patches.office.privacy

import app.eightsix.patches.office.shared.COMPATIBILITY_DOCS
import app.eightsix.patches.office.shared.COMPATIBILITY_SHEETS
import app.eightsix.patches.shared.disableNativeCrashReports
import app.eightsix.patches.shared.discardLogs
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops the usage logs, crash reports and performance measurements that the app sends to Google.",
) {
    compatibleWith(COMPATIBILITY_DOCS, COMPATIBILITY_SHEETS)

    execute {
        discardLogs()
        disableNativeCrashReports()
    }
}
