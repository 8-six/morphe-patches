package app.eightsix.patches.dialer.spam

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused") // Morphe finds patches by reflection.
val googleSpamCheckPatch = patch(
    name = "Google spam check",
    description = "Adds a setting that asks Google about each unknown caller. Google gets the number of the caller, " +
        "the country and the IP address, but no account. The setting is off at first.",
) {
    compatibleWith(COMPATIBILITY_DIALER)
    dependsOn(googleServerPatch)

    execute { IsSpamCheckAvailableFingerprint.method.returnEarly(true) }
}
