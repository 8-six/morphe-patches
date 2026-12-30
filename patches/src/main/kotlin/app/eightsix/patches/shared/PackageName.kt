package app.eightsix.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val PACKAGE_NAME = Regex("""[a-zA-Z]\w*(\.[a-zA-Z]\w*)+""")

internal fun isPackageName(value: String?) = value?.matches(PACKAGE_NAME) == true

/**
 * Gives each authority and each permission of the app a name that starts with [packageName]. Android refuses two apps
 * with the same one. The manifest gets the names with [original], which [renamePackage] changes.
 */
internal fun renameOwnNames(original: String, packageName: String) {
    fun inPackage(name: String) = if (name.startsWith("$original.")) name else "$original.$name"

    resourceXml("AndroidManifest.xml").use { manifest ->
        for (provider in manifest.elements("provider")) {
            val authority = provider.attribute("android:authorities")!!
            provider.setAttribute("android:authorities", inPackage(authority))
            val renamed = inPackage(authority).replaceFirst(original, packageName)
            // The debug providers have no user in the code.
            for (scheme in listOf("", "content://")) replaceStrings(scheme + authority, scheme + renamed)
        }

        val permissions = manifest.elements("permission").map { it.attribute("android:name")!! }.toSet()
        for (element in manifest.elements()) {
            for (attribute in PERMISSION_ATTRIBUTES) {
                val permission = element.attribute(attribute)
                if (permission in permissions) element.setAttribute(attribute, inPackage(permission!!))
            }
        }
    }
}

/** Replaces the strings in the code that are equal to [original]. */
internal fun replaceStrings(original: String, replacement: String) {
    val fingerprint = Fingerprint(filters = listOf(string(original)))

    fingerprint.matchAllMethodIndicesForEach(requireMatches = false) { index ->
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        replaceInstruction(index, "const-string v$register, \"$replacement\"")
    }
}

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
private val PERMISSION_ATTRIBUTES =
    listOf("android:name", "android:permission", "android:readPermission", "android:writePermission")
private val CLASS_ATTRIBUTES =
    setOf("android:name", "android:targetActivity", "android:parentActivityName", "android:backupAgent")
