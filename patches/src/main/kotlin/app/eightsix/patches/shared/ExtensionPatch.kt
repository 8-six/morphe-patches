package app.eightsix.patches.shared

import app.morphe.patcher.patch.patch

internal const val SHARED_EXTENSION_PACKAGE = "Lapp/eightsix/extension/shared"

internal val sharedExtensionPatch = patch {
    extendWith("extensions/shared.mpe")
}
