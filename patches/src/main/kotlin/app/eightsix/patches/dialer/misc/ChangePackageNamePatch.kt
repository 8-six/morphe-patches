package app.eightsix.patches.dialer.misc

import app.eightsix.patches.dialer.shared.COMPATIBILITY_DIALER
import app.eightsix.patches.dialer.shared.DIALER_PACKAGE_NAME
import app.eightsix.patches.shared.isPackageName
import app.eightsix.patches.shared.renameOwnNames
import app.eightsix.patches.shared.renamePackage
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

@Suppress("unused") // Morphe finds patches by reflection.
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Installs the patched Phone app next to the original.",
) {
    compatibleWith(COMPATIBILITY_DIALER)

    availability { installer, _ ->
        when (installer) {
            // A mounted app has to keep the package it is mounted over.
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.ENABLED
        }
    }

    val packageName by stringOption(
        key = "packageName",
        default = "app.eightsix.dialer",
        title = "Package name",
        description = "The package name of the patched Phone app.",
        required = true,
    ) { it != DIALER_PACKAGE_NAME && isPackageName(it) }

    val appName by stringOption(
        key = "appName",
        default = "Phone (patched)",
        title = "App name",
        description = "The name in the launcher and in the list of phone apps.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute { renameOwnNames(DIALER_PACKAGE_NAME, packageName!!) }

    // Other patches look for the original names in the manifest.
    finalize { renamePackage(DIALER_PACKAGE_NAME, packageName!!, appName!!) }
}
