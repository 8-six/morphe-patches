package app.eightsix.patches.gboard.shared

import app.morphe.patcher.patch.patch

internal val extensionPatch = patch {
    extendWith("extensions/gboard.mpe")
}
