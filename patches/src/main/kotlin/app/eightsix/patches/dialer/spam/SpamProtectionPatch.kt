package app.eightsix.patches.dialer.spam

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.dialer.shared.EXTENSION_PACKAGE
import app.eightsix.patches.dialer.shared.SettingsCategory
import app.eightsix.patches.dialer.shared.addSettingsEntry
import app.eightsix.patches.dialer.shared.extensionPatch
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val PAGE_CLASS = "$EXTENSION_PACKAGE/spam/SpamPage;"

@Suppress("unused") // Morphe finds patches by reflection.
val spamProtectionPatch = patch(
    name = "Spam protection",
    description = "Stops spam calls with rules that you select on a page in the settings of Phone. The phone does not " +
        "ring, and shows a silent notification. The rules do not use the network.",
) {
    compatibleWith(COMPATIBILITY_DIALER)
    dependsOn(extensionPatch)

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

        addPage(PAGE_CLASS)
        addSettingsEntry(PAGE_CLASS, SettingsCategory.CALL_ASSIST, "Spam protection")
    }
}
