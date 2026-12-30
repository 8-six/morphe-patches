package app.eightsix.patches.gboard.misc

import app.eightsix.patches.gboard.shared.COMPATIBILITY_GBOARD
import app.eightsix.patches.gboard.shared.GBOARD_PACKAGE_NAME
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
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
    ) { it != GBOARD_PACKAGE_NAME && it?.matches(PACKAGE_NAME) == true }

    val appName by stringOption(
        key = "appName",
        default = "Gboard (patched)",
        title = "App name",
        description = "The name in the launcher and in the list of keyboards.",
        required = true,
    ) { !it.isNullOrBlank() }

    // Other patches look for the original names in the manifest.
    finalize {
        fun renamed(value: String) = value.replace(ORIGINAL_NAME, packageName!!)

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("package", packageName!!)

            for (element in manifest.elements()) {
                for (attribute in element.attributeNames) {
                    // Classes keep their package.
                    if (element.tag in COMPONENTS && attribute in CLASS_ATTRIBUTES) continue

                    element.setAttribute(attribute, renamed(element.attribute(attribute)!!))
                }
            }

            manifest.elements("application").single().setAttribute("android:label", appName!!)
        }

        for (path in listDecodableFiles("res/xml*/*.xml")) {
            resourceXml(path).use { preferences ->
                for (intent in preferences.elements("intent")) {
                    intent.attribute("android:targetPackage")?.let {
                        intent.setAttribute("android:targetPackage", renamed(it))
                    }
                }
            }
        }
    }
}

private val PACKAGE_NAME = Regex("""[a-zA-Z]\w*(\.[a-zA-Z]\w*)+""")
private val ORIGINAL_NAME = Regex("""(?<![\w.])${Regex.escape(GBOARD_PACKAGE_NAME)}(?!\w)""")

private val COMPONENTS = setOf("activity", "activity-alias", "application", "provider", "receiver", "service")
private val CLASS_ATTRIBUTES =
    setOf("android:name", "android:targetActivity", "android:parentActivityName", "android:backupAgent")
