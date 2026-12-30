package app.eightsix.patches.office.groups

import app.eightsix.patches.office.shared.COMPATIBILITY_DOCS
import app.eightsix.patches.office.shared.COMPATIBILITY_SHEETS
import app.eightsix.patches.office.shared.EXTENSION_PACKAGE
import app.eightsix.patches.office.shared.extensionPatch
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly

private const val BAR_CLASS = "app.eightsix.extension.office.groups.ConnectedBar"
private val barLayouts = listOf("scrollable_toolbar", "contextual_toolbar_bc25")

private object HasConnectedGroupsFingerprint : Fingerprint(
    definingClass = "$EXTENSION_PACKAGE/home/HomePage;",
    name = "hasConnectedGroups",
)

@Suppress("unused") // Morphe finds patches by reflection.
val connectedGroupsPatch = patch(
    name = "Connected groups",
    description = "Draws the format bar as connected groups. The page of the patch \"Offline home page\" opens the " +
        "settings.",
) {
    compatibleWith(COMPATIBILITY_DOCS, COMPATIBILITY_SHEETS)
    dependsOn(extensionPatch)

    execute {
        barLayouts.forEach { layout ->
            resourceXml("res/layout/$layout.xml").use { document ->
                document.elementByAttribute("android:id", "@id/contextual_toolbar").tag = BAR_CLASS
            }
        }

        addPage("$EXTENSION_PACKAGE/groups/GroupsPage;")
        HasConnectedGroupsFingerprint.method.returnEarly(true)
    }
}
