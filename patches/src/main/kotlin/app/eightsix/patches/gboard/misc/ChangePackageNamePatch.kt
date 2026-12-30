package app.eightsix.patches.gboard.misc

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.GBOARD_PACKAGE_NAME
import app.eightsix.patches.shared.isPackageName
import app.eightsix.patches.shared.renamePackage
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

@Suppress("unused") // Morphe finds patches by reflection.
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Installs the patched Gboard next to the original.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    availability { installer, _ ->
        when (installer) {
            // A mounted app has to keep the package it is mounted over.
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.ENABLED
        }
    }

    val packageName by stringOption(
        key = "packageName",
        default = "app.eightsix.inputmethod.latin",
        title = "Package name",
        description = "The package name of the patched Gboard.",
        required = true,
    ) { it != GBOARD_PACKAGE_NAME && isPackageName(it) }

    val appName by stringOption(
        key = "appName",
        default = "Gboard (patched)",
        title = "App name",
        description = "The name in the launcher and in the list of keyboards.",
        required = true,
    ) { !it.isNullOrBlank() }

    // Other patches look for the original names in the manifest.
    finalize { renamePackage(GBOARD_PACKAGE_NAME, packageName!!, appName!!) }
}
