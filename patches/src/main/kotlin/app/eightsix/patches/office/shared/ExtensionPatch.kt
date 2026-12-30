package app.eightsix.patches.office.shared

import app.morphe.patcher.patch.patch

internal const val EXTENSION_PACKAGE = "Lapp/eightsix/extension/office"

internal val extensionPatch = patch {
    extendWith("extensions/office.mpe")
}
