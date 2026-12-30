package app.eightsix.patches.gboard.clipboard

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.EXTENSION_PACKAGE
import app.eightsix.patches.gboard.shared.extensionPatch
import app.eightsix.patches.gboard.shared.redirectCalls
import app.morphe.patcher.patch.patch

@Suppress("unused") // Morphe finds patches by reflection.
val cleanLinksPatch = patch(
    name = "Clean links",
    description = "Removes the tracking parameters, such as utm_source and fbclid, from the links in the clipboard of " +
        "Gboard. The clipboard of Android keeps the original link.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(extensionPatch)

    execute {
        redirectCalls(
            "$EXTENSION_PACKAGE/clipboard/LinkCleaner;",
            "Landroid/content/ClipboardManager;->getPrimaryClip()Landroid/content/ClipData;",
        )
    }
}
