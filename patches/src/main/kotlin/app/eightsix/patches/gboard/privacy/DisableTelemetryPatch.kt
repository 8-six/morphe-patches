package app.eightsix.patches.gboard.privacy

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.shared.disableNativeCrashReports
import app.eightsix.patches.shared.discardLogs
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops the usage logs, crash reports and performance measurements that Gboard sends to Google.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        discardLogs()
        disableNativeCrashReports()
    }
}
