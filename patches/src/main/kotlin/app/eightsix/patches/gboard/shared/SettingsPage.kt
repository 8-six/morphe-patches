package app.eightsix.patches.gboard.shared

import app.eightsix.patches.shared.PAGE_ACTIVITY
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val PAGE_CLASS = "$EXTENSION_PACKAGE/settings/PatchSettingsPage;"

/** Gboard picks one of the two by a flag. */
private val SETTINGS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

internal object HasDictionariesFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasDictionaries")

internal object HasConnectedGroupsFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasConnectedGroups")

/** Adds the page with the settings of all patches. A patch shows its part when it changes one of the methods above. */
internal val settingsPagePatch = patch {
    dependsOn(extensionPatch)

    execute {
        addPage(PAGE_CLASS)

        for (path in SETTINGS) {
            resourceXml(path).use { settings ->
                val personalDictionary = settings.elementByAttribute(
                    "android:fragment",
                    "com.google.android.apps.inputmethod.latin.preference.dictionary.LatinDictionarySettingsFragment",
                )

                personalDictionary.parent!!.insertChild(personalDictionary.index + 1, personalDictionary.tag) {
                    setAttribute("android:icon", personalDictionary.attribute("android:icon")!!)
                    setAttribute("android:key", "eightsix_settings")
                    setAttribute("android:title", "Patch settings")
                    setAttribute("android:persistent", "false")
                    appendChild("intent") {
                        setAttribute("android:action", "app.eightsix.SETTINGS")
                        setAttribute("android:targetPackage", GBOARD_PACKAGE_NAME)
                        setAttribute("android:targetClass", PAGE_ACTIVITY)
                    }
                }
            }
        }
    }
}
