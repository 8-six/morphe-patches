package app.eightsix.patches.dialer.shared

import app.morphe.patcher.patch.patch

internal const val EXTENSION_PACKAGE = "Lapp/eightsix/extension/dialer"

internal val extensionPatch = patch {
    extendWith("extensions/dialer.mpe")
}
