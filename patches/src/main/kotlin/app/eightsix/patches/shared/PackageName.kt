package app.eightsix.patches.shared

import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.resourceXml

private val PACKAGE_NAME = Regex("""[a-zA-Z]\w*(\.[a-zA-Z]\w*)+""")

internal fun isPackageName(value: String?) = value?.matches(PACKAGE_NAME) == true

/** Call it from `finalize`, because other patches look for the names with [original] in the manifest. */
internal fun renamePackage(original: String, packageName: String, appName: String) {
    val originalName = Regex("""(?<![\w.])${Regex.escape(original)}(?!\w)""")
    fun renamed(value: String) = value.replace(originalName, packageName)

    resourceXml("AndroidManifest.xml").use { manifest ->
        manifest.root.setAttribute("package", packageName)

        for (element in manifest.elements()) {
            for (attribute in element.attributeNames) {
                // Classes keep their package.
                if (element.tag in COMPONENTS && attribute in CLASS_ATTRIBUTES) continue

                element.setAttribute(attribute, renamed(element.attribute(attribute)!!))
            }
        }

        manifest.elements("application").single().setAttribute("android:label", appName)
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

private val COMPONENTS = setOf("activity", "activity-alias", "application", "provider", "receiver", "service")
private val CLASS_ATTRIBUTES =
    setOf("android:name", "android:targetActivity", "android:parentActivityName", "android:backupAgent")
