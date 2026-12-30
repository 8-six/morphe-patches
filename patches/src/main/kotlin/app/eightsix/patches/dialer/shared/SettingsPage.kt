package app.eightsix.patches.dialer.shared

import app.eightsix.patches.shared.addPage
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch

private const val PAGE_CLASS = "$EXTENSION_PACKAGE/settings/PatchSettingsPage;"

internal object HasSpamProtectionFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasSpamProtection")

internal object HasConnectedGroupsFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasConnectedGroups")

/** Adds the page with the settings of all patches. A patch shows its part when it changes one of the methods above. */
internal val settingsPagePatch = patch {
    dependsOn(extensionPatch)

    execute {
        addPage(PAGE_CLASS)
        addSettingsEntry(PAGE_CLASS, "Patch settings")
    }
}
