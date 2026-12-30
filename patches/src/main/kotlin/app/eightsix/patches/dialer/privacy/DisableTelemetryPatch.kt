package app.eightsix.patches.dialer.privacy

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.shared.discardLogs
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops the usage logs, crash reports and performance measurements that Phone sends to Google.",
) {
    compatibleWith(COMPATIBILITY_DIALER)

    execute { discardLogs() }
}
