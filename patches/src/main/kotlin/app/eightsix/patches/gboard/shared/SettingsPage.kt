package app.eightsix.patches.gboard.shared

import app.eightsix.patches.shared.PAGE_ACTIVITY
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.patch.resourceXml

/** Gboard picks one of the two by a flag. */
private val SETTINGS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

/**
 * Adds an entry to the settings that opens the page of [extensionClass]. Its method `show` takes the activity, and
 * returns false if the action of the intent is not [action].
 */
internal fun addSettingsPage(extensionClass: String, action: String, key: String, title: String) {
    addPage(extensionClass)

    for (path in SETTINGS) {
        resourceXml(path).use { settings ->
            val personalDictionary = settings.elementByAttribute(
                "android:fragment",
                "com.google.android.apps.inputmethod.latin.preference.dictionary.LatinDictionarySettingsFragment",
            )

            personalDictionary.parent!!.insertChild(personalDictionary.index + 1, personalDictionary.tag) {
                setAttribute("android:icon", personalDictionary.attribute("android:icon")!!)
                setAttribute("android:key", key)
                setAttribute("android:title", title)
                setAttribute("android:persistent", "false")
                appendChild("intent") {
                    setAttribute("android:action", action)
                    setAttribute("android:targetPackage", GBOARD_PACKAGE_NAME)
                    setAttribute("android:targetClass", PAGE_ACTIVITY)
                }
            }
        }
    }
}
