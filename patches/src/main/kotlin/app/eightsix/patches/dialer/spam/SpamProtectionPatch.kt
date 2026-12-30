package app.eightsix.patches.dialer.spam

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.dialer.shared.EXTENSION_PACKAGE
import app.eightsix.patches.dialer.shared.HasSpamProtectionFingerprint
import app.eightsix.patches.dialer.shared.settingsPagePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused") // Morphe finds patches by reflection.
val spamProtectionPatch = patch(
    name = "Spam protection",
    description = "Stops spam calls with the rules that you select on the page \"Patch settings\". The phone does not " +
        "ring, and shows a silent notification. The rules do not use the network.",
) {
    compatibleWith(COMPATIBILITY_DIALER)
    dependsOn(settingsPagePatch)

    execute {
        OnScreenCallFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_PACKAGE/spam/CallScreener;->screen(Landroid/telecom/CallScreeningService;Landroid/telecom/Call${'$'}Details;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """,
        )

        HasSpamProtectionFingerprint.method.returnEarly(true)
    }
}
