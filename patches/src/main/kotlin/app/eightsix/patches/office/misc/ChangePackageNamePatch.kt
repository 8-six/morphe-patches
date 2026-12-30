package app.eightsix.patches.office.misc

import app.eightsix.patches.office.shared.COMPATIBILITY_DOCS
import app.eightsix.patches.office.shared.COMPATIBILITY_SHEETS
import app.eightsix.patches.shared.isPackageName
import app.eightsix.patches.shared.renameOwnNames
import app.eightsix.patches.shared.renamePackage
import app.eightsix.patches.shared.replaceStrings
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

private const val EDITORS_PACKAGE_PREFIX = "com.google.android.apps.docs.editors"

@Suppress("unused") // Morphe finds patches by reflection.
val changeDocsPackageNamePatch = changePackageNamePatch(COMPATIBILITY_DOCS, "app.eightsix.docs", "Docs (patched)")

@Suppress("unused") // Morphe finds patches by reflection.
val changeSheetsPackageNamePatch =
    changePackageNamePatch(COMPATIBILITY_SHEETS, "app.eightsix.sheets", "Sheets (patched)")

private fun changePackageNamePatch(app: Compatibility, defaultPackageName: String, defaultAppName: String) = patch(
    name = "Change package name",
    description = "Installs the patched app next to the original.",
) {
    compatibleWith(app)

    availability { installer, _ ->
        when (installer) {
            // A mounted app has to keep the package it is mounted over.
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.ENABLED
        }
    }

    val packageName by stringOption(
        key = "packageName",
        default = defaultPackageName,
        title = "Package name",
        description = "The package name of the patched app.",
        required = true,
    ) { it != app.packageName && isPackageName(it) }

    val appName by stringOption(
        key = "appName",
        default = defaultAppName,
        title = "App name",
        description = "The name in the launcher.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        renameOwnNames(app.packageName!!, packageName!!)
        // The app compares its package with these names to know which of the editors it is.
        replaceStrings(app.packageName!!, packageName!!)
        replaceStrings(EDITORS_PACKAGE_PREFIX, packageName!!)
    }

    // Other patches look for the original names in the manifest.
    finalize { renamePackage(app.packageName!!, packageName!!, appName!!) }
}
