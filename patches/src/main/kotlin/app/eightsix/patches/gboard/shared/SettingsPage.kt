package app.eightsix.patches.gboard.shared

import app.eightsix.patches.shared.PAGE_ACTIVITY
import app.eightsix.patches.shared.addPage
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml

private const val PAGE_CLASS = "$EXTENSION_PACKAGE/settings/PatchSettingsPage;"

/** A piece of a puzzle, from Material Symbols. */
private const val ICON = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:tint="?android:attr/colorControlNormal"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#ff000000"
        android:pathData="M20.5,11H19V7c0,-1.1 -0.9,-2 -2,-2h-4V3.5C13,2.12 11.88,1 10.5,1S8,2.12 8,3.5V5H4c-1.1,0 -1.99,0.9 -1.99,2v3.8H3.5c1.49,0 2.7,1.21 2.7,2.7s-1.21,2.7 -2.7,2.7H2V20c0,1.1 0.9,2 2,2h3.8v-1.5c0,-1.49 1.21,-2.7 2.7,-2.7 1.49,0 2.7,1.21 2.7,2.7V22H17c1.1,0 2,-0.9 2,-2v-4h1.5c1.38,0 2.5,-1.12 2.5,-2.5S21.88,11 20.5,11z" />
</vector>
"""

/** Gboard picks one of the two by a flag. */
private val SETTINGS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

internal object HasDictionariesFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasDictionaries")

internal object HasImageThemesFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasImageThemes")

internal object HasConnectedGroupsFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasConnectedGroups")

internal object HasCalculatorFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasCalculator")

internal object HasClipButtonsFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasClipButtons")

internal object HasBackupFingerprint : Fingerprint(definingClass = PAGE_CLASS, name = "hasBackup")

/** Adds the page with the settings of all patches. A patch shows its part when it changes one of the methods above. */
internal val settingsPagePatch = patch {
    dependsOn(extensionPatch)

    execute {
        addPage(PAGE_CLASS)
        resourceFile("res/drawable/eightsix_settings.xml").writeText(ICON)

        for (path in SETTINGS) {
            resourceXml(path).use { settings ->
                val personalDictionary = settings.elementByAttribute(
                    "android:fragment",
                    "com.google.android.apps.inputmethod.latin.preference.dictionary.LatinDictionarySettingsFragment",
                )

                personalDictionary.parent!!.insertChild(personalDictionary.index + 1, personalDictionary.tag) {
                    setAttribute("android:icon", "@drawable/eightsix_settings")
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
